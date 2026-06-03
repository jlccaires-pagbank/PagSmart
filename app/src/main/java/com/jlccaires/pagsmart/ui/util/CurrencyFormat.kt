package com.jlccaires.pagsmart.ui.util

import java.text.NumberFormat
import java.util.Locale

private val brCurrencyFormat = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))

/**
 * Formata valor monetário seguindo o locale brasileiro.
 * Ex: 24.90 → "R$ 24,90"
 */
fun Double.toBrazilianCurrency(): String = brCurrencyFormat.format(this)
