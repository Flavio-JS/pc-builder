package pcbuilder.analise.filtro;

import java.util.Optional;

import pcbuilder.analise.RequisitosFonte;
import pcbuilder.enums.CategoriaComponente;
import pcbuilder.modelo.Componente;
import pcbuilder.modelo.Fonte;
import pcbuilder.modelo.Montagem;

public final class FiltroConectoresFonte implements RegraFiltro {

    @Override
    public CategoriaComponente categoriaAfetada() {
        return CategoriaComponente.FONTE;
    }

    @Override
    public Optional<String> motivoIncompatibilidade(Montagem atual, Componente candidato) {
        if (!(candidato instanceof Fonte fonte)) {
            return Optional.empty();
        }
        for (RequisitosFonte.Requisito requisito : RequisitosFonte.conectores(atual)) {
            if (requisito.getQuantidade()
                    > RequisitosFonte.disponivel(fonte, requisito.getTipo())) {
                return Optional.of("sem conector de "
                        + requisito.getTipo().getRotuloFiltro() + " (a "
                        + requisito.getTipo().getOrigem() + " exige "
                        + requisito.getQuantidade() + ")");
            }
        }
        return Optional.empty();
    }
}
