package com.bench.glmark_android_lib

import android.content.Context
import android.opengl.GLSurfaceView
import android.util.AttributeSet
import java.io.File
import javax.microedition.khronos.egl.EGL10
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.egl.EGLDisplay
import javax.microedition.khronos.opengles.GL10

class Glmark2View @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    private val args: String = "",
    private val width: Int = -1,
    private val height: Int = -1,
    private val onBenchmarkComplete: (score: Int) -> Unit = {}
) : GLSurfaceView(context, attrs) {

    init {
        setEGLContextClientVersion(2)
        val targetConfig = parseTargetConfig(args)
        if (targetConfig != null) {
            setEGLConfigChooser(Glmark2ConfigChooser(targetConfig))
        } else {
            setEGLConfigChooser(true)
        }

        // Pixel-accurate surface size
        if (width > 0 && height > 0) {
            holder.setFixedSize(width, height)
        }

        setRenderer(Glmark2Renderer())
    }

    /**
     * Returns the actual EGL configuration chosen by the system.
     * This is only available after the surface has been created (onSurfaceCreated).
     */
    fun getActualConfig(): GLVisualConfig? = Glmark2Native.getActualConfig()

    /**
     * Returns the current running scene name and FPS.
     */
    fun getLiveInfo(): Pair<String, Float> = 
        Pair(Glmark2Native.getCurrentScene(), Glmark2Native.getCurrentFps())

    private fun parseTargetConfig(args: String): GLVisualConfig? {
        val regex = Regex("--visual-config\\s+(\\S+)")
        val match = regex.find(args) ?: return null

        // Default if --visual-config is present but empty or partial
        val targetConfig = GLVisualConfig(8, 8, 8, 8, 24, 0, 1)
        val configString = match.groupValues[1]
        configString.split(":").forEach { param ->
            val kv = param.split("=")
            if (kv.size == 2) {
                when (kv[0]) {
                    "red", "r" -> targetConfig.red = kv[1].toInt()
                    "green", "g" -> targetConfig.green = kv[1].toInt()
                    "blue", "b" -> targetConfig.blue = kv[1].toInt()
                    "alpha", "a" -> targetConfig.alpha = kv[1].toInt()
                    "depth", "d" -> targetConfig.depth = kv[1].toInt()
                    "stencil", "s" -> targetConfig.stencil = kv[1].toInt()
                    "buffer", "buf" -> targetConfig.buffer = kv[1].toInt()
                }
            }
        }
        return targetConfig
    }

    private inner class Glmark2Renderer : Renderer {
        private var isFinished = false

        override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
            val logFile = File(context.cacheDir, "glmark2.log")
            Glmark2Native.init(context.assets, args, logFile.absolutePath)
            isFinished = false
        }

        override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
            Glmark2Native.resize(width, height)
        }

        override fun onDrawFrame(gl: GL10?) {
            if (!isFinished && !Glmark2Native.render()) {
                isFinished = true
                val score = Glmark2Native.getScore()
                post { onBenchmarkComplete(score) }
            }
        }
    }

    private class Glmark2ConfigChooser(private val targetConfig: GLVisualConfig) : EGLConfigChooser {
        override fun chooseConfig(egl: EGL10, display: EGLDisplay): EGLConfig? {
            val attribList = intArrayOf(
                EGL10.EGL_RED_SIZE, targetConfig.red,
                EGL10.EGL_GREEN_SIZE, targetConfig.green,
                EGL10.EGL_BLUE_SIZE, targetConfig.blue,
                EGL10.EGL_ALPHA_SIZE, targetConfig.alpha,
                EGL10.EGL_DEPTH_SIZE, targetConfig.depth,
                EGL10.EGL_STENCIL_SIZE, targetConfig.stencil,
                EGL10.EGL_BUFFER_SIZE, targetConfig.buffer,
                EGL10.EGL_RENDERABLE_TYPE, 4,
                EGL10.EGL_NONE
            )

            val numConfigs = IntArray(1)
            egl.eglChooseConfig(display, attribList, null, 0, numConfigs)
            if (numConfigs[0] <= 0) return null

            val configs = arrayOfNulls<EGLConfig>(numConfigs[0])
            egl.eglChooseConfig(display, attribList, configs, numConfigs[0], numConfigs)

            var bestScore = Int.MIN_VALUE
            var bestConfig: EGLConfig? = configs[0]

            for (config in configs) {
                if (config == null) continue
                val vc = GLVisualConfig().apply {
                    red = findAttrib(egl, display, config, EGL10.EGL_RED_SIZE)
                    green = findAttrib(egl, display, config, EGL10.EGL_GREEN_SIZE)
                    blue = findAttrib(egl, display, config, EGL10.EGL_BLUE_SIZE)
                    alpha = findAttrib(egl, display, config, EGL10.EGL_ALPHA_SIZE)
                    depth = findAttrib(egl, display, config, EGL10.EGL_DEPTH_SIZE)
                    stencil = findAttrib(egl, display, config, EGL10.EGL_STENCIL_SIZE)
                    buffer = findAttrib(egl, display, config, EGL10.EGL_BUFFER_SIZE)
                }
                val score = Glmark2Native.scoreConfig(vc, targetConfig)
                if (score > bestScore) {
                    bestScore = score
                    bestConfig = config
                }
            }
            return bestConfig
        }

        private fun findAttrib(egl: EGL10, display: EGLDisplay, config: EGLConfig, attr: Int): Int {
            val value = IntArray(1)
            return if (egl.eglGetConfigAttrib(display, config, attr, value)) value[0] else 0
        }
    }
}
