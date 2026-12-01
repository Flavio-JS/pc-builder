package pcbuilder.cli.etapas;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import pcbuilder.analise.filtro.FiltroEtapa;
import pcbuilder.analise.limitacao.AvaliadorLimitacoes;
import pcbuilder.cli.TabelaComponentes;
import pcbuilder.cli.Terminal;
import pcbuilder.config.OrdemEtapas;
import pcbuilder.enums.CategoriaComponente;
import pcbuilder.modelo.Componente;
import pcbuilder.modelo.Montagem;
import pcbuilder.servico.MontagemGuiada;
import pcbuilder.servico.resumos.ResumoPlacaVideo;

public final class EtapaPlacaVideo {

    public static final String MENSAGEM_OBRIGATORIA =
            "Seu processador nao tem video integrado, por isso a placa de video e obrigatoria.";
    public static final String MENSAGEM_PULADA =
            "Placa de video pulada: o seu processador ja tem video integrado.";
    public static final String MENSAGEM_REMOVIDA = "Placa de video removida: ";
    public static final String MENSAGEM_SEM_COMPATIVEIS =
            "Nenhuma placa de video compativel com a sua placa-mae.";
    public static final String RODAPE_PULAR = "[0] Pular";
    public static final String RODAPE_VOLTAR = SelecaoFiltrada.RODAPE_VOLTAR;
    public static final String COMANDO_REMOVER = "R";
    public static final String RODAPE_REMOVER = "[R] Remover peca";

    private static final CategoriaComponente CATEGORIA = CategoriaComponente.PLACA_VIDEO;

    private final Terminal terminal;
    private final MontagemGuiada fluxo;
    private final FiltroEtapa filtro;
    private final AvaliadorLimitacoes avaliador;
    private final boolean aPartirDoResumo;

    public EtapaPlacaVideo(Terminal terminal, MontagemGuiada fluxo, FiltroEtapa filtro) {
        this(terminal, fluxo, filtro, new AvaliadorLimitacoes());
    }

    public EtapaPlacaVideo(Terminal terminal, MontagemGuiada fluxo, FiltroEtapa filtro,
            AvaliadorLimitacoes avaliador) {
        this(terminal, fluxo, filtro, avaliador, false);
    }

    public EtapaPlacaVideo(Terminal terminal, MontagemGuiada fluxo, FiltroEtapa filtro,
            AvaliadorLimitacoes avaliador, boolean aPartirDoResumo) {
        this.terminal = Objects.requireNonNull(terminal, "terminal");
        this.fluxo = Objects.requireNonNull(fluxo, "fluxo");
        this.filtro = Objects.requireNonNull(filtro, "filtro");
        this.avaliador = Objects.requireNonNull(avaliador, "avaliador");
        this.aPartirDoResumo = aPartirDoResumo;
    }

    public ResultadoEtapa executar() {
        Montagem montagem = fluxo.getMontagem();
        boolean obrigatoria = OrdemEtapas.obrigatoria(OrdemEtapas.numeroDe(CATEGORIA),
                montagem);
        boolean temGpu = montagem.obter(CATEGORIA).isPresent();
        boolean podeRemover = aPartirDoResumo && !obrigatoria && temGpu;

        String rodape = (obrigatoria || aPartirDoResumo) ? RODAPE_VOLTAR : RODAPE_PULAR;
        if (podeRemover) {
            rodape = RODAPE_REMOVER + "   " + rodape;
        }
        Map<String, SelecaoFiltrada.ComandoExtra> extras = new LinkedHashMap<>();
        if (podeRemover) {
            extras.put(COMANDO_REMOVER, this::remover);
        }

        SelecaoFiltrada.Opcoes opcoes = new SelecaoFiltrada.Opcoes(rodape,
                MENSAGEM_SEM_COMPATIVEIS, rodape,
                obrigatoria ? MENSAGEM_OBRIGATORIA : null, extras);

        ResultadoEtapa resultado = new SelecaoFiltrada(terminal, filtro, avaliador, opcoes)
                .executar(fluxo, CATEGORIA, ResumoPlacaVideo::linhaDeApoio,
                        componente -> "Placa de video selecionada: "
                                + SelecaoFiltrada.descricao(componente));

        if (!aPartirDoResumo && !obrigatoria && resultado == ResultadoEtapa.VOLTAR) {
            terminal.linha(MENSAGEM_PULADA);
            return ResultadoEtapa.CONCLUIDA;
        }
        return resultado;
    }

    private Optional<ResultadoEtapa> remover() {
        Optional<Componente> removida = fluxo.getMontagem().remover(CATEGORIA);
        removida.ifPresent(componente -> terminal.linha(MENSAGEM_REMOVIDA
                + TabelaComponentes.nomeExibicao(componente) + "."));
        return Optional.of(ResultadoEtapa.CONCLUIDA);
    }
}
