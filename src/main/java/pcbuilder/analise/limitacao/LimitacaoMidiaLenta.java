package pcbuilder.analise.limitacao;

import java.util.List;

import pcbuilder.enums.InterfaceArmazenamento;
import pcbuilder.enums.SeveridadeLimitacao;
import pcbuilder.enums.TipoMidia;
import pcbuilder.modelo.Armazenamento;
import pcbuilder.modelo.Componente;
import pcbuilder.modelo.Limitacao;
import pcbuilder.modelo.Montagem;

public final class LimitacaoMidiaLenta implements RegraLimitacao {

    @Override
    public String id() {
        return "L10";
    }

    @Override
    public List<Limitacao> avaliar(Montagem montagem, Componente candidato) {
        if (!(candidato instanceof Armazenamento armazenamento)) {
            return List.of();
        }
        boolean hdd = armazenamento.getTipoMidia() == TipoMidia.HDD;
        boolean sata = armazenamento.getInterfaceArmazenamento() == InterfaceArmazenamento.SATA;
        if (!hdd && !sata) {
            return List.of();
        }
        return List.of(Limitacao.builder()
                .regra(id())
                .limitante(armazenamento)
                .afetado(armazenamento)
                .campo("tipoMidia")
                .valorDoNovo(descricao(armazenamento))
                .valorSuportado("SSD NVMe")
                .consequencia(TextosLimitacao.midiaLenta(armazenamento))
                .severidade(SeveridadeLimitacao.AVISO)
                .construir());
    }

    private static String descricao(Armazenamento armazenamento) {
        String tipo = armazenamento.getTipoMidia() == TipoMidia.HDD ? "HD" : "SSD";
        String conexao = armazenamento.getInterfaceArmazenamento()
                == InterfaceArmazenamento.NVME ? "NVMe" : "SATA";
        return tipo + " " + conexao;
    }
}
