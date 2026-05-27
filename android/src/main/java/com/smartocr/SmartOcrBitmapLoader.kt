package com.smartocr

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.File
import kotlin.math.max

object SmartOcrBitmapLoader {
  fun load(path: String, maxDimension: Int? = null): Bitmap {
    val normalizedPath =
      if (path.startsWith("file://")) path.removePrefix("file://") else path

    val file = File(normalizedPath)
    if (!file.exists()) {
      throw SmartOcrImageLoadException("Image file does not exist at path: $normalizedPath")
    }

    if (maxDimension == null || maxDimension <= 0) {
      return BitmapFactory.decodeFile(normalizedPath)
        ?: throw SmartOcrImageLoadException("Failed to decode bitmap at path: $normalizedPath")
    }

    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(normalizedPath, bounds)

    val srcW = max(1, bounds.outWidth)
    val srcH = max(1, bounds.outHeight)

    var inSampleSize = 1
    while (srcW / inSampleSize > maxDimension || srcH / inSampleSize > maxDimension) {
      inSampleSize *= 2
    }

    val opts =
      BitmapFactory.Options().apply {
        inSampleSize = max(1, inSampleSize)
        inPreferredConfig = Bitmap.Config.ARGB_8888
      }

    return BitmapFactory.decodeFile(normalizedPath, opts)
      ?: throw SmartOcrImageLoadException("Failed to decode bitmap at path: $normalizedPath")
  }
}
