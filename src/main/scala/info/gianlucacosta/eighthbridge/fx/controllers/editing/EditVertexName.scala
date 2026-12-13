package info.gianlucacosta.eighthbridge.fx.controllers.editing

import info.gianlucacosta.eighthbridge.facets.{HasName, HasNameSettable}
import info.gianlucacosta.eighthbridge.fx.VisualVertex
import info.gianlucacosta.eighthbridge.fx.controllers.primitive.EditVertex
import info.gianlucacosta.helios.fx.dialogs.InputDialogs
import info.gianlucacosta.helios.reflection.AnyRefUtils._

trait EditVertexName
  extends EditVertex {

  override type V <:
    VisualVertex with HasNameSettable

  override protected def doEditVertex(vertex: V): Option[V] = {
    InputDialogs
      .askForString(
        message =
          "Vertex name:",
        header =
          EditVertex.Header,
        initialValue =
          vertex.name
      ).map(newName => {
        require(
          newName.nonEmpty,
          "The vertex name cannot be empty!"
        )

        val conflictingVertexes =
          (graph.vertexes - vertex)
            .filter(
              _
                .safeAs[HasName]
                .exists(_.name == newName)
            )

        require(
          conflictingVertexes.isEmpty,
          "The vertex name must be unique!"
        )

        vertex.setName(newName)
      })
  }
}
