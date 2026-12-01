package pcbuilder.cli;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import pcbuilder.analise.filtro.ItemOculto;
import pcbuilder.analise.filtro.ListaFiltrada;
import pcbuilder.analise.limitacao.TextosLimitacao;
import pcbuilder.config.OrdemEtapas;
import pcbuilder.enums.CategoriaComponente;
import pcbuilder.modelo.Componente;
import pcbuilder.modelo.Limitacao;
import pcbuilder.modelo.Montagem;
import pcbuilder.relatorio.FormatadorMoeda;

public final class TelaEtapa {

    public static final String COMANDO_OCULTOS = "M";
    public static final String RODAPE_OCULTOS = "[" + COMANDO_OCULTOS + "] Ver ocultos";
    public static final String COMANDO_AVISOS = "L";
    public static final String RODAPE_AVISOS = "[" + COMANDO_AVISOS + "] Avisos";
    public static final String MENSAGEM_CONTINUAR = "[Enter] para continuar";
    public static final String MENSAGEM_CONFIRMAR_OU_TROCAR =
            MENSAGEM_CONTINUAR + " ou o numero de outra opcao";
    public static final String MENSAGEM_SEM_COMPATIVEIS =
            "Nenhum componente compativel com a sua configuracao ate aqui.";
    public static final String MENSAGEM_SEM_AVISOS = "Nenhum aviso ate aqui.";

    private static final String CONCLUIDA_ABRE = "[+";
    private static final String ATUAL_ABRE = ">>[";
    private static final String ATUAL_FECHA = "]<<";
    private static final String PENDENTE_ABRE = "[";
    private static final String PENDENTE_FECHA = "]";
    private static final String ESPACO_ENTRE_ETAPAS = "   ";

    private final Terminal terminal;

    public TelaEtapa(Terminal terminal) {
        this.terminal = terminal;
    }

    public void imprimirCabecalho(int etapa) {
        imprimirCabecalho(etapa, new Montagem());
    }

    public void imprimirCabecalho(int etapa, Montagem montagem) {
        String situacao = OrdemEtapas.obrigatoria(etapa, montagem) ? "obrigatorio" : "opcional";
        terminal.linha("=== Etapa " + etapa + " de " + OrdemEtapas.TOTAL_ETAPAS + " - "
                + OrdemEtapas.categoria(etapa).getRotulo() + " (" + situacao + ") ===");
    }

    public void imprimirBarraProgresso(int etapaAtual) {
        terminal.linha(barraProgresso(etapaAtual));
    }

    public void imprimirPecasEscolhidas(Montagem montagem, int etapaAtual) {
        for (int etapa = 1; etapa <= OrdemEtapas.TOTAL_ETAPAS; etapa++) {
            if (etapa == etapaAtual) {
                continue;
            }
            CategoriaComponente categoria = OrdemEtapas.categoria(etapa);
            montagem.obter(categoria).ifPresent(componente -> terminal.linha(
                    rotuloSelecionado(categoria) + ": "
                            + TabelaComponentes.nomeExibicao(componente) + " - "
                            + FormatadorMoeda.reais(componente.getPrecoMedioBRL())));
        }
    }

    public void imprimirContexto(Montagem montagem, int etapaAtual) {
        List<String> partes = new ArrayList<>();
        partes.add("Etapa " + etapaAtual + " - "
                + OrdemEtapas.categoria(etapaAtual).getRotulo()
                + " (" + (OrdemEtapas.obrigatoria(etapaAtual, montagem)
                        ? "obrigatorio" : "opcional") + ")");
        for (int etapa = 1; etapa <= OrdemEtapas.TOTAL_ETAPAS; etapa++) {
            if (etapa == etapaAtual) {
                continue;
            }
            CategoriaComponente categoria = OrdemEtapas.categoria(etapa);
            int numeroEtapa = etapa;
            montagem.obter(categoria).ifPresent(componente -> partes.add(
                    OrdemEtapas.rotuloCurto(numeroEtapa) + ": "
                            + TabelaComponentes.nomeExibicao(componente)));
        }
        terminal.linha(TabelaComponentes.truncar(String.join(" | ", partes),
                TabelaComponentes.LARGURA));
    }

    private static String rotuloSelecionado(CategoriaComponente categoria) {
        switch (categoria) {
            case CPU:
                return "Processador selecionado";
            case PLACA_MAE:
                return "Placa-mae selecionada";
            case MEMORIA:
                return "Memoria selecionada";
            case PLACA_VIDEO:
                return "Placa de video selecionada";
            case ARMAZENAMENTO:
                return "Armazenamento selecionado";
            case FONTE:
                return "Fonte selecionada";
            default:
                return "Peca selecionada";
        }
    }

    public static String barraProgresso(int etapaAtual) {
        StringBuilder barra = new StringBuilder();
        for (int etapa = 1; etapa <= OrdemEtapas.TOTAL_ETAPAS; etapa++) {
            if (etapa > 1) {
                barra.append(ESPACO_ENTRE_ETAPAS);
            }
            String rotulo = OrdemEtapas.rotuloCurto(etapa);
            if (etapa == etapaAtual) {
                barra.append(ATUAL_ABRE).append(rotulo).append(ATUAL_FECHA);
            } else if (etapa < etapaAtual) {
                barra.append(CONCLUIDA_ABRE).append(rotulo).append(PENDENTE_FECHA);
            } else {
                barra.append(PENDENTE_ABRE).append(rotulo).append(PENDENTE_FECHA);
            }
        }
        return barra.toString();
    }

    public void imprimirListaFiltrada(ListaFiltrada lista,
            Function<Componente, String> linhaDeApoio) {
        imprimirListaFiltrada(lista, linhaDeApoio, componente -> List.of());
    }

    public void imprimirListaFiltrada(ListaFiltrada lista,
            Function<Componente, String> linhaDeApoio,
            Function<Componente, List<Limitacao>> limitacoes) {
        imprimirSeparador();
        terminal.linha(TabelaComponentes.cabecalho());
        imprimirSeparador();
        List<Componente> compativeis = lista.getCompativeis();
        List<String> apoios = new ArrayList<>();
        for (Componente componente : compativeis) {
            apoios.add(linhaDeApoio == null ? "" : linhaDeApoio.apply(componente));
        }
        apoios = TabelaComponentes.alinharApoios(apoios);
        int comAviso = 0;
        for (int indice = 0; indice < compativeis.size(); indice++) {
            Componente componente = compativeis.get(indice);
            List<Limitacao> avisos = limitacoes == null
                    ? List.of()
                    : limitacoes.apply(componente);
            boolean marcado = avisos != null && !avisos.isEmpty();
            if (marcado) {
                comAviso++;
            }
            terminal.linha(TabelaComponentes.linha(
                    marcado,
                    indice + 1,
                    TabelaComponentes.nomeExibicao(componente),
                    FormatadorMoeda.reais(componente.getPrecoMedioBRL()),
                    apoios.get(indice)));
        }
        imprimirSeparador();
        terminal.linha(textoRodape(lista, comAviso));
    }

    public static String textoRodape(ListaFiltrada lista, int comAviso) {
        String contagem = textoContagem(lista);
        if (comAviso > 0) {
            contagem = contagem + ESPACO_ENTRE_ETAPAS + comAviso + " com aviso [!]";
        }
        if (lista.quantidadeOcultos() > 0) {
            contagem = contagem + ESPACO_ENTRE_ETAPAS + RODAPE_OCULTOS;
        }
        if (comAviso > 0) {
            contagem = contagem + ESPACO_ENTRE_ETAPAS + RODAPE_AVISOS;
        }
        return contagem;
    }

    public static String textoContagem(ListaFiltrada lista) {
        int compativeis = lista.getCompativeis().size();
        int ocultos = lista.quantidadeOcultos();
        String textoCompativeis = compativeis == 1
                ? "1 componente compativel"
                : compativeis + " componentes compativeis";
        String textoOcultos;
        if (ocultos == 0) {
            textoOcultos = "nenhum oculto por incompatibilidade";
        } else if (ocultos == 1) {
            textoOcultos = "1 oculto por incompatibilidade";
        } else {
            textoOcultos = ocultos + " ocultos por incompatibilidade";
        }
        return textoCompativeis + " (" + textoOcultos + ")";
    }

    public void imprimirOcultos(ListaFiltrada lista) {
        imprimirSeparador();
        List<ItemOculto> ocultos = lista.getOcultos();
        if (ocultos.isEmpty()) {
            terminal.linha("Nenhum componente foi ocultado nesta etapa.");
            return;
        }
        terminal.linha("Ocultos por incompatibilidade (" + ocultos.size() + "):");
        for (ItemOculto oculto : ocultos) {
            terminal.linha(" " + TabelaComponentes.nomeExibicao(oculto.getComponente())
                    + " - incompativel: " + oculto.getMotivo());
        }
        terminal.linha("Estes itens nao encaixam na sua configuracao e nao podem ser escolhidos.");
    }

    public void imprimirSemCompativeis(ListaFiltrada lista) {
        imprimirSemCompativeis(lista, MENSAGEM_SEM_COMPATIVEIS,
                "[0] Voltar para trocar a peca anterior");
    }

    public void imprimirSemCompativeis(ListaFiltrada lista, String mensagem, String linhaZero) {
        terminal.linha(mensagem);
        lista.motivoPredominante()
                .ifPresent(motivo -> terminal.linha("Motivo predominante: " + motivo));
        terminal.linha(linhaZero);
    }

    public void imprimirLimitacao(Limitacao limitacao) {
        for (String linha : TextosLimitacao.linhas(limitacao)) {
            terminal.linha(linha);
        }
    }

    public void imprimirAvisoSelecao(List<Limitacao> avisos) {
        if (avisos == null || avisos.isEmpty()) {
            return;
        }
        imprimirAviso(avisos);
        terminal.perguntar(MENSAGEM_CONTINUAR);
    }

    public void imprimirAviso(List<Limitacao> avisos) {
        if (avisos == null || avisos.isEmpty()) {
            return;
        }
        for (Limitacao limitacao : avisos) {
            imprimirLimitacao(limitacao);
        }
    }

    public void imprimirAvisosDaMontagem(Montagem montagem) {
        imprimirSeparador();
        List<Limitacao> avisos = montagem.getLimitacoes();
        if (avisos.isEmpty()) {
            terminal.linha(MENSAGEM_SEM_AVISOS);
            return;
        }
        terminal.linha("Avisos acumulados (" + avisos.size() + "):");
        for (Limitacao limitacao : avisos) {
            imprimirLimitacao(limitacao);
        }
    }

    public void imprimirSeparador() {
        terminal.linha(TabelaComponentes.separador());
    }

    public void imprimirRodape(String... comandos) {
        imprimirSeparador();
        terminal.linha(String.join(ESPACO_ENTRE_ETAPAS, comandos));
    }
}
