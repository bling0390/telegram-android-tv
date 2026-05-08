cmake_minimum_required(VERSION 3.22.1)

project(tdjson_bridge)

add_library(tdjson_bridge SHARED tdjson_bridge.cpp)

target_link_libraries(
    tdjson_bridge
    android
    dl
    log
)
