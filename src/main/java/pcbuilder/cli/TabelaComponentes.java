package pcbuilder.cli;

import java.util.ArrayList;
import java.util.List;

import pcbuilder.modelo.Componente;
import pcbuilder.relatorio.FormatadorComponente;

public final class TabelaComponentes {

    public static final int LARGURA = 100;

    public static final String MARCADOR_LIMITACAO = "[!]";

    private static final int LARGURA_MODELO = 33;
    private static final int LARGURA_PRECO = 12;
    private static final String RODAPE_TRUNCADO = "...";
    private static final String PREFIXO_MARCADOR = "   ";
    private static final String SEPARADOR_APOIO = " | ";

    private TabelaComponentes() {
    }

    public static String nomeExibicao(Componente componente) {
        return FormatadorComponente.nome(componente);
    }

    public static String cabecalho() {
        return PREFIXO_MARCADOR + String.format(
                " %3s  %-" + LARGURA_MODELO + "s  %" + LARGURA_PRECO + "s  %s",
                "#", "Modelo", "Preco (R$)", "Apoio");
    }

    public static String linha(int numero, String modelo, String preco, String apoio) {
        return linha(false, numero, modelo, preco, apoio);
    }

    public static String linha(boolean possuiLimitacao, int numero, String modelo, String preco,
            String apoio) {
        String formato = (possuiLimitacao ? MARCADOR_LIMITACAO : PREFIXO_MARCADOR)
                + " %3d) %-" + LARGURA_MODELO + "s  %" + LARGURA_PRECO + "s  %s";
        return String.format(formato,
                numero,
                truncar(modelo, LARGURA_MODELO),
                preco == null ? "" : preco,
                apoio == null ? "" : apoio);
    }

    public static List<String> alinharApoios(List<String> apoios) {
        if (apoios == null || apoios.isEmpty()) {
            return List.of();
        }
        List<String[]> campos = new ArrayList<>();
        int maiorQuantidade = 0;
        for (String apoio : apoios) {
            String[] partes = apoio == null || apoio.isBlank()
                    ? new String[0]
                    : apoio.split("\\s*\\|\\s*", -1);
            campos.add(partes);
            maiorQuantidade = Math.max(maiorQuantidade, partes.length);
        }
        int[] larguras = new int[maiorQuantidade];
        for (String[] partes : campos) {
            for (int indice = 0; indice < partes.length; indice++) {
                larguras[indice] = Math.max(larguras[indice], partes[indice].length());
            }
        }
        List<String> alinhados = new ArrayList<>();
        for (String[] partes : campos) {
            StringBuilder linha = new StringBuilder();
            for (int indice = 0; indice < partes.length; indice++) {
                if (indice > 0) {
                    linha.append(SEPARADOR_APOIO);
                }
                linha.append(partes[indice]);
                if (indice < partes.length - 1) {
                    for (int coluna = partes[indice].length(); coluna < larguras[indice];
                            coluna++) {
                        linha.append(' ');
                    }
                }
            }
            alinhados.add(linha.toString());
        }
        return alinhados;
    }

    public static String moldura() {
        return "=".repeat(LARGURA);
    }

    public static String separador() {
        return "-".repeat(LARGURA);
    }

    public static String truncar(String texto, int largura) {
        if (texto == null) {
            return "";
        }
        if (largura <= 0 || texto.length() <= largura) {
            return texto;
        }
        int corte = Math.max(0, largura - RODAPE_TRUNCADO.length());
        return texto.substring(0, corte) + RODAPE_TRUNCADO;
    }
}
