package info.gianlucacosta.eighthbridge.fx.controllers.primitive

import info.gianlucacosta.eighthbridge.fx.{GraphCanvasController, VisualLink}
import info.gianlucacosta.helios.fx.dialogs.Alerts

object EditLink {
  val Header: String =
    "Edit link..."
}

trait EditLink extends GraphCanvasController {
  type L <:
    VisualLink

  override def editLink(link: VisualLink): Unit = {
    while (true) {
      try {
        doEditLink(link.asInstanceOf[L])
          .map(graph.updateLink)
          .foreach(graph_=)

        return
      } catch {
        case ex: IllegalArgumentException =>
          Alerts.showWarning(
            message =
              ex.getMessage,
            header =
              EditLink.Header
          )
      }
    }

    throw new AssertionError()
  }

  protected def doEditLink(link: L): Option[L]
}
