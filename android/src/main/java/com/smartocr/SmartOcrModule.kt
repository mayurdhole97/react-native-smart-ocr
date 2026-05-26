package com.smartocr

import com.facebook.react.bridge.ReactApplicationContext

class SmartOcrModule(reactContext: ReactApplicationContext) :
  NativeSmartOcrSpec(reactContext) {

  override fun multiply(a: Double, b: Double): Double {
    return a * b
  }

  companion object {
    const val NAME = NativeSmartOcrSpec.NAME
  }
}
