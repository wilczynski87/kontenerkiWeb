package com.kontenery.service

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PriceIncreaseFormStateTest {
    @Test
    fun `submit requires client percent and inflation url`() {
        assertFalse(PriceIncreaseFormState().canSubmit)
        assertFalse(PriceIncreaseFormState(clientId = 1, percent = "3,5").canSubmit)
        assertTrue(
            PriceIncreaseFormState(
                clientId = 1,
                percent = "3,5",
                inflationUrl = "https://stat.gov.pl",
            ).canSubmit,
        )
    }
}
