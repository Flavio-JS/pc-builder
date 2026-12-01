package pcbuilder.mock;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import pcbuilder.enums.CategoriaComponente;
import pcbuilder.modelo.Componente;
import pcbuilder.servico.ResultadoValidacao;
import pcbuilder.servico.ValidadorCadastro;

public final class CatalogoMock {

    private static CatalogoMock instancia;

    private final Map<CategoriaComponente, List<Componente>> componentesPorCategoria;
    private final ResultadoValidacao resultadoValidacao;

    private CatalogoMock(Map<CategoriaComponente, List<Componente>> componentesPorCategoria,
            ResultadoValidacao resultadoValidacao) {
        this.componentesPorCategoria = componentesPorCategoria;
        this.resultadoValidacao = resultadoValidacao;
    }

    public static synchronized CatalogoMock criar() {
        if (instancia == null) {
            instancia = carregar();
        }
        return instancia;
    }

    private static CatalogoMock carregar() {
        List<Componente> registros = LeitorBaseMock.carregar();
        ResultadoValidacao validacao = new ValidadorCadastro().validar(registros);

        Map<CategoriaComponente, List<Componente>> agrupado = new EnumMap<>(CategoriaComponente.class);
        for (CategoriaComponente categoria : CategoriaComponente.values()) {
            agrupado.put(categoria, new ArrayList<>());
        }
        for (Componente componente : validacao.getRegistrosValidos()) {
            List<Componente> lista = agrupado.get(componente.getCategoria());
            if (lista != null) {
                lista.add(componente);
            }
        }

        Map<CategoriaComponente, List<Componente>> imutavel = new EnumMap<>(CategoriaComponente.class);
        for (Map.Entry<CategoriaComponente, List<Componente>> entrada : agrupado.entrySet()) {
            entrada.getValue().sort(Componente.POR_PRECO);
            imutavel.put(entrada.getKey(), List.copyOf(entrada.getValue()));
        }
        return new CatalogoMock(imutavel, validacao);
    }

    public List<Componente> porCategoria(CategoriaComponente categoria) {
        List<Componente> lista = componentesPorCategoria.get(categoria);
        return lista == null ? List.of() : lista;
    }

    public List<Componente> todos() {
        return resultadoValidacao.getRegistrosValidos();
    }

    public int quantidadeTotal() {
        return todos().size();
    }

    public Map<CategoriaComponente, Integer> quantidadePorCategoria() {
        Map<CategoriaComponente, Integer> quantidades = new EnumMap<>(CategoriaComponente.class);
        for (Map.Entry<CategoriaComponente, List<Componente>> entrada : componentesPorCategoria.entrySet()) {
            quantidades.put(entrada.getKey(), entrada.getValue().size());
        }
        return quantidades;
    }

    public ResultadoValidacao getResultadoValidacao() {
        return resultadoValidacao;
    }
}
