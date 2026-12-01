package pcbuilder.servico;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import pcbuilder.config.OrdemEtapas;
import pcbuilder.enums.CategoriaComponente;
import pcbuilder.modelo.Montagem;

public final class ValidadorMontagem {

    private ValidadorMontagem() {
    }

    public static List<CategoriaComponente> pendencias(Montagem montagem) {
        Objects.requireNonNull(montagem, "montagem");
        List<CategoriaComponente> pendencias = new ArrayList<>();
        for (int etapa = 1; etapa <= OrdemEtapas.TOTAL_ETAPAS; etapa++) {
            CategoriaComponente categoria = OrdemEtapas.categoria(etapa);
            if (OrdemEtapas.obrigatoria(etapa, montagem)
                    && montagem.obter(categoria).isEmpty()) {
                pendencias.add(categoria);
            }
        }
        return List.copyOf(pendencias);
    }

    public static boolean completa(Montagem montagem) {
        return pendencias(montagem).isEmpty();
    }

    public static String descricaoPendencias(Montagem montagem) {
        List<String> rotulos = new ArrayList<>();
        for (CategoriaComponente categoria : pendencias(montagem)) {
            rotulos.add(categoria.getRotulo());
        }
        return String.join(", ", rotulos);
    }
}
