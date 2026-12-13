package info.gianlucacosta.eighthbridge.fx.controllers.editing

import info.gianlucacosta.eighthbridge.facets.{HasBoundedWeightSettable, Weight}
import info.gianlucacosta.eighthbridge.fx.VisualLink
import info.gianlucacosta.eighthbridge.fx.controllers.primitive.EditLink
import info.gianlucacosta.helios.fx.dialogs.InputDialogs

trait EditLinkWeightAndCapacity extends EditLink {
  override type L <:
    VisualLink with HasBoundedWeightSettable

  def minValueForCapacity: Weight =
    0

  def maxValueForCapacity: Weight =
    Weight.PositiveInfinity

  private def askForCapacity(link: L): Option[Weight] =
    InputDialogs.askForDouble(
      message =
        "Capacity:",
      header =
        EditLink.Header,
      minValue =
        Math.max(
          link.demand,
          minValueForCapacity
        ),
      maxValue =
        Math.max(
          link.demand,
          maxValueForCapacity
        ),
      initialValue =
        Math.max(
          minValueForCapacity,
          Math.min(
            link.capacity,
            maxValueForCapacity
          )
        )
    )

  private def askForWeight(link: L, updatedCapacity: Weight): Option[Weight] =
    InputDialogs.askForDouble(
      message =
        "Weight:",
      header =
        EditLink.Header,
      minValue =
        link.demand,
      maxValue =
        updatedCapacity,
      initialValue =
        Math.max(
          link.demand,
          Math.min(
            link.weight,
            updatedCapacity
          )
        )
    )

  override protected def doEditLink(link: L): Option[L] = {
    askForCapacity(link)
      .flatMap(updatedCapacity => {
          askForWeight(link, updatedCapacity)
            .map(newWeight =>
              link.setWeight(
                weight =
                  newWeight,
                capacity =
                  Some(updatedCapacity)
              )
            )
      })
  }
}
