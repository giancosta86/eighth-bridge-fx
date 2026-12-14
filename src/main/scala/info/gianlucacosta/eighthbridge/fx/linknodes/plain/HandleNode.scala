package info.gianlucacosta.eighthbridge.fx.linknodes.plain

import info.gianlucacosta.eighthbridge.fx.LinkHandle
import info.gianlucacosta.helios.fx.contexts.DragContext
import info.gianlucacosta.helios.fx.geometry.Delta2D
import info.gianlucacosta.helios.fx.geometry.bottomright.HasBottomRight
import info.gianlucacosta.helios.fx.properties.ReadOnlyProperties
import javafx.beans.property.SimpleObjectProperty
import scalafx.Includes._
import scalafx.beans.binding.Bindings
import scalafx.beans.property.{ObjectProperty, ReadOnlyObjectProperty}
import scalafx.geometry.Point2D
import scalafx.scene.input.{MouseButton, MouseEvent}
import scalafx.scene.shape.Ellipse

private class HandleNode(
                          initialHandle: LinkHandle,
                          onRightClick: HandleRightClickHandler,
                          onDrag: HandleDragHandler
                        )
  extends Ellipse
    with DragContext
    with HasBottomRight {
  styleClass.add("handle")

  val handle: ObjectProperty[LinkHandle] =
    new SimpleObjectProperty[LinkHandle](initialHandle)

  radiusX <==
    Bindings.createDoubleBinding(
      () =>
        handle().dimension.width / 2,

      handle
    )

  radiusY <==
    Bindings.createDoubleBinding(
      () =>
        handle().dimension.height / 2,

      handle
    )

  centerX <==
    Bindings.createDoubleBinding(
      () =>
        handle().center.x,

      handle
    )

  centerY <==
    Bindings.createDoubleBinding(
      () =>
        handle().center.y,

      handle
    )

  handleEvent(MouseEvent.MouseClicked) {
    (mouseEvent: MouseEvent) => {
      mouseEvent.button match {
        case MouseButton.Secondary =>
          mouseEvent.clickCount match {
            case 1 =>
              onRightClick(handle())
              mouseEvent.consume()

            case _ =>
          }

        case _ =>
      }
    }
  }

  override protected def handleDrag(deltaFromLatest: Delta2D, event: MouseEvent, startEvent: MouseEvent): Unit = {
    onDrag(
      handle(),
      deltaFromLatest
    )
  }

  private lazy val _bottomRight: ReadOnlyObjectProperty[Point2D] =
    ReadOnlyProperties.forObject[Point2D](
      () =>
        new Point2D(
          handle().center.x +
            handle().dimension.width / 2,
          handle().center.y +
            handle().dimension.height / 2
        ),

      handle
    )

  override def bottomRight: Point2D =
    _bottomRight()
}
