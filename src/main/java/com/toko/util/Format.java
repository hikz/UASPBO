package com.toko.util;

import java.text.NumberFormat;
import java.util.Locale;

/** Format angka untuk tampilan toko. */
public final class Format {
    private Format() {
    }

    public static String rupiah(long nilai) {
        return "Rp " + NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID")).format(nilai);
    }
}
