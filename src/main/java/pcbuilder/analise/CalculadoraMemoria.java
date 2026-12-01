package pcbuilder.analise;

import java.util.Objects;
import java.util.Optional;

import pcbuilder.modelo.Componente;
import pcbuilder.modelo.Memoria;
import pcbuilder.modelo.Montagem;
import pcbuilder.modelo.PlacaMae;
import pcbuilder.modelo.Processador;

public final class CalculadoraMemoria {

    private CalculadoraMemoria() {
    }

    public static int capacidadeTotalGB(Memoria memoria) {
        return memoria.getCapacidadePorPenteGB() * memoria.getQuantidadePentes();
    }

    public static boolean memoriaEmDualChannel(Memoria memoria, int canaisSuportados) {
        return canaisSuportados <= 0 || memoria.getQuantidadePentes() >= canaisSuportados;
    }

    public static int frequenciaEfetivaMTs(int frequenciaRAM, int frequenciaMaximaPlaca,
            Integer frequenciaMaximaCPU) {
        int efetiva = frequenciaRAM;
        if (frequenciaMaximaPlaca > 0 && frequenciaMaximaPlaca < efetiva) {
            efetiva = frequenciaMaximaPlaca;
        }
        if (frequenciaMaximaCPU != null && frequenciaMaximaCPU > 0
                && frequenciaMaximaCPU < efetiva) {
            efetiva = frequenciaMaximaCPU;
        }
        return efetiva;
    }

    public static double latenciaEfetivaNs(int latenciaCAS, int frequenciaEfetivaMTs) {
        if (frequenciaEfetivaMTs <= 0) {
            return 0;
        }
        return latenciaCAS / (double) frequenciaEfetivaMTs * 2000;
    }

    public static double perdaFrequenciaPercentual(int frequenciaAnunciada, int frequenciaEfetiva) {
        if (frequenciaAnunciada <= 0) {
            return 0;
        }
        return (frequenciaAnunciada - frequenciaEfetiva) * 100.0 / frequenciaAnunciada;
    }

    public static int canaisSuportados(Montagem montagem) {
        Objects.requireNonNull(montagem, "montagem");
        Optional<PlacaMae> placaMae = ComponentesDaMontagem.placaMae(montagem);
        if (placaMae.isPresent() && placaMae.get().getCanaisMemoria() > 0) {
            return placaMae.get().getCanaisMemoria();
        }
        return ComponentesDaMontagem.cpu(montagem)
                .map(Processador::getCanaisMemoria)
                .orElse(0);
    }

    public static Optional<Componente> componenteQueLimitaFrequencia(Memoria memoria,
            PlacaMae placaMae, Processador cpu) {
        int teto = memoria.getFrequenciaMTs();
        Componente limitante = null;
        if (placaMae != null && placaMae.getFrequenciaMemoriaMaximaMTs() > 0
                && placaMae.getFrequenciaMemoriaMaximaMTs() < teto) {
            teto = placaMae.getFrequenciaMemoriaMaximaMTs();
            limitante = placaMae;
        }
        if (cpu != null && cpu.getFrequenciaMaximaSincronaMTs() != null
                && cpu.getFrequenciaMaximaSincronaMTs() > 0
                && cpu.getFrequenciaMaximaSincronaMTs() < teto) {
            limitante = cpu;
        }
        return Optional.ofNullable(limitante);
    }
}
