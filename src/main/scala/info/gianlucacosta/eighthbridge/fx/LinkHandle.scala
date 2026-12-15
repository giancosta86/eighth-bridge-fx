package info.gianlucacosta.eighthbridge.fx

import info.gianlucacosta.eighthbridge.fx.facets.{HasCenterSettable, HasDimensionSettable}
import info.gianlucacosta.helios.entities.IntBasedEntity
import info.gianlucacosta.helios.facets.TimestampedPrototype
import info.gianlucacosta.helios.fx.geometry.bottomright.HasBottomRight
import scalafx.geometry.Point2D

//TODO! Rename this?
class LinkHandle extends TimestampedPrototype
  with IntBasedEntity
  with HasCenterSettable
  with HasDimensionSettable {

  override def toString: String =
    s"LinkHandle{(${dimension.width} x ${dimension.height}) @ (${center.x}; ${center.y})}"
}

object LinkHandle {
  def createDefault(center: Point2D): LinkHandle =
    new LinkHandle()
      .setCenter(center)
      .setDimension(
        18,
        18
      )
}

