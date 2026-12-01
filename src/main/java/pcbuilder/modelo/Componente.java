package pcbuilder.modelo;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

import pcbuilder.enums.CategoriaComponente;

public abstract class Componente {

    public static final Comparator<Componente> POR_PRECO = Comparator.comparing(
            Componente::getPrecoMedioBRL,
            Comparator.nullsLast(Comparator.naturalOrder()));

    private final String id;
    private final String modelo;
    private final String fabricante;
    private final CategoriaComponente categoria;
    private final Integer consumoEstimadoWatts;
    private final BigDecimal precoMedioBRL;
    private final Integer garantiaMeses;
    private final Integer anoLancamento;
    private final String observacoes;

    protected Componente(Builder<?> construtor) {
        this.id = construtor.id;
        this.modelo = construtor.modelo;
        this.fabricante = construtor.fabricante;
        this.categoria = construtor.categoria;
        this.consumoEstimadoWatts = construtor.consumoEstimadoWatts;
        this.precoMedioBRL = construtor.precoMedioBRL;
        this.garantiaMeses = construtor.garantiaMeses;
        this.anoLancamento = construtor.anoLancamento;
        this.observacoes = construtor.observacoes;
    }

    public String getId() {
        return id;
    }

    public String getModelo() {
        return modelo;
    }

    public String getFabricante() {
        return fabricante;
    }

    public CategoriaComponente getCategoria() {
        return categoria;
    }

    public Integer getConsumoEstimadoWatts() {
        return consumoEstimadoWatts;
    }

    public BigDecimal getPrecoMedioBRL() {
        return precoMedioBRL;
    }

    public Integer getGarantiaMeses() {
        return garantiaMeses;
    }

    public Integer getAnoLancamento() {
        return anoLancamento;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public final Map<String, Object> campos() {
        Map<String, Object> campos = new LinkedHashMap<>();
        campos.put("id", id);
        campos.put("modelo", modelo);
        campos.put("fabricante", fabricante);
        campos.put("categoria", categoria);
        campos.put("consumoEstimadoWatts", consumoEstimadoWatts);
        campos.put("precoMedioBRL", precoMedioBRL);
        campos.put("garantiaMeses", garantiaMeses);
        campos.put("anoLancamento", anoLancamento);
        campos.put("observacoes", observacoes);
        campos.putAll(camposEspecificos());
        return campos;
    }

    protected abstract Map<String, Object> camposEspecificos();

    @Override
    public boolean equals(Object outro) {
        if (this == outro) {
            return true;
        }
        if (!(outro instanceof Componente componente)) {
            return false;
        }
        return Objects.equals(id, componente.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return modelo + " (" + fabricante + ")";
    }

    public abstract static class Builder<T extends Builder<T>> {

        private String id;
        private String modelo;
        private String fabricante;
        protected CategoriaComponente categoria;
        private Integer consumoEstimadoWatts;
        private BigDecimal precoMedioBRL;
        private Integer garantiaMeses;
        private Integer anoLancamento;
        private String observacoes;

        protected abstract T eu();

        public T id(String valor) {
            this.id = valor;
            return eu();
        }

        public T modelo(String valor) {
            this.modelo = valor;
            return eu();
        }

        public T fabricante(String valor) {
            this.fabricante = valor;
            return eu();
        }

        public T consumoEstimadoWatts(Integer valor) {
            this.consumoEstimadoWatts = valor;
            return eu();
        }

        public T precoMedioBRL(BigDecimal valor) {
            this.precoMedioBRL = valor;
            return eu();
        }

        public T precoMedioBRL(String valor) {
            this.precoMedioBRL = valor == null ? null : new BigDecimal(valor);
            return eu();
        }

        public T garantiaMeses(Integer valor) {
            this.garantiaMeses = valor;
            return eu();
        }

        public T anoLancamento(Integer valor) {
            this.anoLancamento = valor;
            return eu();
        }

        public T observacoes(String valor) {
            this.observacoes = valor;
            return eu();
        }

        public abstract Componente construir();
    }
}
