package com.smartocr

import android.graphics.Bitmap
import com.facebook.react.bridge.Arguments
import com.facebook.react.bridge.WritableArray
import com.facebook.react.bridge.WritableMap
import com.google.mlkit.vision.text.Text
import org.opencv.core.Point

object SmartOcrResultMapper {
  fun toWritableMap(
    recognizedText: Text,
    imageBitmap: Bitmap?,
    processingTimeMs: Double,
  ): WritableMap {
    val blocksArray = Arguments.createArray()

    for (block in recognizedText.textBlocks) {
      val blockMap = Arguments.createMap()
      blockMap.putString("text", block.text)
      blockMap.putMap("boundingBox", block.boundingBox?.toWritableBox())
      blockMap.putArray("cornerPoints", block.cornerPoints.toWritableCorners())

      val linesArray = Arguments.createArray()
      for (line in block.lines) {
        val lineMap = Arguments.createMap()
        lineMap.putString("text", line.text)
        lineMap.putMap("boundingBox", line.boundingBox?.toWritableBox())
        lineMap.putArray("cornerPoints", line.cornerPoints.toWritableCorners())

        val elementsArray = Arguments.createArray()
        for (element in line.elements) {
          val elementMap = Arguments.createMap()
          elementMap.putString("text", element.text)
          elementMap.putMap("boundingBox", element.boundingBox?.toWritableBox())
          elementMap.putArray("cornerPoints", element.cornerPoints.toWritableCorners())
          elementsArray.pushMap(elementMap)
        }
        lineMap.putArray("elements", elementsArray)
        linesArray.pushMap(lineMap)
      }

      blockMap.putArray("lines", linesArray)
      blocksArray.pushMap(blockMap)
    }

    val result = Arguments.createMap()
    result.putString("text", recognizedText.text)
    result.putDouble("processingTime", processingTimeMs)
    result.putArray("blocks", blocksArray)

    val confidence =
      if (imageBitmap != null) SmartOcrConfidenceEstimator.estimate(imageBitmap, recognizedText.text) else 0.0
    result.putDouble("confidence", confidence)

    return result
  }

  private fun android.graphics.Rect.toWritableBox(): WritableMap {
    val map = Arguments.createMap()
    map.putInt("left", left)
    map.putInt("top", top)
    map.putInt("right", right)
    map.putInt("bottom", bottom)
    return map
  }

  private fun Array<android.graphics.Point>?.toWritableCorners(): WritableArray {
    val arr = Arguments.createArray()
    if (this == null) return arr
    for (p in this) {
      val m = Arguments.createMap()
      m.putDouble("x", p.x.toDouble())
      m.putDouble("y", p.y.toDouble())
      arr.pushMap(m)
    }
    return arr
  }
}

