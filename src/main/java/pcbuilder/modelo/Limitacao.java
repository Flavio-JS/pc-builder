package pcbuilder.modelo;

import java.util.Objects;

import pcbuilder.enums.SeveridadeLimitacao;

public final class Limitacao {

    private final String regraId;
    private final Componente componenteLimitante;
    private final Componente componenteAfetado;
    private final String campoComparado;
    private final String valorDoNovo;
    private final String valorSuportado;
    private final String consequencia;
    private final SeveridadeLimitacao severidade;
    private final Double percentualPerda;

    private Limitacao(Builder construtor) {
        this.regraId = Objects.requireNonNull(construtor.regraId, "regraId");
        this.componenteLimitante = Objects.requireNonNull(construtor.componenteLimitante,
                "componenteLimitante");
        this.componenteAfetado = Objects.requireNonNull(construtor.componenteAfetado,
                "componenteAfetado");
        this.campoComparado = construtor.campoComparado;
        this.valorDoNovo = construtor.valorDoNovo;
        this.valorSuportado = construtor.valorSuportado;
        this.consequencia = Objects.requireNonNull(construtor.consequencia, "consequencia");
        this.severidade = construtor.severidade == null
                ? SeveridadeLimitacao.AVISO
                : construtor.severidade;
        this.percentualPerda = construtor.percentualPerda;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getRegraId() {
        return regraId;
    }

    public Componente getComponenteLimitante() {
        return componenteLimitante;
    }

    public Componente getComponenteAfetado() {
        return componenteAfetado;
    }

    public String getCampoComparado() {
        return campoComparado;
    }

    public String getValorDoNovo() {
        return valorDoNovo;
    }

    public String getValorSuportado() {
        return valorSuportado;
    }

    public String getConsequencia() {
        return consequencia;
    }

    public SeveridadeLimitacao getSeveridade() {
        return severidade;
    }

    public Double getPercentualPerda() {
        return percentualPerda;
    }

    @Override
    public String toString() {
        return regraId + ": " + componenteLimitante + " limita " + componenteAfetado;
    }

    public static final class Builder {

        private String regraId;
        private Componente componenteLimitante;
        private Componente componenteAfetado;
        private String campoComparado;
        private String valorDoNovo;
        private String valorSuportado;
        private String consequencia;
        private SeveridadeLimitacao severidade;
        private Double percentualPerda;

        private Builder() {
        }

        public Builder regra(String valor) {
            this.regraId = valor;
            return this;
        }

        public Builder limitante(Componente valor) {
            this.componenteLimitante = valor;
            return this;
        }

        public Builder afetado(Componente valor) {
            this.componenteAfetado = valor;
            return this;
        }

        public Builder campo(String valor) {
            this.campoComparado = valor;
            return this;
        }

        public Builder valorDoNovo(String valor) {
            this.valorDoNovo = valor;
            return this;
        }

        public Builder valorSuportado(String valor) {
            this.valorSuportado = valor;
            return this;
        }

        public Builder consequencia(String valor) {
            this.consequencia = valor;
            return this;
        }

        public Builder severidade(SeveridadeLimitacao valor) {
            this.severidade = valor;
            return this;
        }

        public Builder percentualPerda(Double valor) {
            this.percentualPerda = valor;
            return this;
        }

        public Limitacao construir() {
            return new Limitacao(this);
        }
    }
}
