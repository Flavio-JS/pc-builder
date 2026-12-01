package pcbuilder;

import pcbuilder.cli.MenuPrincipal;
import pcbuilder.cli.Terminal;
import pcbuilder.enums.NivelProblema;
import pcbuilder.mock.CatalogoMock;
import pcbuilder.servico.ProblemaCadastro;
import pcbuilder.servico.ResultadoValidacao;

public final class Main {

    public static final int SAIDA_SUCESSO = 0;
    public static final int SAIDA_ERRO_USO = 1;
    public static final int SAIDA_BASE_INVALIDA = 2;

    private static final String OPCAO_VALIDAR_BASE = "--validar-base";
    private static final String OPCAO_EXPLICAR_FILTRO = "--explicar-filtro";
    private static final String OPCAO_DETALHAR_LIMITACOES = "--detalhar-limitacoes";
    private static final String USO =
            "Uso: java pcbuilder.Main [--validar-base] [--explicar-filtro]"
            + " [--detalhar-limitacoes]";

    private Main() {
    }

    public static void main(String[] args) {
        int codigo = executar(args);
        if (codigo != SAIDA_SUCESSO) {
            System.exit(codigo);
        }
    }

    public static int executar(String[] args) {
        boolean validarBase = false;
        boolean explicarFiltro = false;
        boolean detalharLimitacoes = false;
        if (args != null) {
            for (String argumento : args) {
                if (OPCAO_VALIDAR_BASE.equals(argumento)) {
                    validarBase = true;
                } else if (OPCAO_EXPLICAR_FILTRO.equals(argumento)) {
                    explicarFiltro = true;
                } else if (OPCAO_DETALHAR_LIMITACOES.equals(argumento)) {
                    detalharLimitacoes = true;
                } else {
                    System.err.println("Opcao desconhecida: " + argumento);
                    System.err.println(USO);
                    return SAIDA_ERRO_USO;
                }
            }
        }

        CatalogoMock catalogo = CatalogoMock.criar();
        ResultadoValidacao resultado = catalogo.getResultadoValidacao();
        System.out.println(resultado.resumo());

        if (validarBase) {
            imprimirProblemas(resultado);
            if (resultado.possuiErros()) {
                return SAIDA_BASE_INVALIDA;
            }
            System.out.println("Validacao concluida: nenhum registro descartado.");
            return SAIDA_SUCESSO;
        }

        if (resultado.possuiErros()) {
            imprimirProblemas(resultado);
            System.out.println("Base mockada invalida: " + resultado.getTotalErros()
                    + " problema(s) de nivel ERRO. Use --validar-base para o relatorio completo.");
            return SAIDA_BASE_INVALIDA;
        }

        Terminal terminal = new Terminal(detalharLimitacoes);
        return new MenuPrincipal(catalogo, terminal, explicarFiltro).executar();
    }

    private static void imprimirProblemas(ResultadoValidacao resultado) {
        for (NivelProblema nivel : NivelProblema.values()) {
            for (ProblemaCadastro problema : resultado.getProblemas(nivel)) {
                System.out.println(problema.formatar());
            }
        }
    }
}
