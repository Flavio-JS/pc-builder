package pcbuilder.analise.filtro;

import java.util.Optional;

import pcbuilder.analise.ComponentesDaMontagem;
import pcbuilder.enums.CategoriaComponente;
import pcbuilder.modelo.Componente;
import pcbuilder.modelo.Montagem;
import pcbuilder.modelo.PlacaMae;
import pcbuilder.modelo.PlacaVideo;

public final class FiltroSlotPcie implements RegraFiltro {

    @Override
    public CategoriaComponente categoriaAfetada() {
        return CategoriaComponente.PLACA_VIDEO;
    }

    @Override
    public Optional<String> motivoIncompatibilidade(Montagem atual, Componente candidato) {
        if (!(candidato instanceof PlacaVideo placaVideo)) {
            return Optional.empty();
        }
        Optional<PlacaMae> placaMae = ComponentesDaMontagem.placaMae(atual);
        if (placaMae.isEmpty()) {
            return Optional.empty();
        }
        if (placaMae.get().getQuantidadeSlotsPCIe16() <= 0) {
            return Optional.of("placa-mae sem slot x16 livre");
        }
        int pistasSlot = placaMae.get().getPistasSlotPCIe16();
        if (pistasSlot > 0 && placaVideo.getPistasPCIe() > pistasSlot) {
            return Optional.of("placa de video com " + placaVideo.getPistasPCIe()
                    + " pistas x slot x" + pistasSlot);
        }
        return Optional.empty();
    }
}
