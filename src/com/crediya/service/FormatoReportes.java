package com.crediya.service;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

final class FormatoReportes {
    private static final NumberFormat MONEDA = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CO"));

    private FormatoReportes() { }

    static String moneda(BigDecimal valor) {
        return MONEDA.format(valor).replace('\u00A0', ' ');
    }
}
