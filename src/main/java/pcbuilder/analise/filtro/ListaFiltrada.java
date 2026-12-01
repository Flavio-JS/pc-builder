package pcbuilder.analise.filtro;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import pcbuilder.enums.CategoriaComponente;
import pcbuilder.modelo.Componente;

public final class ListaFiltrada {

    private final CategoriaComponente categoria;
    private final List<Componente> compativeis;
    private final List<ItemOculto> ocultos;
    private final int totalOriginal;

    public ListaFiltrada(CategoriaComponente categoria, List<Componente> compativeis,
            List<ItemOculto> ocultos) {
        this(categoria, compativeis, ocultos,
                Objects.requireNonNull(compativeis, "compativeis").size()
                        + Objects.requireNonNull(ocultos, "ocultos").size());
    }

    public ListaFiltrada(CategoriaComponente categoria, List<Componente> compativeis,
            List<ItemOculto> ocultos, int totalOriginal) {
        this.categoria = Objects.requireNonNull(categoria, "categoria");
        this.compativeis = List.copyOf(compativeis);
        this.ocultos = List.copyOf(ocultos);
        this.totalOriginal = totalOriginal;
    }

    public CategoriaComponente getCategoria() {
        return categoria;
    }

    public List<Componente> getCompativeis() {
        return compativeis;
    }

    public List<ItemOculto> getOcultos() {
        return ocultos;
    }

    public int getTotalOriginal() {
        return totalOriginal;
    }

    public int quantidadeOcultos() {
        return ocultos.size();
    }

    public boolean estaVazia() {
        return compativeis.isEmpty();
    }

    public Optional<String> motivoPredominante() {
        Map<String, Integer> contagem = new LinkedHashMap<>();
        for (ItemOculto oculto : ocultos) {
            contagem.merge(oculto.getMotivo(), 1, Integer::sum);
        }
        String predominante = null;
        int maiorContagem = 0;
        for (Map.Entry<String, Integer> entrada : contagem.entrySet()) {
            if (entrada.getValue() > maiorContagem) {
                maiorContagem = entrada.getValue();
                predominante = entrada.getKey();
            }
        }
        return Optional.ofNullable(predominante);
    }
}
