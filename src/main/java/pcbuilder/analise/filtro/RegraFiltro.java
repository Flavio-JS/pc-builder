package pcbuilder.analise.filtro;

import java.util.Optional;

import pcbuilder.enums.CategoriaComponente;
import pcbuilder.modelo.Componente;
import pcbuilder.modelo.Montagem;

public interface RegraFiltro {

    CategoriaComponente categoriaAfetada();

    Optional<String> motivoIncompatibilidade(Montagem atual, Componente candidato);
}
