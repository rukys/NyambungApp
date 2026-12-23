cmake_minimum_required(VERSION 3.22.1)
project(nyambung C)

set(OPUS_BUILD_SHARED_LIBRARY OFF CACHE BOOL "" FORCE)
set(OPUS_BUILD_TESTING OFF CACHE BOOL "" FORCE)
set(OPUS_BUILD_PROGRAMS OFF CACHE BOOL "" FORCE)
set(OPUS_INSTALL_PKG_CONFIG_MODULE OFF CACHE BOOL "" FORCE)
set(OPUS_INSTALL_CMAKE_CONFIG_MODULE OFF CACHE BOOL "" FORCE)
add_subdirectory(opus EXCLUDE_FROM_ALL)

add_library(nyambung_codec SHARED jni/opus_library_jni.c jni/opus_encoder_jni.c jni/opus_decoder_jni.c)
target_compile_options(nyambung_codec PRIVATE -Wall -Wextra -Werror)
target_link_libraries(nyambung_codec PRIVATE opus)
target_compile_options(opus PRIVATE -O2)
