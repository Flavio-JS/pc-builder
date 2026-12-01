package pcbuilder.analise.filtro;

import java.util.Optional;

import pcbuilder.analise.ComponentesDaMontagem;
import pcbuilder.enums.CategoriaComponente;
import pcbuilder.modelo.Componente;
import pcbuilder.modelo.Memoria;
import pcbuilder.modelo.Montagem;
import pcbuilder.modelo.PlacaMae;
import pcbuilder.modelo.Processador;

public final class FiltroMemoriaECC implements RegraFiltro {

    @Override
    public CategoriaComponente categoriaAfetada() {
        return CategoriaComponente.MEMORIA;
    }

    @Override
    public Optional<String> motivoIncompatibilidade(Montagem atual, Componente candidato) {
        if (!(candidato instanceof Memoria memoria) || !memoria.isPossuiECC()) {
            return Optional.empty();
        }
        Optional<PlacaMae> placaMae = ComponentesDaMontagem.placaMae(atual);
        if (placaMae.isPresent() && !placaMae.get().isSuportaECC()) {
            return Optional.of("memoria ECC x placa-mae sem suporte a ECC");
        }
        Optional<Processador> cpu = ComponentesDaMontagem.cpu(atual);
        if (cpu.isPresent() && !cpu.get().isSuportaECC()) {
            return Optional.of("memoria ECC x processador sem suporte a ECC");
        }
        return Optional.empty();
    }
}
