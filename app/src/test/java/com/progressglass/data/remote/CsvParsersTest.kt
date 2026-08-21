package com.progressglass.data.remote

import com.progressglass.domain.model.ProgressLevel
import com.progressglass.domain.model.SheetError
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class CsvParsersTest {
    @Test fun `status parser tolerates case and optional fields`() {
        val status = CsvStatusParser().parse("""VALUE, KEY
             87 , progress_value
             6 , CURRENT_LEVEL
             Portfolio , progress_label""".trimIndent(), Instant.EPOCH)
        assertEquals(ProgressLevel.GREAT, status.level); assertEquals(87.0, status.progressValue); assertEquals("Portfolio", status.progressLabel)
    }
    @Test fun `messages parser handles reordered and quoted columns`() {
        val messages = CsvMessageParser().parse("""text,enabled,level,id,weight
            "Great, keep going!",false,6,a,2
            Nice work,,6,b,""".trimIndent())
        assertEquals(2, messages.size); assertFalse(messages.first().enabled); assertEquals(2, messages.first().weight); assertEquals(1, messages.last().weight)
    }
    @Test(expected = SheetError.DuplicateMessageIds::class) fun `duplicate ids are rejected`() { CsvMessageParser().parse("""id,level,text
        a,1,One
        a,2,Two""".trimIndent()) }
    @Test(expected = SheetError.CurrentLevelInvalid::class) fun `invalid status level is rejected`() { CsvStatusParser().parse("""key,value
        current_level,8""".trimIndent(), Instant.EPOCH) }
}
