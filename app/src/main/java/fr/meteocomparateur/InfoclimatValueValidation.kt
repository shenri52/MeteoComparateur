package fr.meteocomparateur

/** Shared validation for fresh and cached Infoclimat values. */
internal object InfoclimatValueValidation {
    fun finite(value: Double?): Double? = value?.takeIf { it.isFinite() }

    fun nonNegative(value: Double?): Double? = finite(value)?.takeIf { it >= 0.0 }

    fun percentage(value: Double?): Double? = finite(value)?.takeIf { it in 0.0..100.0 }
}
