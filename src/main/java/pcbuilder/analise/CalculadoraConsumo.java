package pcbuilder.analise;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import pcbuilder.config.ParametrosCalculo;
import pcbuilder.enums.CategoriaComponente;
import pcbuilder.modelo.Armazenamento;
import pcbuilder.modelo.Componente;
import pcbuilder.modelo.Montagem;
import pcbuilder.modelo.PlacaVideo;
import pcbuilder.modelo.Processador;

public final class CalculadoraConsumo {

    private static final List<CategoriaComponente> AUXILIARES = List.of(
            CategoriaComponente.PLACA_MAE,
            CategoriaComponente.MEMORIA,
            CategoriaComponente.ARMAZENAMENTO);

    private CalculadoraConsumo() {
    }

    public static int consumoTotalSistemaWatts(Montagem montagem) {
        int total = 0;
        for (ItemConsumo item : detalhar(montagem)) {
            total += item.getWatts();
        }
        return total;
    }

    public static int consumoComMargemWatts(Montagem montagem) {
        return (int) Math.ceil(consumoTotalSistemaWatts(montagem)
                * ParametrosCalculo.MARGEM_SEGURANCA_FONTE);
    }

    public static List<ItemConsumo> detalhar(Montagem montagem) {
        Objects.requireNonNull(montagem, "montagem");
        List<ItemConsumo> itens = new ArrayList<>();

        ComponentesDaMontagem.cpu(montagem).ifPresent(cpu -> itens.add(
                new ItemConsumo("Processador " + nome(cpu), cpu.getConsumoMaximoWatts())));
        ComponentesDaMontagem.placaVideo(montagem).ifPresent(gpu -> itens.add(
                new ItemConsumo("Placa de video " + nome(gpu), gpu.getTdpWatts())));

        boolean reservaNecessaria = false;
        for (CategoriaComponente categoria : AUXILIARES) {
            Optional<Componente> peca = montagem.obter(categoria);
            Integer consumo = peca.map(item -> consumoDe(item, categoria)).orElse(null);
            if (peca.isPresent() && consumo != null) {
                itens.add(new ItemConsumo(rotulo(categoria) + " " + nome(peca.get()), consumo));
            } else {
                reservaNecessaria = true;
            }
        }
        if (reservaNecessaria) {
            itens.add(new ItemConsumo("Reserva (fans/perifericos)",
                    ParametrosCalculo.CONSUMO_BASE_SISTEMA_WATTS));
        }
        return List.copyOf(itens);
    }

    private static String nome(Componente componente) {
        String fabricante = componente.getFabricante();
        if (fabricante == null || fabricante.isBlank()) {
            return componente.getModelo();
        }
        return fabricante + " " + componente.getModelo();
    }

    private static Integer consumoDe(Componente componente, CategoriaComponente categoria) {
        if (componente.getConsumoEstimadoWatts() != null) {
            return componente.getConsumoEstimadoWatts();
        }
        if (categoria == CategoriaComponente.ARMAZENAMENTO
                && componente instanceof Armazenamento armazenamento
                && armazenamento.getConsumoMedioWatts() != null) {
            return (int) Math.ceil(armazenamento.getConsumoMedioWatts());
        }
        return null;
    }

    private static String rotulo(CategoriaComponente categoria) {
        switch (categoria) {
            case PLACA_MAE:
                return "Placa-mae";
            case MEMORIA:
                return "Memoria";
            case ARMAZENAMENTO:
                return "Armazenamento";
            default:
                return categoria.getRotulo();
        }
    }

    public static final class ItemConsumo {

        private final String descricao;
        private final int watts;

        public ItemConsumo(String descricao, int watts) {
            this.descricao = Objects.requireNonNull(descricao, "descricao");
            this.watts = watts;
        }

        public String getDescricao() {
            return descricao;
        }

        public int getWatts() {
            return watts;
        }
    }
}
