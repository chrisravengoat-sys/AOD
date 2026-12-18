package com.example

import com.example.model.AodConfig
import com.example.model.AodDuration
import com.example.model.AodPresets
import com.example.model.CustomizationCatalog
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun customizationCatalogHasOver200Features() {
        assertTrue(
            "Expected over 200 customization features, found ${CustomizationCatalog.totalCount}",
            CustomizationCatalog.totalCount >= 200
        )
    }

    @Test
    fun durationOptionsMatch5_15_30_Never() {
        val seconds = AodDuration.entries.map { it.seconds }
        assertEquals(listOf(5, 15, 30, null), seconds)
    }

    @Test
    fun aodConfigMoshiRoundTripPreservesAllPresets() {
        val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
        val adapter = moshi.adapter(AodConfig::class.java)
        AodPresets.builtInPresets.forEach { preset ->
            val json = adapter.toJson(preset.config)
            val parsed = adapter.fromJson(json)
            assertEquals(preset.config, parsed)
        }
    }
}
