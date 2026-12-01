package pcbuilder.analise.filtro;

import java.util.Optional;

import pcbuilder.analise.ComponentesDaMontagem;
import pcbuilder.enums.CategoriaComponente;
import pcbuilder.enums.Soquete;
import pcbuilder.modelo.Componente;
import pcbuilder.modelo.Montagem;
import pcbuilder.modelo.PlacaMae;
import pcbuilder.modelo.Processador;

public final class FiltroSoquete implements RegraFiltro {

    @Override
    public CategoriaComponente categoriaAfetada() {
        return CategoriaComponente.PLACA_MAE;
    }

    @Override
    public Optional<String> motivoIncompatibilidade(Montagem atual, Componente candidato) {
        if (!(candidato instanceof PlacaMae placaMae)) {
            return Optional.empty();
        }
        Optional<Processador> cpu = ComponentesDaMontagem.cpu(atual);
        if (cpu.isEmpty()) {
            return Optional.empty();
        }
        Soquete soqueteCpu = cpu.get().getSoquete();
        Soquete soquetePlaca = placaMae.getSoqueteCPU();
        if (soqueteCpu == null || soquetePlaca == null || soqueteCpu == soquetePlaca) {
            return Optional.empty();
        }
        return Optional.of("soquete " + soquetePlaca + " x processador " + soqueteCpu);
    }
}
