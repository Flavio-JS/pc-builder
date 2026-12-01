package pcbuilder.servico;

import java.util.Objects;

import pcbuilder.config.OrdemEtapas;
import pcbuilder.enums.CategoriaComponente;
import pcbuilder.modelo.Componente;
import pcbuilder.modelo.Montagem;

public final class MontagemGuiada {

    private static final int APOS_ULTIMA_ETAPA = OrdemEtapas.TOTAL_ETAPAS + 1;

    private final Montagem montagem;
    private int etapaAtual = 1;

    public MontagemGuiada() {
        this(new Montagem());
    }

    public MontagemGuiada(Montagem montagem) {
        this.montagem = Objects.requireNonNull(montagem, "montagem");
    }

    public Montagem getMontagem() {
        return montagem;
    }

    public int etapaAtual() {
        return etapaAtual;
    }

    public CategoriaComponente categoriaAtual() {
        if (concluir()) {
            throw new IllegalStateException("A montagem ja passou da ultima etapa.");
        }
        return OrdemEtapas.categoria(etapaAtual);
    }

    public int totalEtapas() {
        return OrdemEtapas.TOTAL_ETAPAS;
    }

    public boolean concluir() {
        return etapaAtual >= APOS_ULTIMA_ETAPA;
    }

    public int proximaEtapa() {
        if (!concluir()) {
            etapaAtual++;
        }
        return etapaAtual;
    }

    public int etapaAnterior() {
        if (etapaAtual > 1) {
            etapaAtual--;
        }
        return etapaAtual;
    }

    public int reabrirEtapa(int etapa) {
        if (etapa < 1 || etapa > OrdemEtapas.TOTAL_ETAPAS) {
            throw new IllegalArgumentException("Etapa fora do fluxo guiado: " + etapa);
        }
        this.etapaAtual = etapa;
        return etapaAtual;
    }

    public void substituir(CategoriaComponente categoria, Componente componente) {
        Objects.requireNonNull(categoria, "categoria");
        Objects.requireNonNull(componente, "componente");
        if (componente.getCategoria() != categoria) {
            throw new IllegalArgumentException("Peca " + componente.getCategoria()
                    + " nao substitui a categoria " + categoria);
        }
        montagem.adicionar(componente);
    }

    public boolean etapaConcluida(int etapa) {
        return etapa >= 1 && etapa < etapaAtual;
    }
}
