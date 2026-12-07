package com.example.core.util

import java.text.NumberFormat
import java.util.Locale

object ChipFormatter {
  fun formatFull(amount: Long): String {
    val formatter = NumberFormat.getIntegerInstance(Locale.US)
    return formatter.format(amount)
  }

  fun formatCompact(amount: Long): String {
    return when {
      amount >= 1_000_000_000L -> {
        val v = amount / 1_000_000_000.0
        if (v % 1.0 == 0.0) "${v.toLong()}B" else String.format(Locale.US, "%.2fB", v).trimEnd('0').trimEnd('.')
      }
      amount >= 1_000_000L -> {
        val v = amount / 1_000_000.0
        if (v % 1.0 == 0.0) "${v.toLong()}M" else String.format(Locale.US, "%.2fM", v).trimEnd('0').trimEnd('.')
      }
      amount >= 10_000L -> {
        val v = amount / 1_000.0
        if (v % 1.0 == 0.0) "${v.toLong()}K" else String.format(Locale.US, "%.1fK", v).trimEnd('0').trimEnd('.')
      }
      else -> formatFull(amount)
    }
  }
}
