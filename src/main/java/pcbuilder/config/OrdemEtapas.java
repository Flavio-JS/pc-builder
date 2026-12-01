package pcbuilder.config;

import java.util.List;

import pcbuilder.enums.CategoriaComponente;
import pcbuilder.modelo.Montagem;
import pcbuilder.modelo.Processador;

public final class OrdemEtapas {

    public static final int TOTAL_ETAPAS = 6;

    private static final int ETAPA_PLACA_VIDEO = 4;

    private static final List<CategoriaComponente> CATEGORIAS = List.of(
            CategoriaComponente.CPU,
            CategoriaComponente.PLACA_MAE,
            CategoriaComponente.MEMORIA,
            CategoriaComponente.PLACA_VIDEO,
            CategoriaComponente.ARMAZENAMENTO,
            CategoriaComponente.FONTE);

    private static final List<String> ROTULOS_CURTOS = List.of(
            "Processador", "Placa-mae", "Memoria", "Video", "Armazenamento", "Fonte");

    private OrdemEtapas() {
    }

    public static List<CategoriaComponente> categorias() {
        return CATEGORIAS;
    }

    public static CategoriaComponente categoria(int etapa) {
        exigirEtapaValida(etapa);
        return CATEGORIAS.get(etapa - 1);
    }

    public static int numeroDe(CategoriaComponente categoria) {
        int indice = CATEGORIAS.indexOf(categoria);
        if (indice < 0) {
            throw new IllegalArgumentException("Categoria fora do fluxo guiado: " + categoria);
        }
        return indice + 1;
    }

    public static String rotuloCurto(int etapa) {
        exigirEtapaValida(etapa);
        return ROTULOS_CURTOS.get(etapa - 1);
    }

    public static boolean obrigatoria(int etapa) {
        exigirEtapaValida(etapa);
        return true;
    }

    public static boolean obrigatoria(int etapa, Montagem montagem) {
        exigirEtapaValida(etapa);
        if (etapa != ETAPA_PLACA_VIDEO) {
            return true;
        }
        return !cpuComVideoIntegrado(montagem);
    }

    public static boolean exigePlacaVideo(Montagem montagem) {
        if (montagem == null) {
            return false;
        }
        return montagem.obter(CategoriaComponente.CPU)
                .filter(Processador.class::isInstance)
                .map(Processador.class::cast)
                .map(cpu -> !cpu.isPossuiVideoIntegrado())
                .orElse(false);
    }

    private static boolean cpuComVideoIntegrado(Montagem montagem) {
        if (montagem == null) {
            return false;
        }
        return montagem.obter(CategoriaComponente.CPU)
                .filter(Processador.class::isInstance)
                .map(Processador.class::cast)
                .map(Processador::isPossuiVideoIntegrado)
                .orElse(false);
    }

    private static void exigirEtapaValida(int etapa) {
        if (etapa < 1 || etapa > TOTAL_ETAPAS) {
            throw new IllegalArgumentException("Etapa fora do fluxo guiado: " + etapa);
        }
    }
}
