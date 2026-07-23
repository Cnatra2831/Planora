package com.example.planora.localization

private val westernDigits = "0123456789"
private val persianDigits = "۰۱۲۳۴۵۶۷۸۹"

fun String.withPersianDigits(enabled: Boolean): String {
    if (!enabled) return this
    return buildString(length) {
        this@withPersianDigits.forEach { character ->
            val index = westernDigits.indexOf(character)
            append(if (index >= 0) persianDigits[index] else character)
        }
    }
}

fun Number.formatLocalizedDigits(usePersianDigits: Boolean): String = toString().withPersianDigits(usePersianDigits)
