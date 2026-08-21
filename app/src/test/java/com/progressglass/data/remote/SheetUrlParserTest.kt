package com.progressglass.data.remote

import com.progressglass.domain.model.SheetError
import org.junit.Assert.assertEquals
import org.junit.Test

class SheetUrlParserTest {
    private val parser = SheetUrlParser()
    @Test fun `extracts id from edit url`() = assertEquals("sheet-id_42", parser.parse("https://docs.google.com/spreadsheets/d/sheet-id_42/edit#gid=0"))
    @Test(expected = SheetError.InvalidUrl::class) fun `rejects non Google urls`() { parser.parse("https://example.com/spreadsheets/d/id") }
    @Test(expected = SheetError.InvalidUrl::class) fun `rejects missing id`() { parser.parse("https://docs.google.com/spreadsheets/d/") }
}
