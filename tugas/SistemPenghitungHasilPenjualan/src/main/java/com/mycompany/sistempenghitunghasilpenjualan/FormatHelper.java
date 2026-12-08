package com.mycompany.sistempenghitunghasilpenjualan;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class FormatHelper {
    private static final Locale LOCALE_ID = new Locale("id", "ID");
    private static final DateTimeFormatter FORMAT_TANGGAL = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    public static String rupiah(double nominal) {
        NumberFormat nf = NumberFormat.getCurrencyInstance(LOCALE_ID);
        nf.setMaximumFractionDigits(0);
        return nf.format(nominal);
    }

    public static String tanggal(LocalDate date) {
        return date == null ? "-" : date.format(FORMAT_TANGGAL);
    }
}