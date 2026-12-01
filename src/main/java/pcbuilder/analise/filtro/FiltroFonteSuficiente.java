package pcbuilder.analise.filtro;

import java.util.Optional;

import pcbuilder.analise.RequisitosFonte;
import pcbuilder.config.ParametrosCalculo;
import pcbuilder.enums.CategoriaComponente;
import pcbuilder.modelo.Componente;
import pcbuilder.modelo.Fonte;
import pcbuilder.modelo.Montagem;

public final class FiltroFonteSuficiente implements RegraFiltro {

    @Override
    public CategoriaComponente categoriaAfetada() {
        return CategoriaComponente.FONTE;
    }

    @Override
    public Optional<String> motivoIncompatibilidade(Montagem atual, Componente candidato) {
        if (!(candidato instanceof Fonte fonte)) {
            return Optional.empty();
        }
        int necessario = RequisitosFonte.potenciaNecessariaWatts(atual);
        if (necessario <= fonte.getPotenciaTotalWatts()) {
            return Optional.empty();
        }
        return Optional.of("fonte de " + fonte.getPotenciaTotalWatts()
                + " W x configuracao que pede " + necessario + " W (com margem de "
                + ParametrosCalculo.margemSegurancaPercentual() + "%)");
    }
}
