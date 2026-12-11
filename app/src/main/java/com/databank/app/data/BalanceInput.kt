package com.databank.app.data

/**
 * Parses a user-entered balance safely.
 * Rejects blank, negative, NaN, and infinite values.
 */
fun parseRemainingGb(input: String): Double? {
    val value = input.trim().toDoubleOrNull() ?: return null
    return value.takeIf { it.isFinite() && it >= 0.0 }
}
