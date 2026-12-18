cmake_minimum_required(VERSION 3.22.1)
project(bbkcore C)

set(SHARED_CORE_DIR "${CMAKE_CURRENT_SOURCE_DIR}/../../../../../core")

add_library(bbkcore SHARED
    "${SHARED_CORE_DIR}/BBKCoreBridge.c"
    "${CMAKE_CURRENT_SOURCE_DIR}/jni_bridge.c"
)

target_include_directories(bbkcore PRIVATE "${SHARED_CORE_DIR}")
target_compile_options(bbkcore PRIVATE -O3 -std=gnu11 -Wno-unused-function -Wno-unused-variable)

find_library(jnigraphics-lib jnigraphics)
find_library(log-lib log)

target_link_libraries(bbkcore
    ${jnigraphics-lib}
    ${log-lib}
)
