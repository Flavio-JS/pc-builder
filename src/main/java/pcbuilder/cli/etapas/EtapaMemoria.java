package pcbuilder.cli.etapas;

import java.util.Objects;

import pcbuilder.analise.CalculadoraMemoria;
import pcbuilder.analise.filtro.FiltroEtapa;
import pcbuilder.analise.limitacao.AvaliadorLimitacoes;
import pcbuilder.cli.Terminal;
import pcbuilder.enums.CategoriaComponente;
import pcbuilder.modelo.Memoria;
import pcbuilder.servico.MontagemGuiada;
import pcbuilder.servico.resumos.ResumoMemoria;

public final class EtapaMemoria {

    public static final String COMANDO_VOLTAR = SelecaoFiltrada.COMANDO_VOLTAR;
    public static final String RODAPE = SelecaoFiltrada.RODAPE_VOLTAR;

    private static final CategoriaComponente CATEGORIA = CategoriaComponente.MEMORIA;

    private final MontagemGuiada fluxo;
    private final SelecaoFiltrada selecao;

    public EtapaMemoria(Terminal terminal, MontagemGuiada fluxo, FiltroEtapa filtro) {
        this(terminal, fluxo, filtro, new AvaliadorLimitacoes());
    }

    public EtapaMemoria(Terminal terminal, MontagemGuiada fluxo, FiltroEtapa filtro,
            AvaliadorLimitacoes avaliador) {
        this.fluxo = Objects.requireNonNull(fluxo, "fluxo");
        this.selecao = new SelecaoFiltrada(terminal, filtro, avaliador);
    }

    public ResultadoEtapa executar() {
        return selecao.executar(fluxo, CATEGORIA, ResumoMemoria::linhaDeApoio,
                componente -> mensagemSelecionada((Memoria) componente));
    }

    private String mensagemSelecionada(Memoria memoria) {
        int canais = CalculadoraMemoria.canaisSuportados(fluxo.getMontagem());
        return "Memoria selecionada: " + SelecaoFiltrada.descricao(memoria)
                + " (" + ResumoMemoria.descricaoKit(memoria) + ", "
                + ResumoMemoria.canal(memoria, canais) + ")";
    }
}
