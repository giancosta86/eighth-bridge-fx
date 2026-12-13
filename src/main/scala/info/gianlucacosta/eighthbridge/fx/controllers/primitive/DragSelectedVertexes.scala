package info.gianlucacosta.eighthbridge.fx.controllers.primitive

import info.gianlucacosta.eighthbridge.fx.GraphCanvasController
import info.gianlucacosta.helios.fx.geometry.Delta2D

trait DragSelectedVertexes extends GraphCanvasController {
  override def dragSelectedVertexes(delta: Delta2D): Unit = {
    graph =
      graph.moveSelectedVertexesBy(delta)
  }
}
