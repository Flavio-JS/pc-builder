package pcbuilder.servico.resumos;

import pcbuilder.analise.CalculadoraMemoria;
import pcbuilder.modelo.Componente;
import pcbuilder.modelo.Memoria;

public final class ResumoMemoria {

    private ResumoMemoria() {
    }

    public static String linhaDeApoio(Componente componente) {
        if (!(componente instanceof Memoria memoria)) {
            return "";
        }
        return descricaoKit(memoria) + " | " + memoria.getFrequenciaMTs() + " MT/s"
                + " | CL" + memoria.getLatenciaCAS()
                + " | EXPO: " + (memoria.isPerfilEXPO() ? "sim" : "nao");
    }

    public static String descricaoKit(Memoria memoria) {
        return memoria.getQuantidadePentes() + "x" + memoria.getCapacidadePorPenteGB()
                + " GB = " + CalculadoraMemoria.capacidadeTotalGB(memoria) + " GB";
    }

    public static String canal(Memoria memoria, int canais) {
        return CalculadoraMemoria.memoriaEmDualChannel(memoria, canais)
                ? "Dual Channel"
                : "Single Channel";
    }
}
