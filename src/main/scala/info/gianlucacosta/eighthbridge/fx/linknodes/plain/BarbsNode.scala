package info.gianlucacosta.eighthbridge.fx.linknodes.plain

import info.gianlucacosta.eighthbridge.directed.Barbs
import info.gianlucacosta.eighthbridge.fx.BarbUtils.BarbsExtensions
import javafx.beans.property.SimpleObjectProperty
import scalafx.Includes._
import scalafx.beans.binding.Bindings
import scalafx.beans.property.ObjectProperty
import scalafx.geometry.Point2D
import scalafx.scene.Group

private class BarbsNode(
                         initialSourcePoint: Point2D,
                         initialIntersectionPoint: Option[Point2D],
                         initialBarbs: Option[Barbs]
                       ) extends Group {
  val sourcePoint: ObjectProperty[Point2D] =
    new SimpleObjectProperty[Point2D](initialSourcePoint)

  val intersectionPoint: ObjectProperty[Option[Point2D]] =
    new SimpleObjectProperty[Option[Point2D]](initialIntersectionPoint)

  val barbs: ObjectProperty[Option[Barbs]] =
    new SimpleObjectProperty[Option[Barbs]](initialBarbs)

  private val sidePoints =
    Bindings.createObjectBinding[Option[(Point2D, Point2D)]](
      () =>
        barbs().flatMap(barbs =>
          intersectionPoint().flatMap(intersectionPoint =>
            barbs.getSidePoints(
              arrowSource =
                sourcePoint(),
              arrowTarget =
                intersectionPoint
            )
          )
        ),

      barbs,
      intersectionPoint,
      sourcePoint
    )

  sidePoints.onChange {
    updateSegments()
  }

  private val leftSegment =
    new BarbSegment

  private val rightSegment =
    new BarbSegment

  updateSegments()

  private def updateSegments(): Unit = {
    sidePoints() match {
      case Some((leftPoint, rightPoint)) =>
        val actualIntersectionPoint =
          intersectionPoint().get

        leftSegment.sidePoint() =
          leftPoint

        leftSegment.intersectionPoint() =
          actualIntersectionPoint

        rightSegment.sidePoint() =
          rightPoint

        rightSegment.intersectionPoint() =
          actualIntersectionPoint

        if (children.isEmpty) {
          children.addAll(leftSegment, rightSegment)
        }

      case None =>
        children.clear()
    }
  }
}