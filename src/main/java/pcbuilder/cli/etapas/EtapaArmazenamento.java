package pcbuilder.cli.etapas;

import java.util.Objects;

import pcbuilder.analise.filtro.FiltroEtapa;
import pcbuilder.analise.limitacao.AvaliadorLimitacoes;
import pcbuilder.cli.Terminal;
import pcbuilder.enums.CategoriaComponente;
import pcbuilder.servico.MontagemGuiada;
import pcbuilder.servico.resumos.ResumoArmazenamento;

public final class EtapaArmazenamento {

    public static final String RODAPE = SelecaoFiltrada.RODAPE_VOLTAR;

    private static final CategoriaComponente CATEGORIA = CategoriaComponente.ARMAZENAMENTO;

    private final MontagemGuiada fluxo;
    private final SelecaoFiltrada selecao;

    public EtapaArmazenamento(Terminal terminal, MontagemGuiada fluxo, FiltroEtapa filtro) {
        this(terminal, fluxo, filtro, new AvaliadorLimitacoes());
    }

    public EtapaArmazenamento(Terminal terminal, MontagemGuiada fluxo, FiltroEtapa filtro,
            AvaliadorLimitacoes avaliador) {
        this.fluxo = Objects.requireNonNull(fluxo, "fluxo");
        this.selecao = new SelecaoFiltrada(terminal, filtro, avaliador);
    }

    public ResultadoEtapa executar() {
        return selecao.executar(fluxo, CATEGORIA, ResumoArmazenamento::linhaDeApoio,
                componente -> "Armazenamento selecionado: "
                        + SelecaoFiltrada.descricao(componente));
    }
}
