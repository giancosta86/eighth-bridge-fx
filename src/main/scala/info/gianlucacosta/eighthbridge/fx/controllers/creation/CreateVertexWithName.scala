package info.gianlucacosta.eighthbridge.fx.controllers.creation

import info.gianlucacosta.eighthbridge.facets.HasName
import info.gianlucacosta.eighthbridge.fx.{GraphCanvasController, VisualVertex}
import info.gianlucacosta.helios.reflection.AnyRefUtils._
import scalafx.geometry.Point2D

trait CreateVertexWithName
  extends GraphCanvasController {
  /**
   * The first index used when creating vertex names.
   */
  protected val firstIndex =
    1

  override def addVertex(center: Point2D): Unit = {
    val name =
      Stream
        .from(firstIndex)
        .map(getVertexName)
        .find(newName =>
          graph
            .vertexes
            .forall(
              !_.safeAs[HasName]
                .exists(_.name == newName)
            )
        )
        .get

    val newVertex =
      createNamedVertex(center, name)

    graph =
      graph.addVertex(
        newVertex
      )
  }

  /**
   * Given a vertex index, returns the vertex name.
   */
  protected def getVertexName(index: Int): String =
    s"V${index}"

  /**
   * Actually instantiates the vertex.
   */
  protected def createNamedVertex(center: Point2D, name: String): VisualVertex with HasName
}
