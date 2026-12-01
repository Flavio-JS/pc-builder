package pcbuilder.analise.limitacao;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import pcbuilder.analise.CalculadoraPcie;
import pcbuilder.enums.CategoriaComponente;
import pcbuilder.enums.TipoMidia;
import pcbuilder.modelo.Armazenamento;
import pcbuilder.modelo.Componente;
import pcbuilder.modelo.Fonte;
import pcbuilder.modelo.Limitacao;
import pcbuilder.modelo.Memoria;
import pcbuilder.modelo.PlacaMae;
import pcbuilder.modelo.PlacaVideo;
import pcbuilder.modelo.Processador;

public final class TextosLimitacao {

    public static final String ESCOLHA_VALIDA = "A escolha continua valida.";
    public static final String SEM_DADOS = "Sem dados para calcular";

    private static final String MARCADOR = "[!]";
    private static final String IDENTACAO = "    ";

    private TextosLimitacao() {
    }

    public static List<String> linhas(Limitacao limitacao) {
        List<String> linhas = new ArrayList<>();
        linhas.add(cabecalho(limitacao));
        linhas.add(IDENTACAO + detalhe(limitacao));
        linhas.add(IDENTACAO + ESCOLHA_VALIDA);
        return linhas;
    }

    public static String nome(Componente componente) {
        if (componente == null) {
            return "?";
        }
        String fabricante = componente.getFabricante();
        if (fabricante == null || fabricante.isBlank()) {
            return componente.getModelo();
        }
        return fabricante + " " + componente.getModelo();
    }

    public static String percentual(double valor) {
        return String.format(Locale.ROOT, "~%.0f%%", valor);
    }

    public static String percentualExato(double valor) {
        return String.format(Locale.ROOT, "%.0f%%", valor);
    }

    private static String cabecalho(Limitacao limitacao) {
        String severidade = limitacao.getSeveridade().name();
        String limitante = nome(limitacao.getComponenteLimitante());
        if (limitacao.getComponenteLimitante().equals(limitacao.getComponenteAfetado())) {
            return MARCADOR + " " + severidade + " - " + limitante + ":";
        }
        return MARCADOR + " " + severidade + " - " + limitante + " limita "
                + nome(limitacao.getComponenteAfetado()) + ":";
    }

    private static String detalhe(Limitacao limitacao) {
        if (limitacao.getCampoComparado() == null || limitacao.getCampoComparado().isBlank()) {
            return limitacao.getConsequencia();
        }
        String operador = "percentualCargaFonte".equals(limitacao.getCampoComparado())
                ? " fora de "
                : " > ";
        return limitacao.getCampoComparado() + ": " + valorOuTraco(limitacao.getValorDoNovo())
                + operador + valorOuTraco(limitacao.getValorSuportado())
                + " (" + limitacao.getConsequencia() + ")";
    }

    private static String valorOuTraco(String valor) {
        return valor == null || valor.isBlank() ? "--" : valor;
    }

    public static String vrm(PlacaMae placaMae, Processador cpu, double uso, int limite) {
        return "o VRM da placa-mae " + nome(placaMae) + " trabalha a "
                + percentual(uso) + " da capacidade para alimentar o " + nome(cpu)
                + " (limite seguro: " + limite + "%): a placa pode reduzir a frequencia da CPU"
                + " para se proteger do calor.";
    }

    public static String resumo(Limitacao limitacao) {
        String campo = limitacao.getCampoComparado() == null
                ? ""
                : limitacao.getCampoComparado() + " ";
        String operador = "percentualCargaFonte".equals(limitacao.getCampoComparado())
                ? " fora de "
                : " > ";
        return MARCADOR + " " + nome(limitacao.getComponenteAfetado()) + ": " + campo
                + valorOuTraco(limitacao.getValorDoNovo()) + operador
                + valorOuTraco(limitacao.getValorSuportado());
    }

    public static String expo(Memoria memoria, PlacaMae placaMae) {
        Integer jedec = memoria.getFrequenciaJEDECBaseMTs();
        return "esta memoria foi feita para o perfil " + perfis(memoria)
                + " e a placa-mae " + nome(placaMae) + " nao suporta esse perfil: o kit vai"
                + " rodar no perfil JEDEC"
                + (jedec != null && jedec > 0 ? " (" + jedec + " MT/s)" : "")
                + ", abaixo da frequencia anunciada.";
    }

    private static String perfis(Memoria memoria) {
        if (memoria.isPerfilEXPO() && memoria.isPerfilXMP()) {
            return "EXPO/XMP";
        }
        return memoria.isPerfilEXPO() ? "EXPO" : "XMP";
    }

    public static String bios(PlacaMae placaMae, Processador cpu) {
        String detalhe = placaMae.isSuportaAtualizacaoBIOSSemCPU()
                ? "a placa atualiza a BIOS sem precisar de uma CPU compativel"
                : "se a BIOS vier antiga, pode ser preciso uma CPU compativel so para atualizar";
        return "esta placa-mae pode exigir atualizacao de BIOS para o processador "
                + nome(cpu) + " (" + detalhe + ").";
    }

    public static String frequenciaMemoria(Componente limitante, Memoria memoria,
            int frequenciaEfetiva, double perda) {
        return rotulo(limitante) + " suporta ate " + frequenciaEfetiva + " MT/s."
                + " Esta memoria (" + memoria.getFrequenciaMTs() + " MT/s) vai rodar a "
                + frequenciaEfetiva + " MT/s: perda de " + percentual(perda)
                + " da frequencia.";
    }

    public static String singleChannel(Memoria memoria, int canais) {
        return "este kit tem " + memoria.getQuantidadePentes() + " pente(s) e a configuracao"
                + " oferece " + canais + " canais: em single channel a banda de memoria cai"
                + " cerca de metade.";
    }

    public static String pcieGpu(PlacaMae placaMae, PlacaVideo gpu, double perda) {
        int pistasSlot = CalculadoraPcie.pistasEfetivas(gpu.getPistasPCIe(),
                placaMae.getPistasSlotPCIe16());
        return "o slot x16 da placa-mae " + nome(placaMae) + " e "
                + CalculadoraPcie.descricao(placaMae.getVersaoSlotPCIe16(), pistasSlot)
                + " e esta placa de video e "
                + CalculadoraPcie.descricao(gpu.getVersaoPCIe(), gpu.getPistasPCIe())
                + ": a banda cai " + percentual(perda)
                + " (a placa funciona, so nao no maximo).";
    }

    public static String transienteFonte(Fonte fonte, PlacaVideo gpu) {
        return "a placa de video " + nome(gpu) + " tem picos de "
                + gpu.getPicoTransienteWatts() + " W, acima dos "
                + fonte.getPotenciaTrilho12VWatts() + " W do trilho de 12 V da fonte "
                + nome(fonte) + ": a maquina pode desligar sob carga.";
    }

    public static String vram(PlacaVideo gpu, int minimoGB) {
        String resolucao = gpu.getResolucaoAlvo() == null
                ? "a resolucao alvo"
                : gpu.getResolucaoAlvo().getRotulo();
        return "a placa de video " + nome(gpu) + " tem " + gpu.getMemoriaVRAMGB()
                + " GB de VRAM, abaixo dos " + minimoGB + " GB recomendados para "
                + resolucao + ": jogos podem engasgar e usar texturas reduzidas.";
    }

    public static String eficienciaFonte(Fonte fonte, double carga) {
        return "a fonte " + nome(fonte) + " vai trabalhar a " + percentual(carga)
                + " da carga (a faixa mais eficiente e 40-60%): gasta um pouco mais de"
                + " energia e esquenta mais.";
    }

    public static String armazenamento(PlacaMae placaMae, Armazenamento armazenamento,
            String capacidadeSlot, String capacidadeMidia, double perda) {
        return "o slot da placa-mae " + nome(placaMae) + " entrega ate " + capacidadeSlot
                + " e este armazenamento chega a " + capacidadeMidia + ": perda de "
                + percentual(perda) + " de velocidade.";
    }

    public static String midiaLenta(Armazenamento armazenamento) {
        if (armazenamento.getTipoMidia() == TipoMidia.HDD) {
            return "este HD mecanico funciona, mas e muito mais lento que um SSD NVMe"
                    + " (o sistema demora mais para iniciar e os programas carregam devagar).";
        }
        return "este SSD SATA funciona, mas e mais lento que um SSD NVMe"
                + " (a diferenca aparece no tempo de carregamento do sistema e dos jogos).";
    }

    public static String pistasPcie(Processador cpu, int necessarias, int disponiveis) {
        return "o processador " + nome(cpu) + " tem " + disponiveis
                + " pistas PCIe e a configuracao pede " + necessarias
                + ": os slots restantes passam a dividir pistas do chipset (o segundo M.2"
                + " pode desativar uma porta SATA ou reduzir o slot x16 para x8).";
    }

    public static String gargaloCpuGpu(Processador cpu, PlacaVideo gpu) {
        String resolucao = gpu.getResolucaoAlvo() == null
                ? "a resolucao alvo"
                : gpu.getResolucaoAlvo().getRotulo();
        return "o processador " + nome(cpu) + " (indice "
                + cpu.getIndiceDesempenhoSingleThread() + ") e mais fraco que a placa de"
                + " video " + nome(gpu) + " (indice " + gpu.getIndiceDesempenhoGPU()
                + "): em " + resolucao + " a placa nao vai ser usada por completo"
                + " (gargalo de CPU).";
    }

    private static String rotulo(Componente componente) {
        CategoriaComponente categoria = componente.getCategoria();
        String artigo;
        switch (categoria) {
            case PLACA_MAE:
                artigo = "A placa-mae ";
                break;
            case CPU:
                artigo = "O processador ";
                break;
            case MEMORIA:
                artigo = "A memoria ";
                break;
            default:
                artigo = "A peca ";
                break;
        }
        return artigo + nome(componente);
    }
}
