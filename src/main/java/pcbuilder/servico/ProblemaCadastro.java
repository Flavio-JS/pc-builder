package pcbuilder.servico;

import java.util.Objects;

import pcbuilder.enums.NivelProblema;

public final class ProblemaCadastro {

    private final int verificacao;
    private final NivelProblema nivel;
    private final String idComponente;
    private final String campo;
    private final String descricao;

    public ProblemaCadastro(int verificacao, NivelProblema nivel, String idComponente, String campo, String descricao) {
        this.verificacao = verificacao;
        this.nivel = Objects.requireNonNull(nivel, "nivel");
        this.idComponente = idComponente;
        this.campo = campo;
        this.descricao = Objects.requireNonNull(descricao, "descricao");
    }

    public int getVerificacao() {
        return verificacao;
    }

    public NivelProblema getNivel() {
        return nivel;
    }

    public String getIdComponente() {
        return idComponente;
    }

    public String getCampo() {
        return campo;
    }

    public String getDescricao() {
        return descricao;
    }

    public boolean isErro() {
        return nivel == NivelProblema.ERRO;
    }

    public String formatar() {
        return "[" + nivel + "] (" + verificacao + ") " + idComponente + " | " + campo + ": " + descricao;
    }

    @Override
    public String toString() {
        return formatar();
    }
}
