package pcbuilder.cli;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.io.Reader;
import java.util.Locale;
import java.util.Optional;

public final class Terminal {

    private static final String RESPOSTA_SIM = "S";
    private static final String RESPOSTA_NAO = "N";

    private final BufferedReader entrada;
    private final PrintStream saida;
    private final boolean detalharLimitacoes;

    public Terminal() {
        this(new InputStreamReader(System.in));
    }

    public Terminal(boolean detalharLimitacoes) {
        this(new InputStreamReader(System.in), System.out, detalharLimitacoes);
    }

    public Terminal(Reader entrada) {
        this(entrada, System.out);
    }

    public Terminal(Reader entrada, PrintStream saida) {
        this(entrada, saida, false);
    }

    public Terminal(Reader entrada, PrintStream saida, boolean detalharLimitacoes) {
        this.entrada = new BufferedReader(entrada);
        this.saida = saida;
        this.detalharLimitacoes = detalharLimitacoes;
    }

    public boolean isDetalharLimitacoes() {
        return detalharLimitacoes;
    }

    public void imprimir(String texto) {
        saida.print(texto);
        saida.flush();
    }

    public void linha(String texto) {
        saida.println(texto);
        saida.flush();
    }

    public void linhaEmBranco() {
        linha("");
    }

    public void limparTela() {
        if (saida != System.out || System.console() == null) {
            return;
        }
        try {
            ProcessBuilder limpeza = System.getProperty("os.name", "")
                    .toLowerCase(Locale.ROOT).contains("win")
                            ? new ProcessBuilder("cmd", "/c", "cls")
                            : new ProcessBuilder("clear");
            limpeza.inheritIO().start().waitFor();
        } catch (IOException causa) {
            saida.print("\u001b[2J\u001b[H");
            saida.flush();
        } catch (InterruptedException causa) {
            Thread.currentThread().interrupt();
        }
    }

    public Optional<String> perguntar(String pergunta) {
        imprimir(pergunta + " ");
        return lerLinha();
    }

    public Optional<String> lerLinha() {
        try {
            String linha = entrada.readLine();
            return linha == null ? Optional.empty() : Optional.of(linha.trim());
        } catch (IOException causa) {
            throw new IllegalStateException("Falha ao ler a entrada do teclado.", causa);
        }
    }

    public boolean confirmar(String pergunta) {
        while (true) {
            Optional<String> resposta = perguntar(pergunta + " (S/N)");
            if (resposta.isEmpty()) {
                return false;
            }
            String valor = resposta.get();
            if (RESPOSTA_SIM.equalsIgnoreCase(valor)) {
                return true;
            }
            if (RESPOSTA_NAO.equalsIgnoreCase(valor)) {
                return false;
            }
            linha("Digite S para sim ou N para nao.");
        }
    }
}
