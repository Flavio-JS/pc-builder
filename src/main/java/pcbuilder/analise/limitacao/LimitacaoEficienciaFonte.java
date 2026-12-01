package pcbuilder.analise.limitacao;

import java.util.List;
import java.util.Optional;

import pcbuilder.analise.CalculadoraFonte;
import pcbuilder.analise.ComponentesDaMontagem;
import pcbuilder.config.ParametrosCalculo;
import pcbuilder.enums.SeveridadeLimitacao;
import pcbuilder.modelo.Componente;
import pcbuilder.modelo.Fonte;
import pcbuilder.modelo.Limitacao;
import pcbuilder.modelo.Montagem;

public final class LimitacaoEficienciaFonte implements RegraLimitacao {

    @Override
    public String id() {
        return "L09";
    }

    @Override
    public List<Limitacao> avaliar(Montagem montagem, Componente candidato) {
        Optional<Fonte> fonteOpt = ComponentesDaMontagem.fonte(montagem);
        if (fonteOpt.isEmpty() || fonteOpt.get().getPotenciaTotalWatts() <= 0) {
            return List.of();
        }
        Fonte fonte = fonteOpt.get();
        double carga = CalculadoraFonte.percentualCarga(montagem, fonte);
        if (CalculadoraFonte.dentroDaFaixaEficiente(carga)) {
            return List.of();
        }
        String faixa = ParametrosCalculo.FAIXA_EFICIENCIA_FONTE_MIN_PERCENTUAL + "-"
                + ParametrosCalculo.FAIXA_EFICIENCIA_FONTE_MAX_PERCENTUAL + "%";
        return List.of(Limitacao.builder()
                .regra(id())
                .limitante(fonte)
                .afetado(fonte)
                .campo("percentualCargaFonte")
                .valorDoNovo(TextosLimitacao.percentualExato(carga))
                .valorSuportado(faixa)
                .consequencia(TextosLimitacao.eficienciaFonte(fonte, carga))
                .severidade(SeveridadeLimitacao.AVISO)
                .construir());
    }
}
