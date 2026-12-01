package pcbuilder.analise.limitacao;

import java.util.List;

import pcbuilder.modelo.Componente;
import pcbuilder.modelo.Limitacao;
import pcbuilder.modelo.Montagem;

public interface RegraLimitacao {

    String id();

    List<Limitacao> avaliar(Montagem montagem, Componente candidato);

    default List<String> dadosAusentes(Montagem montagem, Componente candidato) {
        return List.of();
    }
}
