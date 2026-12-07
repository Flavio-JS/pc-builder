package pcbuilder.cli;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

import pcbuilder.analise.limitacao.TextosLimitacao;
import pcbuilder.config.OrdemEtapas;
import pcbuilder.modelo.Limitacao;
import pcbuilder.relatorio.FormatadorMoeda;
import pcbuilder.relatorio.ResumoMontagem;
import pcbuilder.relatorio.TabelaResumo;

public final class TelaResumo {

    public static final String TITULO = "=== Resumo da sua montagem ===";
    public static final String NOTA_SEM_PRECO = "(*) inclui peca sem preco no catalogo";
    public static final String RODAPE = "[T] Trocar uma peca   [N] Nova montagem   [0] Sair";
    public static final String MENSAGEM_OPCAO_INVALIDA = "Digite uma das opcoes.";
    public static final String TITULO_TROCA = "=== Trocar uma peca ===";
    public static final String MENSAGEM_ETAPA_INVALIDA =
            "Digite o numero da etapa ou 0 para voltar.";

    public static final String COMANDO_NOVA = "N";
    public static final String COMANDO_SAIR = "0";
    public static final String COMANDO_TROCAR = "T";

    public enum Resultado {
        TROCAR,
        NOVA_MONTAGEM,
        SAIR
    }

    private final Terminal terminal;

    public TelaResumo(Terminal terminal) {
        this.terminal = terminal;
    }

    public void imprimir(ResumoMontagem resumo) {
        terminal.linha(TITULO);
        terminal.linha(TabelaResumo.separador());
        terminal.linha(TabelaResumo.cabecalho());
        terminal.linha(TabelaResumo.separador());
        for (ResumoMontagem.LinhaResumo linha : resumo.getLinhas()) {
            terminal.linha(TabelaResumo.linha(linha.getEtapa(),
                    linha.getCategoria().getRotulo(), linha.getPeca(),
                    linha.getPrecoFormatado()));
        }
        terminal.linha(TabelaResumo.separador());
        terminal.linha(TabelaResumo.total(FormatadorMoeda.reais(resumo.getTotal())));
        if (resumo.possuiPecaSemPreco()) {
            terminal.linha(NOTA_SEM_PRECO);
        }
        List<Limitacao> avisos = resumo.getAvisos();
        if (!avisos.isEmpty()) {
            terminal.linhaEmBranco();
            terminal.linha("Avisos: " + avisos.size());
            for (Limitacao limitacao : avisos) {
                terminal.linha(TextosLimitacao.resumo(limitacao));
            }
        }
        terminal.linha(TabelaResumo.separador());
        terminal.linha(RODAPE);
    }

    public void imprimirPendencias(ResumoMontagem resumo) {
        terminal.linha("Complete as etapas pendentes: " + resumo.descricaoPendencias() + ".");
    }

    public Resultado executar(ResumoMontagem resumo) {
        terminal.limparTela();
        while (true) {
            imprimir(resumo);
            Optional<String> entrada = terminal.perguntar(">");
            if (entrada.isEmpty()) {
                return Resultado.SAIR;
            }
            String comando = entrada.get().toUpperCase(Locale.ROOT);
            if (COMANDO_NOVA.equals(comando)) {
                return Resultado.NOVA_MONTAGEM;
            }
            if (COMANDO_SAIR.equals(comando)) {
                return Resultado.SAIR;
            }
            if (COMANDO_TROCAR.equals(comando)) {
                return Resultado.TROCAR;
            }
            terminal.linha(MENSAGEM_OPCAO_INVALIDA);
        }
    }

    public int escolherEtapa(ResumoMontagem resumo) {
        terminal.limparTela();
        while (true) {
            terminal.linha(TITULO_TROCA);
            for (ResumoMontagem.LinhaResumo linha : resumo.getLinhas()) {
                String preco = linha.isSelecionada()
                        ? " - " + FormatadorMoeda.reais(linha.getPreco())
                        : "";
                terminal.linha(" " + linha.getEtapa() + ") "
                        + linha.getCategoria().getRotulo() + " - "
                        + linha.getPeca() + preco);
            }
            terminal.linha("[0] Voltar");

            Optional<String> entrada = terminal.perguntar(">");
            if (entrada.isEmpty()) {
                return 0;
            }
            try {
                int etapa = Integer.parseInt(entrada.get());
                if (etapa >= 0 && etapa <= OrdemEtapas.TOTAL_ETAPAS) {
                    return etapa;
                }
            } catch (NumberFormatException ignorada) {
            }
            terminal.linha(MENSAGEM_ETAPA_INVALIDA);
        }
    }
}
