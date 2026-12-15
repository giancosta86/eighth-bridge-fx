package info.gianlucacosta.eighthbridge.fx

import info.gianlucacosta.eighthbridge.directed.Barbs
import scalafx.geometry.Point2D

import java.lang.Math.{cos, sin, sqrt, toRadians}

object BarbUtils {
  implicit class BarbsExtensions(self: Barbs) {
    def getSidePoints(arrowSource: Point2D, arrowTarget: Point2D): Option[(Point2D, Point2D)] = {
      val barbAngle =
        toRadians(self.angleInDegrees)

      val deltaX =
        arrowSource.x - arrowTarget.x

      val deltaY =
        arrowSource.y - arrowTarget.y

      val squaredDeltaY =
        deltaY * deltaY

      val a =
        deltaX * deltaX + squaredDeltaY

      val d =
        arrowSource.x * deltaX +
          arrowSource.y * deltaY -
          a +
          self.length * cos(barbAngle) * sqrt(a)

      if (deltaY != 0) {
        val halfB =
          arrowTarget.y * deltaX * deltaY -
            arrowTarget.x * squaredDeltaY -
            d * deltaX

        val c =
          squaredDeltaY * (
            arrowTarget.x * arrowTarget.x +
              arrowTarget.y * arrowTarget.y -
              self.length * self.length
            ) +
            d * (d - 2 * arrowTarget.y * deltaY)

        val deltaQuarterRoot =
          sqrt(halfB * halfB - a * c)

        val leftX =
          (-halfB - deltaQuarterRoot) / a

        val leftY =
          (d - leftX * deltaX) / deltaY

        val rightX =
          (-halfB + deltaQuarterRoot) / a

        val rightY =
          (d - rightX * deltaX) / deltaY

        Some(
          (
            new Point2D(
              leftX,
              leftY
            ),

            new Point2D(
              rightX,
              rightY
            )
          )
        )
      } else {
        if (deltaX != 0) {
          val sharedX =
            d / deltaX

          val yDistance: Double =
            self.length * sin(barbAngle)

          Some(
            (
              new Point2D(
                sharedX,
                arrowTarget.y - yDistance
              ),

              new Point2D(
                sharedX,
                arrowTarget.y + yDistance
              )
            )
          )
        } else
          None
      }
    }
  }
}
