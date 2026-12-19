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

    fun scaleBlurRadius(radius: Float): Float =
        radius * (blurPercent / 100f) * (backgroundBlurPercent / 100f)

    companion object {
        const val PARAM_COUNT = 42

        fun tuneParams(base: FloatArray, offsets: FloatArray, slotMask: Long): FloatArray {
            require(base.size == PARAM_COUNT)
            require(offsets.size == PARAM_COUNT)
            require(slotMask ushr PARAM_COUNT == 0L)
            require(base.all(Float::isFinite))
            require(offsets.all { it.isFinite() && it in -50f..50f })

            return base.copyOf().also { tuned ->
                for (index in 0 until PARAM_COUNT) {
                    if (slotMask and (1L shl index) == 0L) continue
                    val value = base[index]
                    val offset = offsets[index]
                    tuned[index] = if (value == 0f) offset else value * (1f + offset / 10f)
                }
            }
        }
    }
}
