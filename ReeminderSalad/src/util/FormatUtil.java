package util;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class FormatUtil {

    private FormatUtil() {}

    /** Contoh: 56500.00 -> Rp56.500 */
    public static String rupiah(BigDecimal amount) {
        if (amount == null) return "-";
        DecimalFormatSymbols s = new DecimalFormatSymbols(new Locale("id", "ID"));
        s.setGroupingSeparator('.');
        return "Rp" + new DecimalFormat("#,##0", s).format(amount);
    }
}
