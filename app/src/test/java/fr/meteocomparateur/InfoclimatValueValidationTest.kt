package fr.meteocomparateur

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class InfoclimatValueValidationTest {
    @Test fun finiteRejectsNanAndInfinity() {
        assertEquals(12.5, InfoclimatValueValidation.finite(12.5), 0.0)
        assertNull(InfoclimatValueValidation.finite(Double.NaN))
        assertNull(InfoclimatValueValidation.finite(Double.POSITIVE_INFINITY))
    }

    @Test fun nonNegativeRejectsNegativeAndNonFiniteValues() {
        assertEquals(0.0, InfoclimatValueValidation.nonNegative(0.0), 0.0)
        assertEquals(2.4, InfoclimatValueValidation.nonNegative(2.4), 0.0)
        assertNull(InfoclimatValueValidation.nonNegative(-0.1))
        assertNull(InfoclimatValueValidation.nonNegative(Double.NaN))
    }

    @Test fun percentageAcceptsOnlyTheInclusiveZeroToHundredRange() {
        assertEquals(0.0, InfoclimatValueValidation.percentage(0.0), 0.0)
        assertEquals(100.0, InfoclimatValueValidation.percentage(100.0), 0.0)
        assertNull(InfoclimatValueValidation.percentage(-1.0))
        assertNull(InfoclimatValueValidation.percentage(100.1))
        assertNull(InfoclimatValueValidation.percentage(Double.NaN))
    }
}
