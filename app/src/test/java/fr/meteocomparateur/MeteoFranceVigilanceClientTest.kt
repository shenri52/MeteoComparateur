package fr.meteocomparateur

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MeteoFranceVigilanceClientTest {
    private fun page(today: String, tomorrow: String = "") = """
        Vigilance météo et crues pour Samedi 26 décembre
        Définition de la vigilance rouge
        Nom des départements en vigilance rouge:
        $today
        Définition de la vigilance orange
        Nom des départements en vigilance orange:
        Définition de la vigilance jaune
        1 département en Jaune
        $tomorrow
        Vigilance météo et crues pour Dimanche 27 décembre
        Définition de la vigilance rouge
        Nom des départements en vigilance rouge:
        Haute-Marne (52)
    """.trimIndent()

    @Test
    fun returnsRedWhenDepartmentIsInCurrentRedList() {
        val text = page("Haute-Marne (52)", "Ariège (09)")
        assertEquals(DepartmentVigilance.RED, MeteoFranceVigilanceClient.parseCurrentDayLevel(text, "52"))
    }

    @Test
    fun returnsOrangeWhenDepartmentIsInCurrentOrangeList() {
        val text = page(today = "", tomorrow = "")
            .replace(
                "Nom des départements en vigilance orange:\nDéfinition",
                "Nom des départements en vigilance orange:\nHaute-Marne (52)\nDéfinition"
            )
        assertEquals(DepartmentVigilance.ORANGE, MeteoFranceVigilanceClient.parseCurrentDayLevel(text, "52"))
    }

    @Test
    fun returnsYellowWhenDepartmentIsInCurrentYellowList() {
        val text = page(today = "", tomorrow = "")
            .replace("1 département en Jaune", "1 département en Jaune\nHaute-Marne (52)")
        assertEquals(DepartmentVigilance.YELLOW, MeteoFranceVigilanceClient.parseCurrentDayLevel(text, "52"))
    }

    @Test
    fun ignoresTomorrowAndReturnsGreenWhenCurrentDayHasNoAlert() {
        val text = page(today = "", tomorrow = "Ariège (09)")
        assertEquals(DepartmentVigilance.GREEN, MeteoFranceVigilanceClient.parseCurrentDayLevel(text, "52"))
    }


    @Test
    fun doesNotInferGreenForOverseasDepartmentsOutsideTheMainlandLists() {
        assertNull(MeteoFranceVigilanceClient.parseCurrentDayLevel(page("", ""), "974"))
    }

    @Test
    fun usesOfficialSpecialWidgetRoutesForReunionAndMayotte() {
        assertEquals("vigilance/reunion", meteoFranceWidgetPath("974"))
        assertEquals("vigilance/mayotte", meteoFranceWidgetPath("976"))
        assertEquals("vigilance-departement/52", meteoFranceWidgetPath("52"))
        assertNull(meteoFranceWidgetPath("XX"))
    }

    @Test
    fun returnsNullWhenPageCannotBeReliablyParsed() {
        assertNull(MeteoFranceVigilanceClient.parseCurrentDayLevel("Page indisponible", "52"))
        assertNull(MeteoFranceVigilanceClient.parseCurrentDayLevel(page("", ""), "XX"))
    }
}
