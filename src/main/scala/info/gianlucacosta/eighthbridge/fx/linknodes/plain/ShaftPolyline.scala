package info.gianlucacosta.eighthbridge.fx.linknodes.plain

import javafx.beans.property.SimpleObjectProperty
import scalafx.Includes._
import scalafx.beans.property.ObjectProperty
import scalafx.geometry.Point2D
import scalafx.scene.Group

private class ShaftPolyline(
                             initialSegmentEndpoints: List[Point2D],
                             onSegmentRightClick: SegmentRightClickHandler
                           ) extends Group {
  private val segments =
    new SimpleObjectProperty[List[ShaftSegment]](Nil)

  segments.onChange {
    children.clear()

    segments().foreach(children.add(_))
  }

  val segmentEndpoints: ObjectProperty[List[Point2D]] =
    new SimpleObjectProperty[List[Point2D]](initialSegmentEndpoints)

  segmentEndpoints.onChange {
    updateSegmentNodes()
  }

  updateSegmentNodes()

  private def updateSegmentNodes(): Unit = {
    val shouldCreateSegmentsFromScratch = {
      (segmentEndpoints().size != segments().size + 1) &&
        !(segmentEndpoints().isEmpty && segments().isEmpty)
    }

    if (shouldCreateSegmentsFromScratch) {
      segments() =
        ShaftPolyline.buildSegmentNodesFromEndpoints(
          segmentEndpoints =
            segmentEndpoints(),
          onSegmentRightClick =
            onSegmentRightClick
        )
    } else {
      ShaftPolyline.updateSegmentNodesFromEndpoints(
        segments =
          segments(),
        segmentEndpoints =
          segmentEndpoints()
      )
    }
  }
}

private object ShaftPolyline {
  private def buildSegmentNodesFromEndpoints(
                                              segmentEndpoints: List[Point2D],
                                              onSegmentRightClick: SegmentRightClickHandler
                                       ): List[ShaftSegment] =
    segmentEndpoints
      .sliding(2)
      .zipWithIndex
      .map {
        case (startPoint :: endPoint :: Nil, index) =>
          new ShaftSegment(
            onRightClick =
              (point) => {
                onSegmentRightClick(index, point)
              }
          ) {
            startX() =
              startPoint.x

            startY() =
              startPoint.y

            endX() =
              endPoint.x

            endY() =
              endPoint.y
          }

        case _ =>
          throw new AssertionError("This must not occur!")
      }
      .toList

  private def updateSegmentNodesFromEndpoints(
                                              segments: List[ShaftSegment],
                                              segmentEndpoints: List[Point2D]
                                        ): Unit =
    segments
      .zipWithIndex
      .foreach {
        case (segment, index) =>
          segment.startX() =
            segmentEndpoints(index).x

          segment.startY() =
            segmentEndpoints(index).y

          segment.endX() =
            segmentEndpoints(index + 1).x

          segment.endY() =
            segmentEndpoints(index + 1).y
      }
}