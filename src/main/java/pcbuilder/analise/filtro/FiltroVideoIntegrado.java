package pcbuilder.analise.filtro;

import java.util.Optional;

import pcbuilder.config.OrdemEtapas;
import pcbuilder.enums.CategoriaComponente;
import pcbuilder.modelo.Componente;
import pcbuilder.modelo.Montagem;

public final class FiltroVideoIntegrado implements RegraFiltro {

    @Override
    public CategoriaComponente categoriaAfetada() {
        return CategoriaComponente.PLACA_VIDEO;
    }

    @Override
    public Optional<String> motivoIncompatibilidade(Montagem atual, Componente candidato) {
        return Optional.empty();
    }

    public static boolean exigePlacaVideo(Montagem atual) {
        return OrdemEtapas.exigePlacaVideo(atual);
    }
}
