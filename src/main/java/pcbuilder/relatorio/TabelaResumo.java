package pcbuilder.relatorio;

public final class TabelaResumo {

    public static final int LARGURA = 100;

    private static final int LARGURA_ETAPA = 5;
    private static final int LARGURA_CATEGORIA = 16;
    private static final int LARGURA_PECA = 46;
    private static final int LARGURA_PRECO = 14;
    private static final String RODAPE_TRUNCADO = "...";

    private TabelaResumo() {
    }

    public static String cabecalho() {
        return linha("Etapa", "Categoria", "Peca escolhida", "Preco (R$)");
    }

    public static String linha(int etapa, String categoria, String peca, String preco) {
        return linha(String.valueOf(etapa), categoria, peca, preco);
    }

    private static String linha(String etapa, String categoria, String peca, String preco) {
        String texto = String.format(" %-" + LARGURA_ETAPA + "s | %-" + LARGURA_CATEGORIA
                        + "s | %-" + LARGURA_PECA + "s | %" + LARGURA_PRECO + "s",
                etapa,
                truncar(categoria, LARGURA_CATEGORIA),
                truncar(peca, LARGURA_PECA),
                preco == null ? "" : preco);
        return String.format("%-" + LARGURA + "s", texto);
    }

    public static String separador() {
        return "-".repeat(LARGURA);
    }

    public static String total(String valor) {
        return "TOTAL: " + valor;
    }

    private static String truncar(String texto, int largura) {
        if (texto == null) {
            return "";
        }
        if (texto.length() <= largura) {
            return texto;
        }
        int corte = Math.max(0, largura - RODAPE_TRUNCADO.length());
        return texto.substring(0, corte) + RODAPE_TRUNCADO;
    }
}
