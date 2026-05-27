package com.smartocr

import com.facebook.react.bridge.ReadableMap

data class SmartOcrPreprocessOptions(
  val resize: Resize? = null,
  val grayscale: Toggle? = null,
  val denoise: Denoise? = null,
  val contrast: Contrast? = null,
  val adaptiveThreshold: AdaptiveThreshold? = null,
  val sharpen: Sharpen? = null,
  val deskew: Deskew? = null,
) {
  data class Resize(val enabled: Boolean = true, val maxDimension: Int = 2000)
  data class Toggle(val enabled: Boolean = true)
  data class Denoise(
    val enabled: Boolean = true,
    val method: String = "gaussian",
    val kernelSize: Int = 3,
  )

  data class Contrast(
    val enabled: Boolean = true,
    val clipLimit: Double = 2.0,
    val tileGridSize: Int = 8,
  )

  data class AdaptiveThreshold(
    val enabled: Boolean = true,
    val method: String = "gaussian",
    val blockSize: Int = 35,
    val c: Double = 10.0,
  )

  data class Sharpen(val enabled: Boolean = true, val amount: Double = 1.0)
  data class Deskew(val enabled: Boolean = true, val maxAngle: Double = 15.0)

  companion object {
    fun fromReadableMap(map: ReadableMap?): SmartOcrPreprocessOptions {
      if (map == null) return SmartOcrPreprocessOptions()

      fun ReadableMap.optMap(key: String): ReadableMap? =
        if (hasKey(key) && !isNull(key)) getMap(key) else null

      fun ReadableMap.optBool(key: String, defaultValue: Boolean): Boolean =
        if (hasKey(key) && !isNull(key)) getBoolean(key) else defaultValue

      fun ReadableMap.optInt(key: String, defaultValue: Int): Int =
        if (hasKey(key) && !isNull(key)) getInt(key) else defaultValue

      fun ReadableMap.optDouble(key: String, defaultValue: Double): Double =
        if (hasKey(key) && !isNull(key)) getDouble(key) else defaultValue

      fun ReadableMap.optString(key: String, defaultValue: String): String =
        if (hasKey(key) && !isNull(key)) getString(key) ?: defaultValue else defaultValue

      val resizeMap = map.optMap("resize")
      val grayscaleMap = map.optMap("grayscale")
      val denoiseMap = map.optMap("denoise")
      val contrastMap = map.optMap("contrast")
      val adaptiveMap = map.optMap("adaptiveThreshold")
      val sharpenMap = map.optMap("sharpen")
      val deskewMap = map.optMap("deskew")

      return SmartOcrPreprocessOptions(
        resize =
          resizeMap?.let {
            Resize(
              enabled = it.optBool("enabled", true),
              maxDimension = it.optInt("maxDimension", 2000),
            )
          },
        grayscale = grayscaleMap?.let { Toggle(enabled = it.optBool("enabled", true)) },
        denoise =
          denoiseMap?.let {
            Denoise(
              enabled = it.optBool("enabled", true),
              method = it.optString("method", "gaussian"),
              kernelSize = it.optInt("kernelSize", 3),
            )
          },
        contrast =
          contrastMap?.let {
            Contrast(
              enabled = it.optBool("enabled", true),
              clipLimit = it.optDouble("clipLimit", 2.0),
              tileGridSize = it.optInt("tileGridSize", 8),
            )
          },
        adaptiveThreshold =
          adaptiveMap?.let {
            AdaptiveThreshold(
              enabled = it.optBool("enabled", true),
              method = it.optString("method", "gaussian"),
              blockSize = it.optInt("blockSize", 35),
              c = it.optDouble("c", 10.0),
            )
          },
        sharpen =
          sharpenMap?.let {
            Sharpen(
              enabled = it.optBool("enabled", true),
              amount = it.optDouble("amount", 1.0),
            )
          },
        deskew =
          deskewMap?.let {
            Deskew(
              enabled = it.optBool("enabled", true),
              maxAngle = it.optDouble("maxAngle", 15.0),
            )
          }
      )
    }
  }
}

