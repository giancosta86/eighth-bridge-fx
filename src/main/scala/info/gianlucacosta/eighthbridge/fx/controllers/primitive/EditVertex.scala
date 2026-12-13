package info.gianlucacosta.eighthbridge.fx.controllers.primitive

import info.gianlucacosta.eighthbridge.fx.{GraphCanvasController, VisualVertex}
import info.gianlucacosta.helios.fx.dialogs.Alerts

object EditVertex {
  val Header: String =
    "Edit vertex..."
}

trait EditVertex extends GraphCanvasController {
  type V <:
    VisualVertex

  override def editVertex(vertex: VisualVertex): Unit = {
    while (true) {
      try {
        doEditVertex(vertex.asInstanceOf[V])
          .map(graph.updateVertex)
          .foreach(graph_=)

        return
      } catch {
        case ex: IllegalArgumentException =>
          Alerts.showWarning(
            message =
              ex.getMessage,
            header =
              EditVertex.Header
          )
      }
    }

    throw new AssertionError()
  }

  protected def doEditVertex(vertex: V): Option[V]
}
