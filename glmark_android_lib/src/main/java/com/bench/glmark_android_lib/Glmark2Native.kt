package com.bench.glmark_android_lib

import android.content.res.AssetManager

object Glmark2Native {
    init {
        System.loadLibrary("glmark_android_lib")
    }

    external fun init(
        assetManager: AssetManager,
        args: String?,
        logFilePath: String?,
        argFilePath: String?
    )

    external fun resize(w: Int, h: Int)
    external fun render(): Boolean
    external fun getScore(): Int
    external fun scoreConfig(vc: GLVisualConfig, target: GLVisualConfig): Int
}
