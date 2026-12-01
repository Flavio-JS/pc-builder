package pcbuilder.analise;

import pcbuilder.config.ParametrosCalculo;
import pcbuilder.modelo.PlacaVideo;
import pcbuilder.modelo.Processador;

public final class RegraGargaloCpuGpu {

    private RegraGargaloCpuGpu() {
    }

    public static double desequilibrioPercentual(Processador cpu, PlacaVideo gpu) {
        int indiceGpu = gpu.getIndiceDesempenhoGPU();
        if (indiceGpu <= 0) {
            return 0;
        }
        int indiceCpu = cpu.getIndiceDesempenhoSingleThread();
        return (indiceCpu - indiceGpu) * 100.0 / indiceGpu;
    }

    public static int toleranciaPercentual(PlacaVideo gpu) {
        return ParametrosCalculo.toleranciaDesequilibrioCpuGpuPercentual(gpu.getResolucaoAlvo());
    }

    public static boolean haGargaloDeCpu(Processador cpu, PlacaVideo gpu) {
        return desequilibrioPercentual(cpu, gpu) < -toleranciaPercentual(gpu);
    }
}
