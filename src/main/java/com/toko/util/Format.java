package com.toko.util;

import java.math.BigInteger;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javafx.util.StringConverter;
import javafx.util.converter.LocalDateStringConverter;

/** Format Rupiah, angka, dan tanggal untuk tampilan toko. */
public final class Format {
    private static final Locale INDONESIA = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter WAKTU = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private static final DateTimeFormatter TANGGAL = DateTimeFormatter.ofPattern("d MMM yyyy", INDONESIA);
    private static final DateTimeFormatter TANGGAL_SINGKAT = DateTimeFormatter.ofPattern("dd/MM/uuuu", INDONESIA);

    private Format() {
    }

    public static String rupiah(long nilai) {
        return rupiah(BigInteger.valueOf(nilai));
    }

    public static String rupiah(BigInteger nilai) {
        return "Rp " + NumberFormat.getIntegerInstance(INDONESIA).format(nilai);
    }

    public static String bilangan(long nilai) {
        return NumberFormat.getIntegerInstance(INDONESIA).format(nilai);
    }

    public static String waktu(LocalDateTime waktu) {
        return WAKTU.format(waktu);
    }

    public static String tanggal(LocalDate tanggal) {
        return TANGGAL.format(tanggal);
    }

    public static StringConverter<LocalDate> pilihanTanggal() {
        return new LocalDateStringConverter(TANGGAL_SINGKAT, TANGGAL_SINGKAT);
    }
}
