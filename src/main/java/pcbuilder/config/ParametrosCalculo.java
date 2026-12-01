package pcbuilder.config;

import pcbuilder.enums.Resolucao;

public final class ParametrosCalculo {

    public static final double MARGEM_SEGURANCA_FONTE = 1.40;

    public static final int CONSUMO_BASE_SISTEMA_WATTS = 50;

    public static final double TENSAO_REFERENCIA_CPU = 1.25;

    public static final int LIMITE_ALERTA_USO_VRM_PERCENTUAL = 80;

    public static final int LIMITE_ALERTA_USO_VRM_SEM_DISSIPADOR_PERCENTUAL = 60;

    public static final int TOLERANCIA_DESEQUILIBRIO_CPU_GPU_PERCENTUAL = 15;

    public static final int FAIXA_EFICIENCIA_FONTE_MIN_PERCENTUAL = 40;
    public static final int FAIXA_EFICIENCIA_FONTE_MAX_PERCENTUAL = 60;

    private ParametrosCalculo() {
    }

    public static int margemSegurancaPercentual() {
        return (int) Math.round((MARGEM_SEGURANCA_FONTE - 1.0) * 100);
    }

    public static double bandaPciePorPistaGBs(int geracao) {
        switch (geracao) {
            case 1:
                return 0.25;
            case 2:
                return 0.5;
            case 3:
                return 0.985;
            case 4:
                return 1.969;
            case 5:
                return 3.938;
            case 6:
                return 7.563;
            default:
                return 0.0;
        }
    }

    public static int vramMinimaGB(Resolucao resolucao) {
        if (resolucao == null) {
            return 0;
        }
        switch (resolucao) {
            case FHD_1080P:
                return 8;
            case QHD_1440P:
                return 12;
            case UHD_4K:
                return 16;
            default:
                return 0;
        }
    }

    public static int toleranciaDesequilibrioCpuGpuPercentual(Resolucao resolucao) {
        if (resolucao == null) {
            return TOLERANCIA_DESEQUILIBRIO_CPU_GPU_PERCENTUAL;
        }
        switch (resolucao) {
            case FHD_1080P:
                return 10;
            case QHD_1440P:
                return 15;
            case UHD_4K:
                return 20;
            default:
                return TOLERANCIA_DESEQUILIBRIO_CPU_GPU_PERCENTUAL;
        }
    }
}
