package fr.meteocomparateur

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DepartmentLookupTest {
    @Test
    fun parsesMetropolitanDepartmentCode() {
        assertEquals("52", DepartmentLookup.parseDepartmentCode("""[{"code":"52250","codeDepartement":"52"}]"""))
    }

    @Test
    fun parsesCorsicanDepartmentCodes() {
        assertEquals("2A", DepartmentLookup.parseDepartmentCode("""[{"code":"2A004","codeDepartement":"2A"}]"""))
        assertEquals("2B", DepartmentLookup.parseDepartmentCode("""[{"code":"2B033","codeDepartement":"2B"}]"""))
    }

    @Test
    fun parsesOverseasDepartmentCode() {
        assertEquals("971", DepartmentLookup.parseDepartmentCode("""[{"code":"97105","codeDepartement":"971"}]"""))
    }

    @Test
    fun rejectsMissingOrInvalidDepartmentCode() {
        assertNull(DepartmentLookup.parseDepartmentCode("[]"))
        assertNull(DepartmentLookup.parseDepartmentCode("""[{"code":"99999","codeDepartement":"XX"}]"""))
    }
}
