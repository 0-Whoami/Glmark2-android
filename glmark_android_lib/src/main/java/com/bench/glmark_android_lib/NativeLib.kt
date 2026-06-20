package com.bench.glmark_android_lib

class NativeLib {

    /**
     * A native method that is implemented by the 'glmark_android_lib' native library,
     * which is packaged with this application.
     */
    external fun stringFromJNI(): String

    companion object {
        // Used to load the 'glmark_android_lib' library on application startup.
        init {
            System.loadLibrary("glmark_android_lib")
        }
    }
}