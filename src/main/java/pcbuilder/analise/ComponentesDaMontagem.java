package pcbuilder.analise;

import java.util.Objects;
import java.util.Optional;

import pcbuilder.enums.CategoriaComponente;
import pcbuilder.modelo.Armazenamento;
import pcbuilder.modelo.Componente;
import pcbuilder.modelo.Fonte;
import pcbuilder.modelo.Memoria;
import pcbuilder.modelo.Montagem;
import pcbuilder.modelo.PlacaMae;
import pcbuilder.modelo.PlacaVideo;
import pcbuilder.modelo.Processador;

public final class ComponentesDaMontagem {

    private ComponentesDaMontagem() {
    }

    public static Optional<Processador> cpu(Montagem montagem) {
        return peca(montagem, CategoriaComponente.CPU, Processador.class);
    }

    public static Optional<PlacaMae> placaMae(Montagem montagem) {
        return peca(montagem, CategoriaComponente.PLACA_MAE, PlacaMae.class);
    }

    public static Optional<Memoria> memoria(Montagem montagem) {
        return peca(montagem, CategoriaComponente.MEMORIA, Memoria.class);
    }

    public static Optional<PlacaVideo> placaVideo(Montagem montagem) {
        return peca(montagem, CategoriaComponente.PLACA_VIDEO, PlacaVideo.class);
    }

    public static Optional<Armazenamento> armazenamento(Montagem montagem) {
        return peca(montagem, CategoriaComponente.ARMAZENAMENTO, Armazenamento.class);
    }

    public static Optional<Fonte> fonte(Montagem montagem) {
        return peca(montagem, CategoriaComponente.FONTE, Fonte.class);
    }

    private static <T extends Componente> Optional<T> peca(Montagem montagem,
            CategoriaComponente categoria, Class<T> tipo) {
        Objects.requireNonNull(montagem, "montagem");
        return montagem.obter(categoria).filter(tipo::isInstance).map(tipo::cast);
    }
}
