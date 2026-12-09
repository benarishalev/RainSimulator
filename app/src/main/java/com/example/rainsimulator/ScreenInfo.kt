package com.example.rainsimulator

object ScreenInfo {
    var width: Int = 0;
    var height: Int = 0;

    fun update(width: Int, height: Int) {
        this.width = width;
        this.height = height;
    }
}