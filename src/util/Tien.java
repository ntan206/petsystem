package util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;


public final class Tien {

    private static final DecimalFormat DF;

    static {
        DecimalFormatSymbols s = new DecimalFormatSymbols(Locale.US);
        s.setGroupingSeparator('.');
        DF = new DecimalFormat("#,##0", s);
    }

    private Tien() {
    }

    public static String dinhDang(double v) {
        return DF.format(Math.round(v)) + " ₫";
    }
}
