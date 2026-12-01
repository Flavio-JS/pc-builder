package pcbuilder.relatorio;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import pcbuilder.config.OrdemEtapas;
import pcbuilder.enums.CategoriaComponente;
import pcbuilder.modelo.Componente;
import pcbuilder.modelo.Limitacao;
import pcbuilder.modelo.Montagem;
import pcbuilder.servico.ValidadorMontagem;

public final class ResumoMontagem {

    public static final String NAO_SELECIONADO = "(nao selecionado)";

    private final Montagem montagem;
    private final List<LinhaResumo> linhas;
    private final BigDecimal total;
    private final boolean pecaSemPreco;
    private final List<Limitacao> avisos;
    private final List<CategoriaComponente> pendencias;

    public ResumoMontagem(Montagem montagem) {
        this.montagem = Objects.requireNonNull(montagem, "montagem");
        List<LinhaResumo> construidas = new ArrayList<>();
        boolean semPreco = false;
        for (int etapa = 1; etapa <= OrdemEtapas.TOTAL_ETAPAS; etapa++) {
            CategoriaComponente categoria = OrdemEtapas.categoria(etapa);
            Componente componente = montagem.obter(categoria).orElse(null);
            if (componente != null && componente.getPrecoMedioBRL() == null) {
                semPreco = true;
            }
            construidas.add(new LinhaResumo(etapa, categoria, componente));
        }
        this.linhas = List.copyOf(construidas);
        this.total = montagem.custoTotal();
        this.pecaSemPreco = semPreco;
        this.avisos = montagem.getLimitacoes();
        this.pendencias = ValidadorMontagem.pendencias(montagem);
    }

    public List<LinhaResumo> getLinhas() {
        return linhas;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public boolean possuiPecaSemPreco() {
        return pecaSemPreco;
    }

    public List<Limitacao> getAvisos() {
        return avisos;
    }

    public boolean completa() {
        return pendencias.isEmpty();
    }

    public List<CategoriaComponente> getPendencias() {
        return pendencias;
    }

    public String descricaoPendencias() {
        return ValidadorMontagem.descricaoPendencias(montagem);
    }

    public static final class LinhaResumo {

        private final int etapa;
        private final CategoriaComponente categoria;
        private final Componente componente;

        LinhaResumo(int etapa, CategoriaComponente categoria, Componente componente) {
            this.etapa = etapa;
            this.categoria = categoria;
            this.componente = componente;
        }

        public int getEtapa() {
            return etapa;
        }

        public CategoriaComponente getCategoria() {
            return categoria;
        }

        public boolean isSelecionada() {
            return componente != null;
        }

        public String getPeca() {
            return componente == null ? NAO_SELECIONADO : FormatadorComponente.nome(componente);
        }

        public BigDecimal getPreco() {
            return componente == null ? null : componente.getPrecoMedioBRL();
        }

        public String getPrecoFormatado() {
            return FormatadorMoeda.numero(getPreco());
        }
    }
}
