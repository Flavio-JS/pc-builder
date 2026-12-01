package pcbuilder.cli;

import java.util.Optional;

import pcbuilder.analise.filtro.FiltroEtapa;
import pcbuilder.analise.filtro.RevalidadorMontagem;
import pcbuilder.analise.limitacao.AvaliadorLimitacoes;
import pcbuilder.cli.etapas.EtapaArmazenamento;
import pcbuilder.cli.etapas.EtapaFonte;
import pcbuilder.cli.etapas.EtapaMemoria;
import pcbuilder.cli.etapas.EtapaPlacaMae;
import pcbuilder.cli.etapas.EtapaPlacaVideo;
import pcbuilder.cli.etapas.EtapaProcessador;
import pcbuilder.cli.etapas.ResultadoEtapa;
import pcbuilder.enums.CategoriaComponente;
import pcbuilder.mock.CatalogoMock;
import pcbuilder.modelo.Montagem;
import pcbuilder.relatorio.ResumoMontagem;
import pcbuilder.servico.MontagemGuiada;

public final class MenuPrincipal {

    public static final int SAIDA_SUCESSO = 0;

    public static final String OPCAO_MONTAR = "1";
    public static final String OPCAO_SAIR = "0";
    public static final String MENU = "[1] Montar PC (guiado)   [0] Sair";
    public static final String MENSAGEM_OPCAO_INVALIDA = "Digite o numero de uma das opcoes.";

    private final CatalogoMock catalogo;
    private final Terminal terminal;
    private final FiltroEtapa filtro;
    private final AvaliadorLimitacoes avaliador = new AvaliadorLimitacoes();

    public MenuPrincipal(CatalogoMock catalogo, Terminal terminal) {
        this(catalogo, terminal, false);
    }

    public MenuPrincipal(CatalogoMock catalogo, Terminal terminal, boolean explicarFiltro) {
        this.catalogo = catalogo;
        this.terminal = terminal;
        this.filtro = explicarFiltro
                ? FiltroEtapa.explicativo(catalogo, System.err::println)
                : new FiltroEtapa(catalogo);
    }

    public int executar() {
        while (true) {
            imprimirMenu();
            Optional<String> entrada = terminal.perguntar(">");
            if (entrada.isEmpty()) {
                return SAIDA_SUCESSO;
            }

            String opcao = entrada.get();
            if (OPCAO_SAIR.equals(opcao)) {
                return SAIDA_SUCESSO;
            }
            if (OPCAO_MONTAR.equals(opcao)) {
                if (montarPc()) {
                    return SAIDA_SUCESSO;
                }
                continue;
            }
            terminal.linha(MENSAGEM_OPCAO_INVALIDA);
        }
    }

    private void imprimirMenu() {
        terminal.linhaEmBranco();
        terminal.linha(MENU);
    }

    private boolean montarPc() {
        terminal.linhaEmBranco();
        while (true) {
            MontagemGuiada fluxo = new MontagemGuiada();
            if (!executarEtapas(fluxo)) {
                return false;
            }

            TelaResumo tela = new TelaResumo(terminal);
            boolean novaMontagem = false;
            while (!novaMontagem) {
                ResumoMontagem resumo = new ResumoMontagem(fluxo.getMontagem());
                if (!resumo.completa()) {
                    tela.imprimirPendencias(resumo);
                    return false;
                }
                TelaResumo.Resultado resultado = tela.executar(resumo);
                if (resultado == TelaResumo.Resultado.SAIR) {
                    return true;
                }
                if (resultado == TelaResumo.Resultado.NOVA_MONTAGEM) {
                    novaMontagem = true;
                } else if (resultado == TelaResumo.Resultado.TROCAR) {
                    trocarPeca(fluxo);
                }
            }
        }
    }

    private boolean executarEtapas(MontagemGuiada fluxo) {
        while (!fluxo.concluir()) {
            ResultadoEtapa resultado = executarEtapa(fluxo, false);
            if (resultado == ResultadoEtapa.CONCLUIDA) {
                fluxo.proximaEtapa();
                continue;
            }
            if (resultado == ResultadoEtapa.VOLTAR) {
                fluxo.etapaAnterior();
                continue;
            }
            return false;
        }
        return true;
    }

    private ResultadoEtapa executarEtapa(MontagemGuiada fluxo, boolean aPartirDoResumo) {
        CategoriaComponente categoria = fluxo.categoriaAtual();
        switch (categoria) {
            case CPU:
                return new EtapaProcessador(terminal, fluxo,
                        catalogo.porCategoria(CategoriaComponente.CPU), avaliador,
                        aPartirDoResumo).executar();
            case PLACA_MAE:
                return new EtapaPlacaMae(terminal, fluxo, filtro, avaliador).executar();
            case MEMORIA:
                return new EtapaMemoria(terminal, fluxo, filtro, avaliador).executar();
            case PLACA_VIDEO:
                return new EtapaPlacaVideo(terminal, fluxo, filtro, avaliador,
                        aPartirDoResumo).executar();
            case ARMAZENAMENTO:
                return new EtapaArmazenamento(terminal, fluxo, filtro, avaliador).executar();
            case FONTE:
                return new EtapaFonte(terminal, fluxo, filtro, avaliador).executar();
            default:
                throw new IllegalStateException("Categoria fora do fluxo guiado: " + categoria);
        }
    }

    private void trocarPeca(MontagemGuiada fluxo) {
        TelaResumo tela = new TelaResumo(terminal);
        int etapa = tela.escolherEtapa(new ResumoMontagem(fluxo.getMontagem()));
        if (etapa == 0) {
            return;
        }
        Montagem antesDaTroca = fluxo.getMontagem().copia();
        fluxo.reabrirEtapa(etapa);

        RevalidadorMontagem revalidador = new RevalidadorMontagem();
        while (true) {
            ResultadoEtapa resultado = executarEtapa(fluxo, true);
            if (resultado != ResultadoEtapa.CONCLUIDA) {
                fluxo.getMontagem().restaurar(antesDaTroca);
                return;
            }
            Optional<RevalidadorMontagem.EtapaInvalida> invalida =
                    revalidador.primeiraInvalida(fluxo.getMontagem());
            if (invalida.isEmpty()) {
                return;
            }
            RevalidadorMontagem.EtapaInvalida problema = invalida.get();
            terminal.linha("Configuracao invalida: a etapa " + problema.getEtapa()
                    + " (" + problema.getCategoria().getRotulo()
                    + ") precisa ser revista - " + problema.getMotivo());
            fluxo.reabrirEtapa(problema.getEtapa());
        }
    }
}
