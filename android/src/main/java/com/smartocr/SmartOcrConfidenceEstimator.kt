package com.smartocr

import android.graphics.Bitmap
import org.opencv.android.OpenCVLoader
import org.opencv.android.Utils
import org.opencv.core.Core
import org.opencv.core.Mat
import org.opencv.core.MatOfDouble
import org.opencv.imgproc.Imgproc
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min

object SmartOcrConfidenceEstimator {
  /**
   * Generic confidence estimate in range [0,1].
   * This is heuristic and intentionally business-agnostic.
   */
  fun estimate(bitmap: Bitmap, recognizedText: String): Double {
    val text = recognizedText.trim()
    if (text.isEmpty()) return 0.0

    val lenScore = min(1.0, text.length / 120.0)
    val sharpScore = estimateSharpness(bitmap)
    val whitespacePenalty = if (text.length > 0) text.count { it.isWhitespace() }.toDouble() / text.length else 0.0

    val combined = 0.55 * sharpScore + 0.45 * lenScore
    val penalized = combined * (1.0 - min(0.4, whitespacePenalty * 0.25))
    return min(1.0, max(0.0, penalized))
  }

  private fun estimateSharpness(bitmap: Bitmap): Double {
    if (!OpenCVLoader.initDebug()) return 0.5

    val mat = Mat()
    val gray = Mat()
    val lap = Mat()
    val mean = MatOfDouble()
    val std = MatOfDouble()

    return try {
      Utils.bitmapToMat(bitmap, mat)
      Imgproc.cvtColor(mat, gray, Imgproc.COLOR_RGBA2GRAY)
      Imgproc.Laplacian(gray, lap, gray.depth())
      Core.meanStdDev(lap, mean, std)
      val variance = std.get(0, 0)[0] * std.get(0, 0)[0]

      // Logistic-ish normalization into [0,1]
      // 0..50 -> very blurry, 200+ -> sharp-ish (device dependent).
      val x = (variance - 75.0) / 60.0
      1.0 / (1.0 + exp(-x))
    } catch (_: Exception) {
      0.5
    } finally {
      mat.release()
      gray.release()
      lap.release()
      mean.release()
      std.release()
    }
  }
}

