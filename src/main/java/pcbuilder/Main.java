package pcbuilder;

import pcbuilder.cli.MenuPrincipal;
import pcbuilder.cli.Terminal;
import pcbuilder.enums.NivelProblema;
import pcbuilder.mock.CatalogoMock;
import pcbuilder.servico.ProblemaCadastro;
import pcbuilder.servico.ResultadoValidacao;

public final class Main {

    public static final int SAIDA_SUCESSO = 0;
    public static final int SAIDA_BASE_INVALIDA = 2;

    private Main() {
    }

    public static void main(String[] args) {
        int codigo = executar();
        if (codigo != SAIDA_SUCESSO) {
            System.exit(codigo);
        }
    }

    public static int executar() {
        CatalogoMock catalogo = CatalogoMock.criar();
        ResultadoValidacao resultado = catalogo.getResultadoValidacao();
        System.out.println(resultado.resumo());

        if (resultado.possuiErros()) {
            imprimirProblemas(resultado);
            System.out.println("Base mockada invalida: " + resultado.getTotalErros()
                    + " problema(s) de nivel ERRO.");
            return SAIDA_BASE_INVALIDA;
        }

        Terminal terminal = new Terminal();
        return new MenuPrincipal(catalogo, terminal).executar();
    }

    private static void imprimirProblemas(ResultadoValidacao resultado) {
        for (NivelProblema nivel : NivelProblema.values()) {
            for (ProblemaCadastro problema : resultado.getProblemas(nivel)) {
                System.out.println(problema.formatar());
            }
        }
    }
}
