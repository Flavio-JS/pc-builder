package pcbuilder.analise;

import pcbuilder.config.ParametrosCalculo;
import pcbuilder.modelo.PlacaMae;
import pcbuilder.modelo.Processador;

public final class CalculadoraVrm {

    private CalculadoraVrm() {
    }

    public static double correnteExigidaCPUAmperes(Processador cpu) {
        int consumo = cpu.getConsumoMaximoWatts();
        if (consumo <= 0) {
            return 0;
        }
        Double tensao = cpu.getTensaoMaximaVolts();
        double referencia = tensao == null || tensao <= 0
                ? ParametrosCalculo.TENSAO_REFERENCIA_CPU
                : tensao;
        return consumo / referencia;
    }

    public static int capacidadeVRMAmperes(PlacaMae placaMae) {
        return placaMae.getVrmFasesCPU() * placaMae.getVrmCorrentePorFaseA();
    }

    public static double percentualUsoVRM(Processador cpu, PlacaMae placaMae) {
        int capacidade = capacidadeVRMAmperes(placaMae);
        if (capacidade <= 0) {
            return 0;
        }
        return correnteExigidaCPUAmperes(cpu) * 100.0 / capacidade;
    }

    public static int limiteAlertaPercentual(PlacaMae placaMae) {
        return Boolean.FALSE.equals(placaMae.getVrmPossuiDissipador())
                ? ParametrosCalculo.LIMITE_ALERTA_USO_VRM_SEM_DISSIPADOR_PERCENTUAL
                : ParametrosCalculo.LIMITE_ALERTA_USO_VRM_PERCENTUAL;
    }
}
