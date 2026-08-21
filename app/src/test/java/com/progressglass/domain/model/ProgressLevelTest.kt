package com.progressglass.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProgressLevelTest {
    @Test fun `maps values one through seven`() { assertEquals(ProgressLevel.GREAT, ProgressLevel.fromValue(6)); assertEquals(ProgressLevel.DISASTER, ProgressLevel.fromValue(1)) }
    @Test fun `rejects invalid values`() { assertNull(ProgressLevel.fromValue(0)); assertNull(ProgressLevel.fromValue(8)) }
}
