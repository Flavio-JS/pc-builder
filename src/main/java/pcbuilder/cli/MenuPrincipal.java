package pcbuilder.cli;

import java.util.Optional;

// Motor de compatibilidade (etapas 2 a 6) e revalidador usado na troca de peca.
import pcbuilder.analise.filtro.FiltroEtapa;
import pcbuilder.analise.filtro.RevalidadorMontagem;
// Avaliador das regras de aviso [!], compartilhado por todas as etapas.
import pcbuilder.analise.limitacao.AvaliadorLimitacoes;
// Uma classe de tela por etapa do fluxo guiado; todas devolvem um ResultadoEtapa.
import pcbuilder.cli.etapas.EtapaArmazenamento;
import pcbuilder.cli.etapas.EtapaFonte;
import pcbuilder.cli.etapas.EtapaMemoria;
import pcbuilder.cli.etapas.EtapaPlacaMae;
import pcbuilder.cli.etapas.EtapaPlacaVideo;
import pcbuilder.cli.etapas.EtapaProcessador;
import pcbuilder.cli.etapas.ResultadoEtapa;
// Tipos de dados usados nos campos, parametros e retornos abaixo.
import pcbuilder.enums.CategoriaComponente;
import pcbuilder.mock.CatalogoMock;
import pcbuilder.modelo.Montagem;
import pcbuilder.relatorio.ResumoMontagem;
import pcbuilder.servico.MontagemGuiada;

/**
 * Tela inicial do programa: mostra o menu, conduz a montagem guiada
 * (etapas 1 a 6), apresenta o resumo final e trata a troca de peca.
 */
public final class MenuPrincipal {

    // Codigo devolvido ao Main quando o programa termina normalmente.
    public static final int SAIDA_SUCESSO = 0;

    // Textos do menu: constantes para que os testes reusem as mesmas strings.
    public static final String OPCAO_MONTAR = "1";
    public static final String OPCAO_SAIR = "0";
    public static final String MENU = "[1] Montar PC (guiado)   [0] Sair";
    public static final String MENSAGEM_OPCAO_INVALIDA = "Digite o numero de uma das opcoes.";

    // Dependencias da tela, definidas uma unica vez.
    private final CatalogoMock catalogo;   // base ja carregada e validada pelo Main
    private final Terminal terminal;       // entrada/saida do usuario (trocavel nos testes)
    private final FiltroEtapa filtro;      // filtro de compatibilidade das etapas 2 a 6
    private final AvaliadorLimitacoes avaliador = new AvaliadorLimitacoes();  // regras de aviso

    // Guarda catalogo e terminal e cria o filtro padrao (sem explicacao de itens ocultos).
    public MenuPrincipal(CatalogoMock catalogo, Terminal terminal) {
        this.catalogo = catalogo;
        this.terminal = terminal;
        this.filtro = new FiltroEtapa(catalogo);
    }

    // Laco do menu: mostra as opcoes, le a escolha e so sai com [0] ou fim da entrada.
    public int executar() {
        while (true) {                                  // permanece no menu ate o usuario sair
            imprimirMenu();                             // imprime linha em branco + menu
            Optional<String> entrada = terminal.perguntar(">");  // le a opcao (vazio = EOF)
            if (entrada.isEmpty()) {                    // entrada terminou (Ctrl+D / stream vazio)
                return SAIDA_SUCESSO;                   // encerra sem erro
            }

            String opcao = entrada.get();               // opcao ja chega sem espacos nas pontas
            if (OPCAO_SAIR.equals(opcao)) {             // [0] Sair
                return SAIDA_SUCESSO;                   // encerra sem erro
            }
            if (OPCAO_MONTAR.equals(opcao)) {           // [1] Montar PC
                if (montarPc()) {                       // true = usuario encerrou pelo resumo
                    return SAIDA_SUCESSO;               // propaga o encerramento ao Main
                }
                continue;                               // montagem cancelada: volta ao menu
            }
            terminal.linha(MENSAGEM_OPCAO_INVALIDA);    // tecla desconhecida: avisa e repete
        }
    }

    // Separador visual + linha com as opcoes do menu.
    private void imprimirMenu() {
        terminal.linhaEmBranco();   // separa o menu da saida anterior
        terminal.linha(MENU);       // "[1] Montar PC (guiado)   [0] Sair"
    }

    // Executa uma montagem completa; devolve true quando o usuario encerra pelo resumo.
    private boolean montarPc() {
        terminal.linhaEmBranco();                              // respiro visual apos o menu
        while (true) {                                         // permite [N] sem voltar ao menu
            MontagemGuiada fluxo = new MontagemGuiada();       // montagem vazia, etapa 1
            if (!executarEtapas(fluxo)) {                      // rodou as 6 etapas? false = cancelou
                return false;                                  // devolve o controle ao menu
            }

            TelaResumo tela = new TelaResumo(terminal);         // tela de resumo do fim
            boolean novaMontagem = false;                       // controla a repeticao do laco
            while (!novaMontagem) {                             // refaz o resumo apos cada troca
                // Retrato da montagem atual: pecas, total, avisos e pendencias.
                ResumoMontagem resumo = new ResumoMontagem(fluxo.getMontagem());
                if (!resumo.completa()) {                       // faltou etapa obrigatoria
                    tela.imprimirPendencias(resumo);            // lista as etapas que faltam
                    return false;                               // volta ao menu principal
                }
                TelaResumo.Resultado resultado = tela.executar(resumo);   // tabela + le a acao
                if (resultado == TelaResumo.Resultado.SAIR) {             // [0] Sair
                    return true;                                          // encerra o programa
                }
                if (resultado == TelaResumo.Resultado.NOVA_MONTAGEM) {    // [N] Nova montagem
                    novaMontagem = true;                                  // sai do laco interno
                } else if (resultado == TelaResumo.Resultado.TROCAR) {    // [T] Trocar peca
                    trocarPeca(fluxo);                                    // reabre e revalida
                }
            }
        }
    }

    // Percorre as etapas 1 a 6 respeitando avancar/voltar; false quando o usuario cancela.
    private boolean executarEtapas(MontagemGuiada fluxo) {
        while (!fluxo.concluir()) {                     // enquanto houver etapa pendente
            ResultadoEtapa resultado = executarEtapa(fluxo, false);   // abre a etapa atual
            if (resultado == ResultadoEtapa.CONCLUIDA) {              // peca escolhida
                fluxo.proximaEtapa();                                 // avanca o ponteiro
                continue;                                             // vai para a proxima
            }
            if (resultado == ResultadoEtapa.VOLTAR) {                 // digitou [0] Voltar
                fluxo.etapaAnterior();                                // recua uma etapa
                continue;                                             // reabre a anterior
            }
            return false;   // CANCELADA: o usuario descartou a montagem
        }
        return true;        // passou da ultima etapa: montagem com todas as pecas
    }

    // Escolhe a tela da categoria da etapa atual e devolve o resultado dela.
    private ResultadoEtapa executarEtapa(MontagemGuiada fluxo, boolean aPartirDoResumo) {
        CategoriaComponente categoria = fluxo.categoriaAtual();   // etapa atual -> categoria
        return switch (categoria) {                               // uma tela por categoria
            // etapa 1: lista de CPUs do catalogo, sem filtro
            case CPU -> new EtapaProcessador(terminal, fluxo,
                    catalogo.porCategoria(CategoriaComponente.CPU), avaliador,
                    aPartirDoResumo).executar();
            case PLACA_MAE ->    // etapa 2: lista filtrada pela compatibilidade
                    new EtapaPlacaMae(terminal, fluxo, filtro, avaliador).executar();
            case MEMORIA ->      // etapa 3: idem, com variantes de 2 pentes
                    new EtapaMemoria(terminal, fluxo, filtro, avaliador).executar();
            case PLACA_VIDEO ->  // etapa 4: opcional quando a CPU tem video integrado
                    new EtapaPlacaVideo(terminal, fluxo, filtro, avaliador,
                            aPartirDoResumo).executar();
            case ARMAZENAMENTO ->  // etapa 5
                    new EtapaArmazenamento(terminal, fluxo, filtro, avaliador).executar();
            case FONTE ->          // etapa 6
                    new EtapaFonte(terminal, fluxo, filtro, avaliador).executar();
        };
    }

    // [T] do resumo: reabre a etapa escolhida, refaz a escolha e revalida a montagem inteira.
    private void trocarPeca(MontagemGuiada fluxo) {
        TelaResumo tela = new TelaResumo(terminal);            // reaproveita a tela de resumo
        // Pergunta qual etapa trocar (0 = desistiu da troca).
        int etapa = tela.escolherEtapa(new ResumoMontagem(fluxo.getMontagem()));
        if (etapa == 0) {                                      // [0] escolhido
            return;                                            // resumo continua como estava
        }
        Montagem antesDaTroca = fluxo.getMontagem().copia();   // backup do estado atual
        fluxo.reabrirEtapa(etapa);                             // posiciona na etapa escolhida

        RevalidadorMontagem revalidador = new RevalidadorMontagem();   // regras duras
        while (true) {                                         // repete ate a montagem ficar valida
            ResultadoEtapa resultado = executarEtapa(fluxo, true);   // abre a etapa (modo troca)
            if (resultado != ResultadoEtapa.CONCLUIDA) {       // cancelou ou voltou
                fluxo.getMontagem().restaurar(antesDaTroca);   // desfaz tudo o que mudou
                return;                                        // volta ao resumo anterior
            }
            // A peca nova invalidou alguma etapa anterior?
            Optional<RevalidadorMontagem.EtapaInvalida> invalida =
                    revalidador.primeiraInvalida(fluxo.getMontagem());
            if (invalida.isEmpty()) {                          // tudo continua compativel
                return;                                        // resumo sera recalculado
            }
            RevalidadorMontagem.EtapaInvalida problema = invalida.get();   // etapa + motivo
            terminal.linha("Configuracao invalida: a etapa " + problema.getEtapa()
                    + " (" + problema.getCategoria().getRotulo()
                    + ") precisa ser revista - " + problema.getMotivo());  // avisa o usuario
            fluxo.reabrirEtapa(problema.getEtapa());           // leva direto a etapa culpada
        }
    }
}
