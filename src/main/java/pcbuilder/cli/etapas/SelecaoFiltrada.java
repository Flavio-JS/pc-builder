package pcbuilder.cli.etapas;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

import pcbuilder.analise.filtro.FiltroEtapa;
import pcbuilder.analise.filtro.ListaFiltrada;
import pcbuilder.analise.limitacao.AvaliadorLimitacoes;
import pcbuilder.analise.limitacao.TextosLimitacao;
import pcbuilder.cli.TabelaComponentes;
import pcbuilder.cli.TelaEtapa;
import pcbuilder.cli.Terminal;
import pcbuilder.enums.CategoriaComponente;
import pcbuilder.modelo.Componente;
import pcbuilder.modelo.Limitacao;
import pcbuilder.modelo.Montagem;
import pcbuilder.relatorio.FormatadorMoeda;
import pcbuilder.servico.MontagemGuiada;

public final class SelecaoFiltrada {

    public static final String COMANDO_VOLTAR = "0";
    public static final String RODAPE_VOLTAR = "[0] Voltar";
    public static final String MENSAGEM_OPCAO_INVALIDA = "Digite o numero de uma das opcoes.";

    private final Terminal terminal;
    private final FiltroEtapa filtro;
    private final AvaliadorLimitacoes avaliador;
    private final TelaEtapa tela;
    private final Opcoes opcoes;

    public SelecaoFiltrada(Terminal terminal, FiltroEtapa filtro,
            AvaliadorLimitacoes avaliador) {
        this(terminal, filtro, avaliador, Opcoes.padrao());
    }

    public SelecaoFiltrada(Terminal terminal, FiltroEtapa filtro,
            AvaliadorLimitacoes avaliador, Opcoes opcoes) {
        this.terminal = Objects.requireNonNull(terminal, "terminal");
        this.filtro = Objects.requireNonNull(filtro, "filtro");
        this.avaliador = Objects.requireNonNull(avaliador, "avaliador");
        this.opcoes = Objects.requireNonNull(opcoes, "opcoes");
        this.tela = new TelaEtapa(terminal);
    }

    public ResultadoEtapa executar(MontagemGuiada fluxo, CategoriaComponente categoria,
            Function<Componente, String> linhaDeApoio,
            Function<Componente, String> mensagemSelecionada) {
        Objects.requireNonNull(fluxo, "fluxo");
        Objects.requireNonNull(categoria, "categoria");
        Objects.requireNonNull(mensagemSelecionada, "mensagemSelecionada");

        terminal.limparTela();
        tela.imprimirPecasEscolhidas(fluxo.getMontagem(), fluxo.etapaAtual());
        tela.imprimirCabecalho(fluxo.etapaAtual(), fluxo.getMontagem());
        tela.imprimirBarraProgresso(fluxo.etapaAtual());
        if (opcoes.getMensagemInicial() != null) {
            terminal.linha(opcoes.getMensagemInicial());
        }

        ListaFiltrada lista = filtro.filtrar(categoria, fluxo.getMontagem());
        if (lista.estaVazia()) {
            return executarSemCompativeis(lista);
        }
        Map<Componente, List<Limitacao>> avisos = avaliador.avaliarLista(
                fluxo.getMontagem(), lista.getCompativeis());

        while (true) {
            tela.imprimirListaFiltrada(lista, linhaDeApoio,
                    componente -> avisos.getOrDefault(componente, List.of()));
            tela.imprimirContexto(fluxo.getMontagem(), fluxo.etapaAtual());
            tela.imprimirRodape(opcoes.getRodapeZero());

            Optional<String> entrada = terminal.perguntar(">");
            if (entrada.isEmpty()) {
                return ResultadoEtapa.CANCELADA;
            }
            String comando = entrada.get();

            if (COMANDO_VOLTAR.equals(comando)) {
                return ResultadoEtapa.VOLTAR;
            }
            if (TelaEtapa.COMANDO_OCULTOS.equalsIgnoreCase(comando)) {
                tela.imprimirOcultos(lista);
                continue;
            }
            if (TelaEtapa.COMANDO_AVISOS.equalsIgnoreCase(comando)) {
                tela.imprimirAvisosDaMontagem(fluxo.getMontagem());
                continue;
            }
            ComandoExtra extra = opcoes.comandoExtra(comando);
            if (extra != null) {
                Optional<ResultadoEtapa> resultadoExtra = extra.executar();
                if (resultadoExtra.isPresent()) {
                    return resultadoExtra.get();
                }
                continue;
            }

            Optional<Componente> escolhido = escolher(lista, comando);
            if (escolhido.isEmpty()) {
                terminal.linha(MENSAGEM_OPCAO_INVALIDA);
                continue;
            }
            Optional<ResultadoEtapa> resultadoSelecao = selecionarComConfirmacao(fluxo,
                    categoria, lista, avisos, escolhido.get(), mensagemSelecionada);
            if (resultadoSelecao.isPresent()) {
                return resultadoSelecao.get();
            }
        }
    }

    private Optional<ResultadoEtapa> selecionarComConfirmacao(MontagemGuiada fluxo,
            CategoriaComponente categoria, ListaFiltrada lista,
            Map<Componente, List<Limitacao>> avisos, Componente escolhido,
            Function<Componente, String> mensagemSelecionada) {
        Componente novo = escolhido;
        while (true) {
            List<Limitacao> avisosNovo = avisos.getOrDefault(novo, List.of());
            if (!avisosNovo.isEmpty()) {
                tela.imprimirAviso(avisosNovo);
                Optional<String> resposta = terminal.perguntar(
                        TelaEtapa.MENSAGEM_CONFIRMAR_OU_TROCAR);
                if (resposta.isEmpty()) {
                    return Optional.of(ResultadoEtapa.CANCELADA);
                }
                if (!resposta.get().isEmpty()) {
                    Optional<Componente> outro = escolher(lista, resposta.get());
                    if (outro.isEmpty()) {
                        terminal.linha(MENSAGEM_OPCAO_INVALIDA);
                        continue;
                    }
                    novo = outro.get();
                    continue;
                }
            }

            Optional<Componente> atual = fluxo.getMontagem().obter(categoria);
            if (atual.isPresent() && !Objects.equals(atual.get(), novo)
                    && !terminal.confirmar("Trocar "
                            + TabelaComponentes.nomeExibicao(atual.get()) + " por "
                            + TabelaComponentes.nomeExibicao(novo) + "?")) {
                return Optional.empty();
            }

            selecionar(fluxo.getMontagem(), categoria, novo, avisosNovo,
                    mensagemSelecionada);
            return Optional.of(ResultadoEtapa.CONCLUIDA);
        }
    }

    public static String descricao(Componente componente) {
        return TabelaComponentes.nomeExibicao(componente) + " - "
                + FormatadorMoeda.reais(componente.getPrecoMedioBRL());
    }

    private ResultadoEtapa executarSemCompativeis(ListaFiltrada lista) {
        tela.imprimirSemCompativeis(lista, opcoes.getMensagemSemCompativeis(),
                opcoes.getLinhaZeroSemCompativeis());
        while (true) {
            Optional<String> entrada = terminal.perguntar(">");
            if (entrada.isEmpty()) {
                return ResultadoEtapa.CANCELADA;
            }
            String comando = entrada.get();
            if (COMANDO_VOLTAR.equals(comando)) {
                return ResultadoEtapa.VOLTAR;
            }
            if (TelaEtapa.COMANDO_OCULTOS.equalsIgnoreCase(comando)) {
                tela.imprimirOcultos(lista);
                continue;
            }
            terminal.linha(MENSAGEM_OPCAO_INVALIDA);
        }
    }

    private static Optional<Componente> escolher(ListaFiltrada lista, String comando) {
        int numero;
        try {
            numero = Integer.parseInt(comando);
        } catch (NumberFormatException causa) {
            return Optional.empty();
        }
        if (numero < 1 || numero > lista.getCompativeis().size()) {
            return Optional.empty();
        }
        return Optional.of(lista.getCompativeis().get(numero - 1));
    }

    private void selecionar(Montagem montagem, CategoriaComponente categoria,
            Componente componente, List<Limitacao> avisos,
            Function<Componente, String> mensagemSelecionada) {
        montagem.limparLimitacoesDe(categoria);
        montagem.registrarLimitacoes(avisos);
        montagem.adicionar(componente);
        terminal.linha(mensagemSelecionada.apply(componente));
        if (terminal.isDetalharLimitacoes()) {
            for (String pendencia : avaliador.pendencias(montagem, componente)) {
                terminal.linha("    " + TextosLimitacao.SEM_DADOS + ": " + pendencia);
            }
        }
    }

    @FunctionalInterface
    public interface ComandoExtra {

        Optional<ResultadoEtapa> executar();
    }

    public static final class Opcoes {

        private final String rodapeZero;
        private final String mensagemSemCompativeis;
        private final String linhaZeroSemCompativeis;
        private final String mensagemInicial;
        private final Map<String, ComandoExtra> comandosExtras;

        public Opcoes(String rodapeZero, String mensagemSemCompativeis,
                String linhaZeroSemCompativeis, String mensagemInicial) {
            this(rodapeZero, mensagemSemCompativeis, linhaZeroSemCompativeis, mensagemInicial,
                    Map.of());
        }

        public Opcoes(String rodapeZero, String mensagemSemCompativeis,
                String linhaZeroSemCompativeis, String mensagemInicial,
                Map<String, ComandoExtra> comandosExtras) {
            this.rodapeZero = Objects.requireNonNull(rodapeZero, "rodapeZero");
            this.mensagemSemCompativeis = Objects.requireNonNull(mensagemSemCompativeis,
                    "mensagemSemCompativeis");
            this.linhaZeroSemCompativeis = Objects.requireNonNull(linhaZeroSemCompativeis,
                    "linhaZeroSemCompativeis");
            this.mensagemInicial = mensagemInicial;
            this.comandosExtras = Map.copyOf(comandosExtras);
        }

        public static Opcoes padrao() {
            return new Opcoes(RODAPE_VOLTAR, TelaEtapa.MENSAGEM_SEM_COMPATIVEIS,
                    "[0] Voltar para trocar a peca anterior", null);
        }

        public String getRodapeZero() {
            return rodapeZero;
        }

        public String getMensagemSemCompativeis() {
            return mensagemSemCompativeis;
        }

        public String getLinhaZeroSemCompativeis() {
            return linhaZeroSemCompativeis;
        }

        public String getMensagemInicial() {
            return mensagemInicial;
        }

        public ComandoExtra comandoExtra(String comando) {
            if (comando == null) {
                return null;
            }
            return comandosExtras.get(comando.trim().toUpperCase(Locale.ROOT));
        }
    }
}
