package pcbuilder.analise;

import pcbuilder.config.ParametrosCalculo;
import pcbuilder.modelo.Fonte;
import pcbuilder.modelo.Montagem;
import pcbuilder.modelo.PlacaVideo;

public final class CalculadoraFonte {

    private CalculadoraFonte() {
    }

    public static double percentualCarga(Montagem montagem, Fonte fonte) {
        if (fonte.getPotenciaTotalWatts() <= 0) {
            return 0;
        }
        return CalculadoraConsumo.consumoTotalSistemaWatts(montagem) * 100.0
                / fonte.getPotenciaTotalWatts();
    }

    public static boolean dentroDaFaixaEficiente(double percentualCarga) {
        return percentualCarga >= ParametrosCalculo.FAIXA_EFICIENCIA_FONTE_MIN_PERCENTUAL
                && percentualCarga <= ParametrosCalculo.FAIXA_EFICIENCIA_FONTE_MAX_PERCENTUAL;
    }

    public static boolean picoAcimaDoTrilho(PlacaVideo gpu, Fonte fonte) {
        Integer pico = gpu.getPicoTransienteWatts();
        int trilho = fonte.getPotenciaTrilho12VWatts();
        return pico != null && trilho > 0 && pico > trilho;
    }
}
