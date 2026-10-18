package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.engine.KeyframeEngine
import com.example.model.AnimatableProperty
import com.example.model.EasingCurve
import com.example.model.KeyframePoint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("NovaCut AI", appName)
    }

    @Test
    fun `keyframe engine interpolates linearly`() {
        val kfs = listOf(
            KeyframePoint("k1", 0L, AnimatableProperty.SCALE, 1.0f, EasingCurve.LINEAR),
            KeyframePoint("k2", 1000L, AnimatableProperty.SCALE, 2.0f, EasingCurve.LINEAR)
        )
        val midValue = KeyframeEngine.interpolateProperty(kfs, AnimatableProperty.SCALE, 500L, 1.0f)
        assertEquals(1.5f, midValue, 0.01f)
    }

    @Test
    fun `procedural expression evaluates correctly`() {
        val baseVal = 100f
        val evaluated = KeyframeEngine.evaluateExpression("wiggle(4, 20)", AnimatableProperty.POSITION_X, baseVal, 500L)
        assertTrue(evaluated in 70f..130f)
    }
}
