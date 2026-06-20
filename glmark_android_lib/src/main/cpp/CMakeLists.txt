cmake_minimum_required(VERSION 3.22.1)
project("glmark_android_lib")

set(GLMARK2_SRC_DIR ${CMAKE_CURRENT_SOURCE_DIR}/glmark2)
set(OUR_SRC_DIR ${CMAKE_CURRENT_SOURCE_DIR}/src)

add_definitions(-DGLMARK2_USE_GLESv2)
add_definitions(-DGLMARK_DATA_PATH="")
add_definitions(-DGLMARK_VERSION="2023.01")

include_directories(
    ${OUR_SRC_DIR}
    ${GLMARK2_SRC_DIR}
    ${GLMARK2_SRC_DIR}/libmatrix
    ${GLMARK2_SRC_DIR}/scene-ideas
    ${GLMARK2_SRC_DIR}/scene-terrain
    ${GLMARK2_SRC_DIR}/libpng
    ${GLMARK2_SRC_DIR}/glad/include
)

set(LIBMATRIX_SOURCES
    ${GLMARK2_SRC_DIR}/libmatrix/log.cc
    ${GLMARK2_SRC_DIR}/libmatrix/mat.cc
    ${GLMARK2_SRC_DIR}/libmatrix/program.cc
    ${GLMARK2_SRC_DIR}/libmatrix/shader-source.cc
    ${GLMARK2_SRC_DIR}/libmatrix/util.cc
)

set(LIBPNG_SOURCES
    ${GLMARK2_SRC_DIR}/libpng/png.c
    ${GLMARK2_SRC_DIR}/libpng/pngerror.c
    ${GLMARK2_SRC_DIR}/libpng/pnggccrd.c
    ${GLMARK2_SRC_DIR}/libpng/pngget.c
    ${GLMARK2_SRC_DIR}/libpng/pngmem.c
    ${GLMARK2_SRC_DIR}/libpng/pngpread.c
    ${GLMARK2_SRC_DIR}/libpng/pngread.c
    ${GLMARK2_SRC_DIR}/libpng/pngrio.c
    ${GLMARK2_SRC_DIR}/libpng/pngrtran.c
    ${GLMARK2_SRC_DIR}/libpng/pngrutil.c
    ${GLMARK2_SRC_DIR}/libpng/pngset.c
    ${GLMARK2_SRC_DIR}/libpng/pngtrans.c
    ${GLMARK2_SRC_DIR}/libpng/pngvcrd.c
    ${GLMARK2_SRC_DIR}/libpng/pngwio.c
    ${GLMARK2_SRC_DIR}/libpng/pngwrite.c
    ${GLMARK2_SRC_DIR}/libpng/pngwtran.c
    ${GLMARK2_SRC_DIR}/libpng/pngwutil.c
)

set(IDEAS_SOURCES
    ${GLMARK2_SRC_DIR}/scene-ideas/a.cc
    ${GLMARK2_SRC_DIR}/scene-ideas/d.cc
    ${GLMARK2_SRC_DIR}/scene-ideas/e.cc
    ${GLMARK2_SRC_DIR}/scene-ideas/i.cc
    ${GLMARK2_SRC_DIR}/scene-ideas/lamp.cc
    ${GLMARK2_SRC_DIR}/scene-ideas/logo.cc
    ${GLMARK2_SRC_DIR}/scene-ideas/m.cc
    ${GLMARK2_SRC_DIR}/scene-ideas/n.cc
    ${GLMARK2_SRC_DIR}/scene-ideas/o.cc
    ${GLMARK2_SRC_DIR}/scene-ideas/s.cc
    ${GLMARK2_SRC_DIR}/scene-ideas/splines.cc
    ${GLMARK2_SRC_DIR}/scene-ideas/t.cc
    ${GLMARK2_SRC_DIR}/scene-ideas/table.cc
)

set(TERRAIN_SOURCES
    ${GLMARK2_SRC_DIR}/scene-terrain/base-renderer.cpp
    ${GLMARK2_SRC_DIR}/scene-terrain/blur-renderer.cpp
    ${GLMARK2_SRC_DIR}/scene-terrain/copy-renderer.cpp
    ${GLMARK2_SRC_DIR}/scene-terrain/luminance-renderer.cpp
    ${GLMARK2_SRC_DIR}/scene-terrain/normal-from-height-renderer.cpp
    ${GLMARK2_SRC_DIR}/scene-terrain/overlay-renderer.cpp
    ${GLMARK2_SRC_DIR}/scene-terrain/renderer-chain.cpp
    ${GLMARK2_SRC_DIR}/scene-terrain/simplex-noise-renderer.cpp
    ${GLMARK2_SRC_DIR}/scene-terrain/terrain-renderer.cpp
    ${GLMARK2_SRC_DIR}/scene-terrain/texture-renderer.cpp
)

set(GLAD_SOURCES
    ${GLMARK2_SRC_DIR}/glad/src/egl.c
    ${GLMARK2_SRC_DIR}/glad/src/gles2.c
)

set(OUR_SOURCES
    ${OUR_SRC_DIR}/android.cpp
    ${OUR_SRC_DIR}/canvas-android.cpp
    ${OUR_SRC_DIR}/image-reader.cpp
)

set(MAIN_SOURCES
    ${GLMARK2_SRC_DIR}/benchmark.cpp
    ${GLMARK2_SRC_DIR}/benchmark-collection.cpp
    ${GLMARK2_SRC_DIR}/gl-headers.cpp
    ${GLMARK2_SRC_DIR}/main-loop.cpp
    ${GLMARK2_SRC_DIR}/mesh.cpp
    ${GLMARK2_SRC_DIR}/model.cpp
    ${GLMARK2_SRC_DIR}/options.cpp
    ${GLMARK2_SRC_DIR}/results-file.cpp
    ${GLMARK2_SRC_DIR}/scene.cpp
    ${GLMARK2_SRC_DIR}/scene-buffer.cpp
    ${GLMARK2_SRC_DIR}/scene-build.cpp
    ${GLMARK2_SRC_DIR}/scene-bump.cpp
    ${GLMARK2_SRC_DIR}/scene-clear.cpp
    ${GLMARK2_SRC_DIR}/scene-conditionals.cpp
    ${GLMARK2_SRC_DIR}/scene-default-options.cpp
    ${GLMARK2_SRC_DIR}/scene-desktop.cpp
    ${GLMARK2_SRC_DIR}/scene-effect-2d.cpp
    ${GLMARK2_SRC_DIR}/scene-function.cpp
    ${GLMARK2_SRC_DIR}/scene-grid.cpp
    ${GLMARK2_SRC_DIR}/scene-ideas.cpp
    ${GLMARK2_SRC_DIR}/scene-jellyfish.cpp
    ${GLMARK2_SRC_DIR}/scene-loop.cpp
    ${GLMARK2_SRC_DIR}/scene-pulsar.cpp
    ${GLMARK2_SRC_DIR}/scene-refract.cpp
    ${GLMARK2_SRC_DIR}/scene-shading.cpp
    ${GLMARK2_SRC_DIR}/scene-shadow.cpp
    ${GLMARK2_SRC_DIR}/scene-terrain.cpp
    ${GLMARK2_SRC_DIR}/scene-texture.cpp
    ${GLMARK2_SRC_DIR}/texture.cpp
    ${GLMARK2_SRC_DIR}/shared-library.cpp
    ${GLMARK2_SRC_DIR}/text-renderer.cpp
    ${GLMARK2_SRC_DIR}/gl-visual-config.cpp
    ${GLMARK2_SRC_DIR}/gl-state-egl.cpp
)

add_library(${CMAKE_PROJECT_NAME} SHARED
    ${OUR_SOURCES}
    ${MAIN_SOURCES}
    ${TERRAIN_SOURCES}
    ${LIBMATRIX_SOURCES}
    ${LIBPNG_SOURCES}
    ${IDEAS_SOURCES}
    ${GLAD_SOURCES}
)

target_link_libraries(${CMAKE_PROJECT_NAME}
    android
    log
    EGL
    GLESv2
    z
    dl
)