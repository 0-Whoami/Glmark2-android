# 🚀 Glmark2 Android Benchmark

A professional, high-performance graphics benchmarking suite for **Android Smartphones** and **Wear OS** devices, powered by the industry-standard `glmark2` engine.

---

## ✨ Overview

This project brings the raw power of `glmark2` to the palm of your hand and the wrist of your arm. Designed with a **minimalist aesthetic** and a focus on **technical accuracy**, it allows for precision testing of mobile GPUs without the bloat or distortion of typical mobile apps.

---

## 🛠 Key Features

*   **🎯 Pixel-Accurate Testing**: No more blurry stretching. If you request 400x400, you get 400x400 physical pixels centered on your screen.
*   **📉 Intelligent Downsampling**: Stress test your GPU by rendering in 4K even on a 1080p display—perfectly aspect-ratio corrected and scale-fit.
*   **🌿 Organic Hardware HUD**: Leverage the engine's internal `--annotate` logic. FPS and Scene info are rendered directly by the GPU, keeping the performance data as "close to the metal" as possible.
*   **⌚ Wear OS Optimized**: A dedicated module specifically built for the circular screens and power profiles of modern smartwatches.
*   **📜 Full Terminal Logs**: Don't just get a score. Scroll through the entire `glmark2` log to see GPU vendor strings, extension support, and per-scene breakdowns.
*   **⚙️ Advanced Customization**: Switch between "Vendor Defaults" and "Hardcore Custom" modes where you control resolution, orientation, and EGL configurations.

---

## 🏗 Project Architecture

The project is architected as a **modular shared-engine system**:

```text
Glmark2/
├── :glmark_android_lib   # Native C++ Engine (JNI + glmark2 core)
├── :app                  # Mobile Application (Compose UI)
└── :wear                 # Wear OS Application (Compose for Wear)
```

By separating the **Core Engine** from the **UI Shell**, we ensure that the benchmark results remain consistent and "pure" across all device types.

---

## 🚀 Getting Started

### Prerequisites
*   Android Studio (Latest version)
*   Android NDK & CMake
*   A device running Android 7.0+ (API 24+) or Wear OS 3.0+ (API 30+)

### Building from Source
1.  Clone the repository.
2.  Open in Android Studio.
3.  Let Gradle sync finish (it will automatically configure the C++ toolchain).
4.  Select the `:app` or `:wear` run configuration.
5.  Hit **RUN**!

---

## 📊 Result Interpretation

The final **Glmark2 Score** is a weighted average of all scenes run. For a fair comparison between devices, it is recommended to use the **Standard 1080p** resolution with **RGBA 8888** color depth.

---

## 📜 License

This project is licensed under the GPL-2.0 License - see the `LICENSE` file for details. Base engine logic is part of the original [glmark2](https://github.com/glmark2/glmark2) project.

---

*Built with ❤️ for the Android Graphics Community.*
