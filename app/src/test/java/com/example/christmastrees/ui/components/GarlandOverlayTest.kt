package com.example.christmastrees.ui.components

import org.junit.Assert.*
import org.junit.Test

class GarlandOverlayTest {

    @Test
    fun `GarlandOverlay function exists`() {
        val garlandOverlayClass = Class.forName("com.example.christmastrees.ui.components.GarlandOverlayKt")
        val methods = garlandOverlayClass.declaredMethods
        assertTrue(methods.any { it.name == "GarlandOverlay" })
    }

    @Test
    fun `BulbData class exists`() {
        val bulbDataClass = Class.forName("com.example.christmastrees.ui.components.BulbData")
        assertNotNull(bulbDataClass)
    }

    @Test
    fun `BulbData has equals method`() {
        val bulbDataClass = Class.forName("com.example.christmastrees.ui.components.BulbData")
        val methods = bulbDataClass.declaredMethods
        assertTrue(methods.any { it.name == "equals" })
    }

    @Test
    fun `BulbData has hashCode method`() {
        val bulbDataClass = Class.forName("com.example.christmastrees.ui.components.BulbData")
        val methods = bulbDataClass.declaredMethods
        assertTrue(methods.any { it.name == "hashCode" })
    }

    @Test
    fun `BulbData has toString method`() {
        val bulbDataClass = Class.forName("com.example.christmastrees.ui.components.BulbData")
        val methods = bulbDataClass.declaredMethods
        assertTrue(methods.any { it.name == "toString" })
    }

    @Test
    fun `BulbData has fraction field`() {
        val bulbDataClass = Class.forName("com.example.christmastrees.ui.components.BulbData")
        val fields = bulbDataClass.declaredFields
        assertTrue(fields.any { it.name == "fraction" })
    }

    @Test
    fun `BulbData has color field`() {
        val bulbDataClass = Class.forName("com.example.christmastrees.ui.components.BulbData")
        val fields = bulbDataClass.declaredFields
        assertTrue(fields.any { it.name == "color" })
    }

    @Test
    fun `BulbData has phase field`() {
        val bulbDataClass = Class.forName("com.example.christmastrees.ui.components.BulbData")
        val fields = bulbDataClass.declaredFields
        assertTrue(fields.any { it.name == "phase" })
    }
}
