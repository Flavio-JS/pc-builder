package pcbuilder.analise.filtro;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;

import pcbuilder.enums.CategoriaComponente;
import pcbuilder.mock.CatalogoMock;
import pcbuilder.modelo.Componente;
import pcbuilder.modelo.Memoria;
import pcbuilder.modelo.Montagem;

public final class FiltroEtapa {

    private static final List<RegraFiltro> REGRAS_PADRAO = List.of(
            new FiltroSoquete(),
            new FiltroTipoMemoria(),
            new FiltroSlotsMemoria(),
            new FiltroMemoriaECC(),
            new FiltroSlotArmazenamento(),
            new FiltroSlotPcie(),
            new FiltroVideoIntegrado(),
            new FiltroConectoresFonte(),
            new FiltroFonteSuficiente());

    private final CatalogoMock catalogo;
    private final List<RegraFiltro> regras;
    private final Consumer<String> registro;

    public FiltroEtapa(CatalogoMock catalogo) {
        this(catalogo, REGRAS_PADRAO, linha -> { });
    }

    public FiltroEtapa(CatalogoMock catalogo, List<RegraFiltro> regras,
            Consumer<String> registro) {
        this.catalogo = Objects.requireNonNull(catalogo, "catalogo");
        this.regras = List.copyOf(regras);
        this.registro = Objects.requireNonNull(registro, "registro");
    }

    public static FiltroEtapa explicativo(CatalogoMock catalogo, Consumer<String> destino) {
        return new FiltroEtapa(catalogo, REGRAS_PADRAO,
                Objects.requireNonNull(destino, "destino"));
    }

    public static List<RegraFiltro> regrasPadrao() {
        return REGRAS_PADRAO;
    }

    public ListaFiltrada filtrar(CategoriaComponente categoria, Montagem montagem) {
        Objects.requireNonNull(categoria, "categoria");
        Objects.requireNonNull(montagem, "montagem");

        List<Componente> compativeis = new ArrayList<>();
        List<ItemOculto> ocultos = new ArrayList<>();
        for (Componente candidato : catalogo.porCategoria(categoria)) {
            Optional<String> motivo = motivoParaOcultar(categoria, montagem, candidato);
            if (motivo.isEmpty()) {
                compativeis.add(candidato);
                continue;
            }
            ocultos.add(new ItemOculto(candidato, motivo.get()));
            registro.accept("oculto: " + candidato + " - incompativel: " + motivo.get());
        }
        if (categoria == CategoriaComponente.MEMORIA) {
            compativeis.addAll(variantesComDoisPentes(compativeis, montagem));
        }
        compativeis.sort(Componente.POR_PRECO);
        return new ListaFiltrada(categoria, compativeis, ocultos,
                catalogo.porCategoria(categoria).size());
    }

    private List<Componente> variantesComDoisPentes(List<Componente> compativeis,
            Montagem montagem) {
        List<Componente> variantes = new ArrayList<>();
        for (Componente componente : compativeis) {
            if (componente instanceof Memoria memoria && memoria.getQuantidadePentes() == 1) {
                Memoria variante = memoria.comPenteAdicional();
                if (motivoParaOcultar(CategoriaComponente.MEMORIA, montagem, variante)
                        .isEmpty()) {
                    variantes.add(variante);
                }
            }
        }
        return variantes;
    }

    private Optional<String> motivoParaOcultar(CategoriaComponente categoria, Montagem montagem,
            Componente candidato) {
        for (RegraFiltro regra : regras) {
            if (regra.categoriaAfetada() != categoria) {
                continue;
            }
            Optional<String> motivo = regra.motivoIncompatibilidade(montagem, candidato);
            if (motivo.isPresent()) {
                return motivo;
            }
        }
        return Optional.empty();
    }
}
