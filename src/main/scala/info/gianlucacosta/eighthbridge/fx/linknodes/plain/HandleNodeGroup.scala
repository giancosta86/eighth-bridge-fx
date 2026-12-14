package info.gianlucacosta.eighthbridge.fx.linknodes.plain

import info.gianlucacosta.eighthbridge.fx.LinkHandle
import info.gianlucacosta.helios.fx.Includes.extendPoint2D
import info.gianlucacosta.helios.fx.geometry.bottomright.HasBottomRight
import info.gianlucacosta.helios.fx.properties.ReadOnlyProperties
import javafx.beans.property.SimpleObjectProperty
import scalafx.Includes._
import scalafx.beans.property.{ObjectProperty, ReadOnlyObjectProperty}
import scalafx.geometry.Point2D
import scalafx.scene.Group

private class HandleNodeGroup(
                               initialHandles: List[LinkHandle],
                               onHandleRightClick: HandleRightClickHandler,
                               onHandleDrag: HandleDragHandler
                             ) extends Group with HasBottomRight {
  val handles: ObjectProperty[List[LinkHandle]] =
    new SimpleObjectProperty[List[LinkHandle]]

  private val handleNodes =
    new SimpleObjectProperty[List[HandleNode]](Nil)

  handles.onInvalidate {
    val updatedHandles =
      handles()

    val currentHandleNodes =
      handleNodes().toSet

    val handleNodesToRemove =
      currentHandleNodes.filter(handleNode =>
        !updatedHandles.contains(handleNode.handle())
      )

    handleNodesToRemove.foreach(children.remove(_))

    val keptHandleNodesByHandle: Map[LinkHandle, HandleNode] =
      (currentHandleNodes -- handleNodesToRemove)
        .map(handleNode =>
          handleNode.handle() -> handleNode
        )
        .toMap


    handleNodes() =
      updatedHandles.map(handle => {
        val foundHandleNode =
          keptHandleNodesByHandle
            .get(handle)

        foundHandleNode match {
          case Some(foundHandleNode) =>
            foundHandleNode.handle() =
              handle

            foundHandleNode

          case None =>
            val brandNewHandleNode =
              new HandleNode(
                initialHandle =
                  handle,
                onRightClick =
                  onHandleRightClick,
                onDrag =
                  onHandleDrag
              )

            children.add(brandNewHandleNode)

            brandNewHandleNode
        }
      })
  }

  handles() =
    initialHandles

  private lazy val _bottomRight: ReadOnlyObjectProperty[Point2D] =
    ReadOnlyProperties.forObject[Point2D](
      () =>
        handleNodes()
          .foldLeft(new Point2D(0, 0))((cumulatedPoint, handleNode) =>
            cumulatedPoint.mergeToBottomRight(handleNode.bottomRight)
          ),

      handleNodes
    )

  override def bottomRight: Point2D =
    _bottomRight()
}
