package com.smartocr

import android.graphics.Bitmap
import org.opencv.android.OpenCVLoader
import org.opencv.android.Utils
import org.opencv.core.Core
import org.opencv.core.CvType
import org.opencv.core.Mat
import org.opencv.core.MatOfPoint
import org.opencv.core.MatOfPoint2f
import org.opencv.core.Point
import org.opencv.core.Scalar
import org.opencv.core.Size
import org.opencv.imgproc.Imgproc
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

object SmartOcrImagePreprocessor {
  fun process(input: Bitmap, options: SmartOcrPreprocessOptions): Bitmap {
    if (!OpenCVLoader.initDebug()) {
      return input
    }

    val src = Mat()
    Utils.bitmapToMat(input, src)

    var mat = src
    fun replace(next: Mat) {
      if (mat !== src && mat !== next) {
        mat.release()
      }
      mat = next
    }

    try {
      // Resize
      val resize = options.resize
      if (resize?.enabled == true) {
        replace(resizeToMaxDimension(mat, resize.maxDimension))
      }

      // Grayscale
      val grayscale = options.grayscale
      if (grayscale?.enabled != false) {
        val gray = Mat()
        Imgproc.cvtColor(mat, gray, Imgproc.COLOR_RGBA2GRAY)
        replace(gray)
      }

      // Denoise
      val denoise = options.denoise
      if (denoise?.enabled != false) {
        val denoised = Mat()
        val k = sanitizeOddKernel(denoise?.kernelSize ?: 3)
        when ((denoise?.method ?: "gaussian").lowercase()) {
          "median" -> Imgproc.medianBlur(mat, denoised, k)
          else -> Imgproc.GaussianBlur(mat, denoised, Size(k.toDouble(), k.toDouble()), 0.0)
        }
        replace(denoised)
      }

      // Contrast enhancement (CLAHE)
      val contrast = options.contrast
      if (contrast?.enabled == true && mat.channels() == 1) {
        val clahe = Imgproc.createCLAHE()
        clahe.setClipLimit(contrast.clipLimit)
        clahe.setTilesGridSize(
          Size(contrast.tileGridSize.toDouble(), contrast.tileGridSize.toDouble())
        )
        val contrasted = Mat()
        clahe.apply(mat, contrasted)
        replace(contrasted)
      }

      // Adaptive threshold
      val adaptive = options.adaptiveThreshold
      if (adaptive?.enabled == true && mat.channels() == 1) {
        val th = Mat()
        val blockSize = sanitizeOddKernel(adaptive.blockSize)
        val method =
          when (adaptive.method.lowercase()) {
            "mean" -> Imgproc.ADAPTIVE_THRESH_MEAN_C
            else -> Imgproc.ADAPTIVE_THRESH_GAUSSIAN_C
          }
        Imgproc.adaptiveThreshold(
          mat,
          th,
          255.0,
          method,
          Imgproc.THRESH_BINARY,
          blockSize,
          adaptive.c
        )
        replace(th)
      }

      // Sharpen
      val sharpen = options.sharpen
      if (sharpen?.enabled == true) {
        val sharp = Mat()
        val amount = max(0.0, sharpen.amount)
        val kernel =
          Mat(3, 3, CvType.CV_32F).apply {
            put(
              0,
              0,
              0.0,
              -1.0 * amount,
              0.0,
              -1.0 * amount,
              1.0 + 4.0 * amount,
              -1.0 * amount,
              0.0,
              -1.0 * amount,
              0.0
            )
          }
        Imgproc.filter2D(mat, sharp, -1, kernel)
        replace(sharp)
      }

      // Deskew (best-effort)
      val deskew = options.deskew
      if (deskew?.enabled == true && mat.channels() == 1) {
        replace(deskewBestEffort(mat, deskew.maxAngle))
      }

      val outputBitmap =
        Bitmap.createBitmap(mat.cols(), mat.rows(), Bitmap.Config.ARGB_8888)
      val rgba = Mat()
      if (mat.channels() == 1) {
        Imgproc.cvtColor(mat, rgba, Imgproc.COLOR_GRAY2RGBA)
      } else {
        mat.copyTo(rgba)
      }
      Utils.matToBitmap(rgba, outputBitmap)
      rgba.release()
      return outputBitmap
    } finally {
      src.release()
      if (mat !== src) mat.release()
    }
  }

  private fun resizeToMaxDimension(input: Mat, maxDimension: Int): Mat {
    val maxDim = max(1, maxDimension)
    val w = input.cols()
    val h = input.rows()
    val largest = max(w, h)
    if (largest <= maxDim) return input

    val scale = maxDim.toDouble() / largest.toDouble()
    val newW = max(1, (w * scale).toInt())
    val newH = max(1, (h * scale).toInt())
    val out = Mat()
    Imgproc.resize(input, out, Size(newW.toDouble(), newH.toDouble()), 0.0, 0.0, Imgproc.INTER_AREA)
    return out
  }

  private fun sanitizeOddKernel(value: Int): Int {
    val v = max(3, value)
    return if (v % 2 == 1) v else v + 1
  }

  private fun deskewBestEffort(gray: Mat, maxAngle: Double): Mat {
    val binary = Mat()
    try {
      if (gray.type() != CvType.CV_8UC1) {
        Imgproc.cvtColor(gray, binary, Imgproc.COLOR_RGBA2GRAY)
      } else {
        gray.copyTo(binary)
      }

      // Ensure binary-ish image for contour analysis.
      Imgproc.threshold(binary, binary, 0.0, 255.0, Imgproc.THRESH_BINARY or Imgproc.THRESH_OTSU)

      val contours = ArrayList<MatOfPoint>()
      val hierarchy = Mat()
      Imgproc.findContours(binary, contours, hierarchy, Imgproc.RETR_LIST, Imgproc.CHAIN_APPROX_SIMPLE)
      hierarchy.release()

      if (contours.isEmpty()) return gray

      var maxArea = 0.0
      var maxContour: MatOfPoint? = null
      for (c in contours) {
        val area = Imgproc.contourArea(c)
        if (area > maxArea) {
          maxArea = area
          maxContour = c
        }
      }

      val contour = maxContour ?: return gray
      val contour2f = MatOfPoint2f(*contour.toArray())
      val rr = Imgproc.minAreaRect(contour2f)
      contour2f.release()
      for (c in contours) c.release()

      var angle = rr.angle.toDouble()
      if (rr.size.width < rr.size.height) angle += 90.0

      val limited = max(-maxAngle, min(maxAngle, angle))
      if (abs(limited) < 0.5) return gray

      val center = Point((gray.cols() / 2).toDouble(), (gray.rows() / 2).toDouble())
      val rotMat = Imgproc.getRotationMatrix2D(center, limited, 1.0)
      val rotated = Mat()
      Imgproc.warpAffine(
        gray,
        rotated,
        rotMat,
        Size(gray.cols().toDouble(), gray.rows().toDouble()),
        Imgproc.INTER_LINEAR,
        Core.BORDER_REPLICATE,
        Scalar(255.0)
      )
      return rotated
    } finally {
      binary.release()
    }
  }
}
