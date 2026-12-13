package info.gianlucacosta.eighthbridge.fx.controllers.primitive

import info.gianlucacosta.eighthbridge.fx.facets.HasHandlesSettable
import info.gianlucacosta.eighthbridge.fx.{GraphCanvasController, LinkHandle, VisualLink}
import info.gianlucacosta.helios.fx.Includes._
import info.gianlucacosta.helios.fx.geometry.Delta2D

trait DragLinkHandle extends GraphCanvasController {
  override def dragLinkHandle(link: VisualLink, linkHandle: LinkHandle, delta: Delta2D): Unit = {
    val updatedHandle =
      linkHandle.setCenter(
        (linkHandle.center + delta).nonNegative
      )

    val updatedLink =
      link
        .asInstanceOf[VisualLink with HasHandlesSettable]
        .updateHandle(updatedHandle)

    graph =
      graph.updateLink(updatedLink)
  }
}
