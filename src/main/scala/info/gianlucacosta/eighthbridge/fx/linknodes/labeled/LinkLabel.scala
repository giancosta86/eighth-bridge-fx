package info.gianlucacosta.eighthbridge.fx.linknodes.labeled

import info.gianlucacosta.helios.fx.contexts.DragContext
import info.gianlucacosta.helios.fx.geometry.Delta2D
import info.gianlucacosta.helios.fx.geometry.bottomright.HasBottomRight
import info.gianlucacosta.helios.fx.properties.ReadOnlyProperties
import javafx.beans.property.SimpleObjectProperty
import scalafx.Includes._
import scalafx.beans.binding.Bindings
import scalafx.beans.property.{ObjectProperty, ReadOnlyObjectProperty}
import scalafx.geometry.Point2D
import scalafx.scene.control.Label
import scalafx.scene.input.{MouseButton, MouseEvent}

private class LinkLabel(
                         initialCenter: Point2D,
                         onDrag: LabelDragHandler,
                         onSecondaryDoubleClick: LabelSecondaryDoubleClickHandler
                       )
  extends Label
    with DragContext
    with HasBottomRight {
  styleClass.add("label")

  val center: ObjectProperty[Point2D] =
    new SimpleObjectProperty[Point2D](initialCenter)

  layoutX <==
    Bindings.createDoubleBinding(
      () =>
        center().x - width() / 2,

      center,
      width
    )

  layoutY <==
    Bindings.createDoubleBinding(
      () =>
        center().y - height() / 2,

      center,
      height
    )

  private lazy val _bottomRight: ReadOnlyObjectProperty[Point2D] =
    ReadOnlyProperties.forObject[Point2D](
      () =>
        new Point2D(
          center().x + width() / 2,
          center().y + height() / 2
        ),

      center,
      width,
      height
    )

  def bottomRight: Point2D =
    _bottomRight()

  override protected def handleDrag(deltaFromLatest: Delta2D, event: MouseEvent, startEvent: MouseEvent): Unit = {
    onDrag(deltaFromLatest)
  }

  handleEvent(MouseEvent.MouseClicked) {
    (mouseEvent: MouseEvent) => {
      mouseEvent.button match {
        case MouseButton.Secondary =>
          mouseEvent.clickCount match {
            case 2 =>
              onSecondaryDoubleClick()
              mouseEvent.consume()

            case _ =>
          }

        case _ =>
      }
    }
  }
}

