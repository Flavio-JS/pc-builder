package pcbuilder.analise.limitacao;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import pcbuilder.modelo.Componente;
import pcbuilder.modelo.Limitacao;
import pcbuilder.modelo.Montagem;

public final class AvaliadorLimitacoes {

    private static final List<RegraLimitacao> REGRAS_PADRAO = List.of(
            new LimitacaoBios(),
            new LimitacaoExpo(),
            new LimitacaoVrm(),
            new LimitacaoMemoria(),
            new LimitacaoPcieGpu(),
            new LimitacaoTransienteFonte(),
            new LimitacaoVram(),
            new LimitacaoEficienciaFonte(),
            new LimitacaoVelocidadeArmazenamento(),
            new LimitacaoMidiaLenta(),
            new LimitacaoPistasPcie(),
            new LimitacaoGargaloCpuGpu());

    private final List<RegraLimitacao> regras;

    public AvaliadorLimitacoes() {
        this(REGRAS_PADRAO);
    }

    public AvaliadorLimitacoes(List<RegraLimitacao> regras) {
        this.regras = List.copyOf(regras);
    }

    public List<Limitacao> avaliar(Montagem atual, Componente candidato) {
        Objects.requireNonNull(atual, "atual");
        Objects.requireNonNull(candidato, "candidato");
        Montagem comCandidato = comCandidato(atual, candidato);
        List<Limitacao> limitacoes = new ArrayList<>();
        for (RegraLimitacao regra : regras) {
            limitacoes.addAll(regra.avaliar(comCandidato, candidato));
        }
        return List.copyOf(limitacoes);
    }

    public Map<Componente, List<Limitacao>> avaliarLista(Montagem atual,
            List<? extends Componente> candidatos) {
        Objects.requireNonNull(candidatos, "candidatos");
        Map<Componente, List<Limitacao>> porComponente = new LinkedHashMap<>();
        for (Componente candidato : candidatos) {
            List<Limitacao> limitacoes = avaliar(atual, candidato);
            if (!limitacoes.isEmpty()) {
                porComponente.put(candidato, limitacoes);
            }
        }
        return porComponente;
    }

    public List<String> pendencias(Montagem atual, Componente candidato) {
        Objects.requireNonNull(atual, "atual");
        Objects.requireNonNull(candidato, "candidato");
        Montagem comCandidato = comCandidato(atual, candidato);
        List<String> pendencias = new ArrayList<>();
        for (RegraLimitacao regra : regras) {
            pendencias.addAll(regra.dadosAusentes(comCandidato, candidato));
        }
        return List.copyOf(pendencias);
    }

    private static Montagem comCandidato(Montagem atual, Componente candidato) {
        Montagem copia = new Montagem();
        for (Componente peca : atual.pecas().values()) {
            copia.adicionar(peca);
        }
        copia.adicionar(candidato);
        return copia;
    }
}
