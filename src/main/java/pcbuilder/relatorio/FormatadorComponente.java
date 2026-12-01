package pcbuilder.relatorio;

import pcbuilder.modelo.Componente;

public final class FormatadorComponente {

    private FormatadorComponente() {
    }

    public static String nome(Componente componente) {
        if (componente == null) {
            return "";
        }
        String fabricante = componente.getFabricante();
        if (fabricante == null || fabricante.isBlank()) {
            return componente.getModelo();
        }
        return fabricante + " " + componente.getModelo();
    }
}
