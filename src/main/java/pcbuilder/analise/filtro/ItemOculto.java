package pcbuilder.analise.filtro;

import java.util.Objects;

import pcbuilder.modelo.Componente;

public final class ItemOculto {

    private final Componente componente;
    private final String motivo;

    public ItemOculto(Componente componente, String motivo) {
        this.componente = Objects.requireNonNull(componente, "componente");
        this.motivo = Objects.requireNonNull(motivo, "motivo");
    }

    public Componente getComponente() {
        return componente;
    }

    public String getMotivo() {
        return motivo;
    }

    @Override
    public String toString() {
        return componente + " - incompativel: " + motivo;
    }
}
