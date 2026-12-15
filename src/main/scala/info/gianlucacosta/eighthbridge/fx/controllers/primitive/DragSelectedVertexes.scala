package info.gianlucacosta.eighthbridge.fx.controllers.primitive

import info.gianlucacosta.eighthbridge.fx.facets.HasCenterSettable
import info.gianlucacosta.eighthbridge.fx.{GraphCanvasController, VisualVertex}
import info.gianlucacosta.helios.fx.Includes.extendPoint2D
import info.gianlucacosta.helios.fx.geometry.Delta2D

trait DragSelectedVertexes extends GraphCanvasController {
  override def dragSelectedVertexes(delta: Delta2D): Unit = {
    val movedVertexes: Set[VisualVertex] =
      graph.selectedVertexes.map(vertex =>
        vertex
          .asInstanceOf[VisualVertex with HasCenterSettable]
          .setCenter(
            (vertex.center + delta).nonNegative
          )
      )

    graph =
      graph.updateVertexes(movedVertexes)
  }
}
