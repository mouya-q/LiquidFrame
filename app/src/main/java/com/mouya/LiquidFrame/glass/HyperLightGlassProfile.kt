package com.mouya.LiquidFrame.glass

data class HyperLightGlassProfile(
    val params: FloatArray,
    val blurPercent: Int,
    val backgroundBlurPercent: Int,
    val revision: Long,
    val versionCode: Int,
) {
    init {
        require(params.size == PARAM_COUNT)
        require(params.all(Float::isFinite))
        require(blurPercent in 0..200)
        require(backgroundBlurPercent in 0..200)
    }

    operator fun get(index: Int): Float = params[index]

    companion object {
        const val PARAM_COUNT = 42
    }
}
