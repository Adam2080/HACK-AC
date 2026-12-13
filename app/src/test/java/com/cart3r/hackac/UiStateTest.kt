package com.cart3r.hackac

import org.junit.Assert.assertEquals
import org.junit.Test

class UiStateTest {
    @Test fun defaultTrainingPageIsDisclosed() {
        val state = UiState()
        assertEquals("Security Awareness Demonstration", state.title)
        assert(state.message.contains("authorized security-awareness"))
        assert(state.apiBaseUrl.isEmpty())
    }
}
