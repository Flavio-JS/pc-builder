package pcbuilder.servico.resumos;

import pcbuilder.modelo.Componente;
import pcbuilder.modelo.PlacaMae;

public final class ResumoPlacaMae {

    private ResumoPlacaMae() {
    }

    public static String linhaDeApoio(Componente componente) {
        if (!(componente instanceof PlacaMae placaMae)) {
            return "";
        }
        return "chipset " + texto(placaMae.getChipset())
                + " | " + texto(placaMae.getFormato())
                + " | " + placaMae.getQuantidadeSlotsMemoria() + " slots "
                + texto(placaMae.getTipoMemoria())
                + " (max " + placaMae.getFrequenciaMemoriaMaximaMTs() + " MT/s)"
                + " | VRM " + placaMae.getVrmFasesCPU() + "x"
                + placaMae.getVrmCorrentePorFaseA() + "A";
    }

    private static String texto(Enum<?> valor) {
        return valor == null ? "--" : valor.name();
    }
}
