package info.gianlucacosta.eighthbridge.fx

import info.gianlucacosta.eighthbridge.facets.{HasSelected, HasStyleClasses}
import info.gianlucacosta.helios.fx.css.PseudoClasses
import info.gianlucacosta.helios.fx.geometry.bottomright.HasBottomRight
import info.gianlucacosta.helios.reflection.AnyRefUtils._
import javafx.beans.property.SimpleObjectProperty
import scalafx.Includes._
import scalafx.geometry.Point2D
import scalafx.scene.input.MouseEvent

import scala.collection.JavaConversions._

/**
 * JavaFX node rendering a VisualLink
 */
abstract class LinkNode(graphCanvas: GraphCanvas, initialLink: VisualLink)
  extends GraphCanvasNode(graphCanvas) with HasBottomRight {

  type L <:
    VisualLink

  val link =
    new SimpleObjectProperty[L]

  link.onInvalidate {
    styleClass.setAll(
      "entity",
      "link"
    )

    link()
      .safeAs[HasStyleClasses]
      .map(_.styleClasses)
      .foreach(styleClass.addAll(_))

    val selected =
      link()
        .safeAs[HasSelected]
        .exists(_.selected)

    this.pseudoClassStateChanged(
      PseudoClasses.Selected,
      selected
    )
  }

  //TODO! Can I replace the "initial..." arguments with lazy val properties in the body?
  link() =
    initialLink.asInstanceOf[L]

  //TODO! Remove all println() calls!

  protected override def handlePrimaryPressed(mouseEvent: MouseEvent): Unit = {
    link()
      .safeAs[HasSelected]
      .map(_.selected)
      .foreach(selected => {
        if (mouseEvent.controlDown) {
          val linksToSelect =
            if (selected)
              graph.selectedLinks - link()
            else
              graph.selectedLinks + link()

          controller.setSelection(
            selectedVertexes =
              graph.selectedVertexes,

            selectedLinks =
              linksToSelect
          )
        } else if (!selected) {
          controller.setSelection(
            selectedVertexes =
              Set(),

            selectedLinks =
              Set(link())
          )
        }
      })
  }

  override protected def handlePrimaryDoublePressed(mouseEvent: MouseEvent): Unit = {
    controller.editLink(link())
  }
}
