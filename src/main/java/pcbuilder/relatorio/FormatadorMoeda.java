package pcbuilder.relatorio;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

public final class FormatadorMoeda {

    public static final String SEM_PRECO = "R$ --";

    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

    private FormatadorMoeda() {
    }

    public static String numero(BigDecimal valor) {
        if (valor == null) {
            return SEM_PRECO;
        }
        return formatar(valor);
    }

    public static String reais(BigDecimal valor) {
        if (valor == null) {
            return SEM_PRECO;
        }
        return "R$ " + formatar(valor);
    }

    private static String formatar(BigDecimal valor) {
        NumberFormat formato = NumberFormat.getNumberInstance(PT_BR);
        formato.setGroupingUsed(true);
        formato.setMinimumFractionDigits(2);
        formato.setMaximumFractionDigits(2);
        return formato.format(valor);
    }
}
