package com.smartocr

import android.graphics.Bitmap
import android.os.SystemClock
import com.facebook.react.bridge.*
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.util.concurrent.Executors

class SmartOcrModule(
    reactContext: ReactApplicationContext
) : ReactContextBaseJavaModule(reactContext) {

    companion object {
        const val NAME = "SmartOCR"
    }

    private val executor = Executors.newSingleThreadExecutor()

    override fun getName(): String {
        return NAME
    }

    @ReactMethod
    fun scanImageWithOptions(options: ReadableMap, promise: Promise) {
        scanImageInternal(
            path = options.getString("path"),
            enhance = options.optBoolean("enhance", false),
            preprocess = SmartOcrPreprocessOptions.fromReadableMap(options.optMap("preprocess")),
            promise = promise,
        )
    }

    @ReactMethod
    fun scanImage(path: String, promise: Promise) {
        scanImageInternal(
            path = path,
            enhance = true,
            preprocess = SmartOcrPreprocessOptions(),
            promise = promise,
        )
    }

    private fun scanImageInternal(
        path: String?,
        enhance: Boolean,
        preprocess: SmartOcrPreprocessOptions,
        promise: Promise,
    ) {
        if (path.isNullOrBlank()) {
            promise.reject("SMART_OCR_INVALID_PATH", "Expected 'path' to be a non-empty string")
            return
        }

        executor.execute {
            val startedAt = SystemClock.elapsedRealtime()
            var original: Bitmap? = null
            var processed: Bitmap? = null

            try {
                original = SmartOcrBitmapLoader.load(path, preprocess.resize?.maxDimension)
                processed = if (enhance) SmartOcrImagePreprocessor.process(original, preprocess) else original

                val image = InputImage.fromBitmap(processed, 0)
                val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

                recognizer.process(image)
                    .addOnSuccessListener { recognized ->
                        val processingTimeMs = (SystemClock.elapsedRealtime() - startedAt).toDouble()
                        val payload = SmartOcrResultMapper.toWritableMap(
                            recognizedText = recognized,
                            imageBitmap = processed,
                            processingTimeMs = processingTimeMs,
                        )
                        promise.resolve(payload)
                    }
                    .addOnFailureListener { e ->
                        promise.reject("SMART_OCR_OCR_FAILED", e.message, e)
                    }
                    .addOnCompleteListener {
                        recognizer.close()
                        if (processed != null && processed !== original) processed?.recycle()
                        original?.recycle()
                    }
            } catch (e: SmartOcrImageLoadException) {
                promise.reject("SMART_OCR_IMAGE_LOAD_FAILED", e.message, e)
                if (processed != null && processed !== original) processed?.recycle()
                original?.recycle()
            } catch (e: Exception) {
                promise.reject("SMART_OCR_OCR_FAILED", e.message, e)
                if (processed != null && processed !== original) processed?.recycle()
                original?.recycle()
            }
        }
    }

    private fun ReadableMap.optBoolean(key: String, defaultValue: Boolean): Boolean {
        return if (hasKey(key) && !isNull(key)) getBoolean(key) else defaultValue
    }

    private fun ReadableMap.optMap(key: String): ReadableMap? {
        return if (hasKey(key) && !isNull(key)) getMap(key) else null
    }
}
