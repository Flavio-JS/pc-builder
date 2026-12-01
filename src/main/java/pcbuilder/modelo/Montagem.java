package pcbuilder.modelo;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import pcbuilder.enums.CategoriaComponente;

public final class Montagem {

    private final Map<CategoriaComponente, Componente> pecas =
            new EnumMap<>(CategoriaComponente.class);
    private final List<Limitacao> limitacoes = new ArrayList<>();

    public void adicionar(Componente componente) {
        Objects.requireNonNull(componente, "componente");
        pecas.put(componente.getCategoria(), componente);
    }

    public Optional<Componente> obter(CategoriaComponente categoria) {
        return Optional.ofNullable(pecas.get(categoria));
    }

    public boolean estaVazia() {
        return pecas.isEmpty();
    }

    public int quantidadePecas() {
        return pecas.size();
    }

    public Map<CategoriaComponente, Componente> pecas() {
        Map<CategoriaComponente, Componente> copia = new EnumMap<>(CategoriaComponente.class);
        copia.putAll(pecas);
        return Collections.unmodifiableMap(copia);
    }

    public BigDecimal custoTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (Componente componente : pecas.values()) {
            if (componente.getPrecoMedioBRL() != null) {
                total = total.add(componente.getPrecoMedioBRL());
            }
        }
        return total;
    }

    public Optional<Componente> remover(CategoriaComponente categoria) {
        Objects.requireNonNull(categoria, "categoria");
        Componente removida = pecas.remove(categoria);
        limparLimitacoesDe(categoria);
        return Optional.ofNullable(removida);
    }

    public Montagem copia() {
        Montagem copia = new Montagem();
        copia.pecas.putAll(pecas);
        copia.limitacoes.addAll(limitacoes);
        return copia;
    }

    public void restaurar(Montagem copia) {
        Objects.requireNonNull(copia, "copia");
        pecas.clear();
        pecas.putAll(copia.pecas);
        limitacoes.clear();
        limitacoes.addAll(copia.limitacoes);
    }

    public void registrarLimitacoes(Collection<Limitacao> novas) {
        Objects.requireNonNull(novas, "novas");
        limitacoes.addAll(novas);
    }

    public List<Limitacao> getLimitacoes() {
        return List.copyOf(limitacoes);
    }

    public void limparLimitacoesDe(CategoriaComponente categoria) {
        Objects.requireNonNull(categoria, "categoria");
        limitacoes.removeIf(limitacao ->
                limitacao.getComponenteLimitante().getCategoria() == categoria
                        || limitacao.getComponenteAfetado().getCategoria() == categoria);
    }

    public void limparLimitacoes() {
        limitacoes.clear();
    }

    public void limpar() {
        pecas.clear();
        limitacoes.clear();
    }
}
