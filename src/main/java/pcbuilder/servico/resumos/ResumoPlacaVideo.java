package pcbuilder.servico.resumos;

import java.util.ArrayList;
import java.util.List;

import pcbuilder.analise.CalculadoraPcie;
import pcbuilder.modelo.Componente;
import pcbuilder.modelo.PlacaVideo;

public final class ResumoPlacaVideo {

    private ResumoPlacaVideo() {
    }

    public static String linhaDeApoio(Componente componente) {
        if (!(componente instanceof PlacaVideo gpu)) {
            return "";
        }
        return memoria(gpu) + " | "
                + CalculadoraPcie.descricao(gpu.getVersaoPCIe(), gpu.getPistasPCIe())
                + " | " + gpu.getTdpWatts() + " W"
                + " | " + conectores(gpu);
    }

    private static String memoria(PlacaVideo gpu) {
        String tipo = gpu.getTipoMemoriaVRAM() == null
                ? ""
                : " " + gpu.getTipoMemoriaVRAM().name();
        return gpu.getMemoriaVRAMGB() + " GB" + tipo;
    }

    private static String conectores(PlacaVideo gpu) {
        List<String> partes = new ArrayList<>();
        if (gpu.getQuantidadeConectores16pin() > 0) {
            partes.add(gpu.getQuantidadeConectores16pin() + "x 16-pinos");
        }
        if (gpu.getQuantidadeConectores8pin() > 0) {
            partes.add(gpu.getQuantidadeConectores8pin() + "x 8-pinos");
        }
        if (gpu.getQuantidadeConectores6pin() > 0) {
            partes.add(gpu.getQuantidadeConectores6pin() + "x 6-pinos");
        }
        return partes.isEmpty() ? "sem conector extra" : String.join(" + ", partes);
    }
}
