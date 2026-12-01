package pcbuilder.analise;

import java.util.ArrayList;
import java.util.List;

import pcbuilder.modelo.Fonte;
import pcbuilder.modelo.Montagem;

public final class RequisitosFonte {

    public enum TipoConector {

        PCIE_16("16-pinos", "16 pinos", "placa de video"),
        PCIE_8("8-pinos", "8 pinos", "placa de video"),
        PCIE_6("6-pinos", "6 pinos", "placa de video"),
        CPU_8("8-pinos", "8 pinos para a CPU", "placa-mae");

        private final String rotulo;
        private final String rotuloFiltro;
        private final String origem;

        TipoConector(String rotulo, String rotuloFiltro, String origem) {
            this.rotulo = rotulo;
            this.rotuloFiltro = rotuloFiltro;
            this.origem = origem;
        }

        public String getRotulo() {
            return rotulo;
        }

        public String getRotuloFiltro() {
            return rotuloFiltro;
        }

        public String getOrigem() {
            return origem;
        }
    }

    public static final class Requisito {

        private final TipoConector tipo;
        private final int quantidade;

        public Requisito(TipoConector tipo, int quantidade) {
            this.tipo = tipo;
            this.quantidade = quantidade;
        }

        public TipoConector getTipo() {
            return tipo;
        }

        public int getQuantidade() {
            return quantidade;
        }
    }

    private RequisitosFonte() {
    }

    public static int potenciaNecessariaWatts(Montagem montagem) {
        return CalculadoraConsumo.consumoComMargemWatts(montagem);
    }

    public static List<Requisito> conectores(Montagem montagem) {
        List<Requisito> requisitos = new ArrayList<>();
        ComponentesDaMontagem.placaVideo(montagem).ifPresent(gpu -> {
            adicionar(requisitos, TipoConector.PCIE_16, gpu.getQuantidadeConectores16pin());
            adicionar(requisitos, TipoConector.PCIE_8, gpu.getQuantidadeConectores8pin());
            adicionar(requisitos, TipoConector.PCIE_6, gpu.getQuantidadeConectores6pin());
        });
        ComponentesDaMontagem.placaMae(montagem).ifPresent(placa -> adicionar(requisitos,
                TipoConector.CPU_8, placa.getQuantidadeConectoresCPU8pin()));
        return List.copyOf(requisitos);
    }

    public static int disponivel(Fonte fonte, TipoConector tipo) {
        switch (tipo) {
            case PCIE_16:
                return fonte.getQuantidadeConectores16pin12VHPWR();
            case PCIE_8:
                return fonte.getQuantidadeConectoresPCIe8pin();
            case PCIE_6:
                return fonte.getQuantidadeConectoresPCIe6pin();
            case CPU_8:
                return fonte.getQuantidadeConectoresCPU8pin();
            default:
                return 0;
        }
    }

    public static String descricaoConectores(Montagem montagem) {
        List<String> partes = new ArrayList<>();
        for (Requisito requisito : conectores(montagem)) {
            partes.add(requisito.getQuantidade() + "x " + requisito.getTipo().getRotulo()
                    + " (" + requisito.getTipo().getOrigem() + ")");
        }
        return String.join(" + ", partes);
    }

    private static void adicionar(List<Requisito> requisitos, TipoConector tipo, int quantidade) {
        if (quantidade > 0) {
            requisitos.add(new Requisito(tipo, quantidade));
        }
    }
}
