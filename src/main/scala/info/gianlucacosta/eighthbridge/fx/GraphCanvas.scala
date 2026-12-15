package info.gianlucacosta.eighthbridge.fx

import info.gianlucacosta.eighthbridge.DirectedGraph
import info.gianlucacosta.eighthbridge.timestamped.TimestampedGraphDiff
import info.gianlucacosta.eighthbridge.timestamped.TimestampedGraphUtils._
import info.gianlucacosta.helios.fx.contexts.{PanContext, ZoomContext}
import info.gianlucacosta.helios.fx.geometry.bottomright.BottomRightGroup
import info.gianlucacosta.helios.fx.properties.ReadOnlyProperties
import javafx.beans.property.{SimpleDoubleProperty, SimpleObjectProperty}
import scalafx.Includes._
import scalafx.application.Platform
import scalafx.beans.binding.Bindings
import scalafx.beans.property.ReadOnlyObjectProperty
import scalafx.geometry.Dimension2D
import scalafx.scene.Group
import scalafx.scene.input.{KeyCode, KeyEvent}
import scalafx.scene.layout.Pane
import scalafx.scene.shape.Rectangle

/**
 * JavaFX component rendering a graph.
 *
 * By plugging a controller, the canvas can flexibly:
 * <ul>
 * <li>Render graph components using different JavaFX nodes</li>
 * <li>Support a given set of operations - for example: graph definition via user interaction</li>
 * </ul>
 */
class GraphCanvas extends Pane with PanContext with ZoomContext {
  //TODO! What about this style? Should I keep it? Should I use it in the styles? Or should I remove it?
  styleClass.add("graph")

  val controller =
    new SimpleObjectProperty[GraphCanvasController](
      new GraphCanvasController {
        graphCanvas =
          GraphCanvas.this
      }
    )

  controller.onInvalidate {
    controller().graphCanvas =
      GraphCanvas.this

    fullRender()
  }

  private val backgroundNode =
    new SimpleObjectProperty[BackgroundNode](
      controller().createBackgroundNode()
    )

  backgroundNode <==
    Bindings.createObjectBinding[BackgroundNode](
      () =>
        controller().createBackgroundNode(),

      controller
    )

  private val backgroundSlot =
    new Group {
      children.setAll(backgroundNode())
    }

  children.add(backgroundSlot)

  backgroundNode.onInvalidate {
    backgroundSlot.children.setAll(backgroundNode())
    ()
  }

  val graph =
    new SimpleObjectProperty[VisualGraph](
      new DirectedGraph[VisualVertex, VisualArc]
    )

  graph.onChange { (_, oldValue, newValue) =>
    //println(s"${new java.util.Date}: THE GRAPH PROPERTY HAS CHANGED")
    //println(s"Old graph: ${oldValue}")
    //println(s"New graph: ${newValue}")

    val graphDiff =
      newValue.getDiffSince(oldValue)

    //println(s"The GraphDiff is: ${graphDiff}")

    if (graphDiff.nonEmpty) {
      render(graphDiff)
    }
  }

  val dimension: ReadOnlyObjectProperty[Dimension2D] =
    ReadOnlyProperties.forObject(
      () =>
        new Dimension2D(
          width(),
          height()
        ),

      width,
      height
    )

  clip = new Rectangle {
    width <==
      GraphCanvas.this.width

    height <==
      GraphCanvas.this.height
  }

  focusTraversable =
    true

  val paddingRight =
    new SimpleDoubleProperty(20)

  val paddingBottom =
    new SimpleDoubleProperty(20)

  private val bottomRightGroup =
    new BottomRightGroup()


  private def updateSize(): Unit = {
    val bottomRight =
      bottomRightGroup.bottomRight

    val newWidth =
      bottomRight.x + paddingRight()

    val newHeight =
      bottomRight.y + paddingBottom()

    //println(s"${new java.util.Date}:::::::: UPDATING THE SIZE :::::::::::")
    //println(s"Computed new size: ${newWidth}x${newHeight}")

    if (newWidth >= minWidth()) {
      this.setMaxWidth(newWidth)
    }

    if (newHeight >= minHeight()) {
      this.setMaxHeight(newHeight)
    }

    this.resize(
      newWidth,
      newHeight
    )
  }

  private var _vertexNodesByVertex: Map[VisualVertex, VertexNode] = _

  def vertexNodesByVertex: Map[VisualVertex, VertexNode] =
    _vertexNodesByVertex

  private var _linkNodesByLink: Map[VisualLink, LinkNode] = _

  def linkNodesByLink: Map[VisualLink, LinkNode] =
    _linkNodesByLink

  private val linkNodes =
    new Group
  children.add(linkNodes)

  private val vertexNodes =
    new Group
  children.add(vertexNodes)

  fullRender()

  def fullRender(): Unit = {
    _vertexNodesByVertex =
      Map()

    _linkNodesByLink =
      Map()

    vertexNodes.children.clear()

    linkNodes.children.clear()

    render(
      TimestampedGraphDiff.forSingleGraph(graph())
    )
  }

  protected def render(graphDiff: TimestampedGraphDiff[VisualVertex, VisualLink]): Unit = {
    //println(s"${new java.util.Date}: NOW RENDERING")

    /*
     * First of all, detect the stale link nodes - rendering links no more in the graph -
     * and remove them from the internal map of link nodes.
     */
    val danglingLinkNodesByLink: Map[VisualLink, LinkNode] =
      _linkNodesByLink.filterKeys(graphDiff.removedLinks.contains)

    _linkNodesByLink --=
      danglingLinkNodesByLink.keySet

    /*
     * Then, detect the stale vertex nodes - rendering vertexes no more in the graph -
     * and remove them from the internal map of vertex nodes.
     */
    val danglingVertexNodesByVertex: Map[VisualVertex, VertexNode] =
      _vertexNodesByVertex.filterKeys(graphDiff.removedVertexes.contains)

    _vertexNodesByVertex --=
      danglingVertexNodesByVertex.keySet

    /*
     * For every vertex still not having an associated vertex node,
     * create such vertex node and register it into the internal map.
     */
    val addedVertexNodesByVertex: Map[VisualVertex, VertexNode] =
      graphDiff.addedVertexes.map(vertex => {
          val vertexNode =
            controller().createVertexNode(vertex)

          vertex -> vertexNode
        })
        .toMap

    _vertexNodesByVertex ++=
      addedVertexNodesByVertex

    /*
     * For every link still not having an associated link node,
     * create such link node and register it into the internal map.
     */
    val addedLinkNodesByLink: Map[VisualLink, LinkNode] =
      graphDiff.addedLinks.map(link => {
          val linkNode =
            controller().createLinkNode(link)

          link -> linkNode
        })
        .toMap

    _linkNodesByLink ++=
      addedLinkNodesByLink

    /*
     * For each vertex that was present during the previous rendering,
     * simply update both its vertex node and the bottomRight group.
     */
    graphDiff.updatedVertexes.foreach(updatedVertex => {
      val vertexNode =
        _vertexNodesByVertex(updatedVertex)

      vertexNode.vertex() =
        updatedVertex.asInstanceOf[vertexNode.V]

      bottomRightGroup.set(vertexNode)
    })

    /*
     * For each link that was present during the previous rendering,
     * simply update both its link node and the bottomRight group.
     */
    graphDiff.updatedLinks.foreach(updatedLink => {
      val linkNode =
        _linkNodesByLink(updatedLink)

      linkNode.link() =
        updatedLink.asInstanceOf[linkNode.L]

      bottomRightGroup.set(linkNode)
    })

    /*
     * For each new vertex node, add it to the stage
     * and update the bottomRight group.
     */
    addedVertexNodesByVertex
      .values
      .foreach(vertexNode => {
        vertexNodes.children.add(vertexNode)
        bottomRightGroup.set(vertexNode)
      })

    /*
     * For each new link node, add it to the stage
     * and update the bottomRight group.
     */
    addedLinkNodesByLink
      .values
      .foreach(linkNode => {
        linkNodes.children.add(linkNode)
        bottomRightGroup.set(linkNode)
      })

    /*
     * For each dangling link node, update the bottomRight group
     * and, as the last step, remove it from the stage.
     */
    danglingLinkNodesByLink
      .values
      .foreach(linkNode => {
        bottomRightGroup.remove(linkNode)
        linkNodes.children.remove(linkNode)
      })

    /*
     * For each dangling vertex node, update the bottomRight group
     * and, as the last step, remove it from the stage.
     */
    danglingVertexNodesByVertex
      .values
      .foreach(vertexNode => {
        bottomRightGroup.remove(vertexNode)
        vertexNodes.children.remove(vertexNode)
      })

    /*
     * Finally, update the canvas size, based on the data
     * gathered by the bottomRight group.
     */
    updateSize()
  }

  def adjustGraph(adjuster: GraphAdjuster): Unit = {
    Platform.runLater {
      val adjustedGraph =
        adjuster.adjustGraph(this, graph())

      graph() =
        adjustedGraph
    }
  }

  filterEvent(KeyEvent.KeyPressed) {
    (keyEvent: KeyEvent) => {
      keyEvent.code match {
        case KeyCode.Delete =>
          handleDelKeyPressed()

        case _ =>
      }
    }
  }

  private def handleDelKeyPressed(): Unit = {
    controller().deleteSelection()
  }
}
