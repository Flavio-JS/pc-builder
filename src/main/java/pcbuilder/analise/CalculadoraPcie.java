package pcbuilder.analise;

import pcbuilder.config.ParametrosCalculo;

public final class CalculadoraPcie {

    private CalculadoraPcie() {
    }

    public static double bandaGBs(int geracao, int pistas) {
        return ParametrosCalculo.bandaPciePorPistaGBs(geracao) * Math.max(0, pistas);
    }

    public static double bandaEfetivaGBs(int geracaoGpu, int pistasGpu, int geracaoSlot,
            int pistasSlot) {
        int pistasEfetivas = pistasEfetivas(pistasGpu, pistasSlot);
        return bandaGBs(Math.min(geracaoGpu, geracaoSlot), pistasEfetivas);
    }

    public static int pistasEfetivas(int pistasPeca, int pistasSlot) {
        if (pistasSlot <= 0) {
            return Math.max(0, pistasPeca);
        }
        return Math.min(Math.max(0, pistasPeca), pistasSlot);
    }

    public static int tetoSlotM2MBs(int geracao, int pistas) {
        double banda = bandaGBs(geracao, pistas);
        if (banda <= 0) {
            return 0;
        }
        return (int) Math.round(banda * 1000);
    }

    public static double perdaPercentual(double bandaNominal, double bandaEfetiva) {
        if (bandaNominal <= 0) {
            return 0;
        }
        double perda = (1 - bandaEfetiva / bandaNominal) * 100;
        return Math.max(0, Math.min(100, perda));
    }

    public static String descricao(int geracao, int pistas) {
        return "PCIe " + geracao + ".0 x" + pistas;
    }
}
