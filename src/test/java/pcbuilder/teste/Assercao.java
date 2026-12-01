package pcbuilder.teste;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class Assercao {

    private static int verificacoes;
    private static final List<String> falhas = new ArrayList<>();

    private Assercao() {
    }

    public static void iguais(String caso, Object esperado, Object obtido) {
        verificacoes++;
        if (!Objects.equals(esperado, obtido)) {
            falhas.add(caso + ": esperado <" + esperado + ">, obtido <" + obtido + ">");
        }
    }

    public static void verdadeiro(String caso, boolean condicao) {
        verificacoes++;
        if (!condicao) {
            falhas.add(caso + ": esperava verdadeiro");
        }
    }

    public static void falso(String caso, boolean condicao) {
        verificacoes++;
        if (condicao) {
            falhas.add(caso + ": esperava falso");
        }
    }

    public static int concluir() {
        System.out.println();
        if (falhas.isEmpty()) {
            System.out.println("OK: " + verificacoes + " verificacoes, 0 falha(s).");
            return 0;
        }
        System.out.println("FALHOU: " + falhas.size() + " problema(s) em " + verificacoes + " verificacoes:");
        for (String falha : falhas) {
            System.out.println("  - " + falha);
        }
        return falhas.size();
    }
}
