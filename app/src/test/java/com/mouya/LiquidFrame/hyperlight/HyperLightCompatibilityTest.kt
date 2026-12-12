package com.mouya.LiquidFrame.hyperlight

import com.mouya.LiquidFrame.glass.HyperLightGlassProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HyperLightCompatibilityTest {

    @Test
    fun minimumVersionIsEnforced() {
        assertFalse(HyperLightVersion.isSupported(null))
        assertFalse(HyperLightVersion.isSupported("unknown"))
        assertFalse(HyperLightVersion.isSupported("1.2.4"))
        assertFalse(HyperLightVersion.isSupported("1.1.99"))
        assertTrue(HyperLightVersion.isSupported("1.2.5"))
        assertTrue(HyperLightVersion.isSupported("1.2.6"))
        assertTrue(HyperLightVersion.isSupported("1.3.0"))
        assertTrue(HyperLightVersion.isSupported("2.0.0"))
        assertTrue(HyperLightVersion.isSupported("1.2.5-beta"))
    }

    @Test
    fun onlyMaskedSlotsReceiveHyperLightOffsets() {
        val base = FloatArray(HyperLightGlassProfile.PARAM_COUNT) { 1f }
        val offsets = FloatArray(HyperLightGlassProfile.PARAM_COUNT)
        base[0] = 0.67f
        base[3] = 0f
        offsets[0] = 10f
        offsets[1] = 30f
        offsets[3] = 0.25f
        val mask = (1L shl 0) or (1L shl 3)

        val tuned = HyperLightGlassProfile.tuneParams(base, offsets, mask)

        assertEquals(1.34f, tuned[0], 0.0001f)
        assertEquals(1f, tuned[1], 0.0001f)
        assertEquals(0.25f, tuned[3], 0.0001f)
        assertEquals(1f, base[1], 0.0001f)
    }

    @Test
    fun glassAndBackgroundBlurScalesAreAppliedOnce() {
        val profile = HyperLightGlassProfile(
            params = FloatArray(HyperLightGlassProfile.PARAM_COUNT),
            blurPercent = 50,
            backgroundBlurPercent = 200,
            revision = 1L,
            versionCode = 100,
        )

        assertEquals(24f, profile.scaleBlurRadius(24f), 0.0001f)

        val disabled = profile.copy(blurPercent = 0)
        assertEquals(0f, disabled.scaleBlurRadius(24f), 0.0001f)
    }
}
