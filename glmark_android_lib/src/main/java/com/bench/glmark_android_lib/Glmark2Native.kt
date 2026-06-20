package com.bench.glmark_android_lib

import android.content.res.AssetManager

object Glmark2Native {
    init {
        System.loadLibrary("glmark_android_lib")
    }

    external fun init(assetManager: AssetManager, args: String?, logFilePath: String?)
    external fun resize(w: Int, h: Int)
    external fun render(): Boolean
    external fun getScore(): Int
    external fun done()
    external fun scoreConfig(vc: GLVisualConfig, target: GLVisualConfig): Int
    external fun getSceneInfo(assetManager: AssetManager): Array<SceneInfo>
    external fun getActualConfig(): GLVisualConfig?
    external fun getCurrentScene(): String
    external fun getCurrentFps(): Float
}
