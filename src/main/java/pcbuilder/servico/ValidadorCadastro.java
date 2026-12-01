package pcbuilder.servico;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import pcbuilder.enums.CategoriaComponente;
import pcbuilder.enums.Certificado80Plus;
import pcbuilder.enums.Chipset;
import pcbuilder.enums.FabricanteChip;
import pcbuilder.enums.FormatoArmazenamento;
import pcbuilder.enums.FormatoPlacaMae;
import pcbuilder.enums.InterfaceArmazenamento;
import pcbuilder.enums.Modularidade;
import pcbuilder.enums.NivelProblema;
import pcbuilder.enums.PadraoATX;
import pcbuilder.enums.Resolucao;
import pcbuilder.enums.Soquete;
import pcbuilder.enums.TipoMemoria;
import pcbuilder.enums.TipoMemoriaVRAM;
import pcbuilder.enums.TipoMidia;
import pcbuilder.modelo.Armazenamento;
import pcbuilder.modelo.Componente;
import pcbuilder.modelo.Fonte;
import pcbuilder.modelo.Memoria;
import pcbuilder.modelo.PlacaMae;
import pcbuilder.modelo.PlacaVideo;
import pcbuilder.modelo.Processador;

public final class ValidadorCadastro {

    public static final int OBRIGATORIOS = 1;
    public static final int NUMERO_COM_TEXTO = 2;
    public static final int UNIDADE_DUPLICADA = 3;
    public static final int DOMINIO_ENUM = 4;
    public static final int VALORES_POSITIVOS = 5;
    public static final int APLICABILIDADE_NULL = 6;
    public static final int COERENCIA = 7;
    public static final int ID_UNICO = 8;
    public static final int CAMPO_DERIVADO = 9;
    public static final int CAMPO_GENERICO = 10;

    private static final Set<String> CAMPOS_TEXTUAIS = Set.of("id", "modelo", "fabricante", "observacoes");

    private static final List<String> CAMPOS_OBRIGATORIOS_COMUNS =
            List.of("id", "modelo", "fabricante", "categoria", "precoMedioBRL");

    private static final Map<CategoriaComponente, List<String>> CAMPOS_OBRIGATORIOS =
            criarCamposObrigatorios();

    private static final Set<String> CAMPOS_POSITIVOS = Set.of(
            "nucleosFisicos", "threads", "frequenciaBaseMHz", "frequenciaBoostMHz", "tdpWatts",
            "consumoMaximoWatts", "canaisMemoria", "frequenciaMemoriaNativaMTs",
            "capacidadeMaximaMemoriaGB", "versaoPCIeMaxima", "pistasPCIeLivres",
            "indiceDesempenhoSingleThread", "indiceDesempenhoMultithread",
            "larguraMm", "vrmFasesCPU", "vrmCorrentePorFaseA", "quantidadeSlotsMemoria",
            "frequenciaMemoriaMaximaMTs", "geracaoMaximaSlotM2", "geracaoMinimaSlotM2",
            "versaoSlotPCIe16", "pistasSlotPCIe16", "quantidadeConectoresATX24pin",
            "capacidadePorPenteGB", "quantidadePentes", "frequenciaMTs", "latenciaCAS",
            "memoriaVRAMGB", "versaoPCIe", "pistasPCIe", "espessuraSlots", "indiceDesempenhoGPU",
            "capacidadeGB", "leituraSequencialMBs", "escritaSequencialMBs", "consumoMedioWatts",
            "potenciaTotalWatts", "potenciaTrilho12VWatts", "velocidadeSATAGbps", "comprimentoMm");

    private static final Set<String> CAMPOS_DERIVADOS = Set.of(
            "capacidadeTotalMemoriaGB", "memoriaEmDualChannel", "correnteExigidaCPUAmperes",
            "capacidadeVRMAmperes", "percentualUsoVRM", "folgaTermicaCooler",
            "frequenciaEfetivaMemoriaMTs", "latenciaEfetivaNs", "bandaEfetivaPCIeGBs",
            "perdaBandaPCIePercentual", "consumoTotalSistemaWatts", "consumoComMargemWatts",
            "requisitosFonte", "percentualCargaFonte", "capacidadeTotalArmazenamentoGB",
            "desequilibrioCpuGpu");

    private static final Set<String> CAMPOS_GENERICOS = Set.of(
            "outrosDados", "especificacoes", "specs", "dados", "extras", "informacoes",
            "camposExtras", "observacaoGeral", "curinga", "diversos", "varios", "misc");

    private static final Map<String, String> UNIDADES_POR_SUFIXO = criarUnidades();

    private static final Map<CategoriaComponente, Map<String, Class<? extends Enum<?>>>> CAMPOS_ENUM =
            criarCamposEnum();

    public ResultadoValidacao validar(List<Componente> registros) {
        List<ProblemaCadastro> problemas = new ArrayList<>();
        List<Componente> validos = new ArrayList<>();
        Set<String> idsVistos = new HashSet<>();

        for (Componente componente : registros) {
            List<ProblemaCadastro> doRegistro = avaliar(componente);
            String id = componente.getId();
            if (id != null && !idsVistos.add(id)) {
                doRegistro.add(problema(ID_UNICO, NivelProblema.ERRO, componente, "id",
                        "identificador duplicado: '" + id + "'"));
            }
            problemas.addAll(doRegistro);
            if (!possuiErro(doRegistro)) {
                validos.add(componente);
            }
        }
        return new ResultadoValidacao(registros, validos, problemas);
    }

    public List<ProblemaCadastro> avaliar(Componente componente) {
        List<ProblemaCadastro> problemas = new ArrayList<>();
        Map<String, Object> campos = componente.campos();

        verificarObrigatorios(componente, campos, problemas);
        verificarCamposProibidos(componente, campos, problemas);
        verificarNumeroComTexto(componente, campos, problemas);
        verificarDominiosEnum(componente, campos, problemas);
        verificarValoresPositivos(componente, campos, problemas);
        verificarAplicabilidade(componente, problemas);
        verificarCoerencia(componente, problemas);

        return problemas;
    }

    private void verificarObrigatorios(Componente componente, Map<String, Object> campos,
            List<ProblemaCadastro> problemas) {
        List<String> obrigatorios = new ArrayList<>(CAMPOS_OBRIGATORIOS_COMUNS);
        obrigatorios.addAll(CAMPOS_OBRIGATORIOS.getOrDefault(componente.getCategoria(), List.of()));

        for (String campo : obrigatorios) {
            Object valor = campos.get(campo);
            if (valor == null) {
                problemas.add(problema(OBRIGATORIOS, NivelProblema.ERRO, componente, campo,
                        "campo obrigatorio ausente (null)"));
            } else if (valor instanceof CharSequence texto && texto.toString().isBlank()) {
                problemas.add(problema(OBRIGATORIOS, NivelProblema.ERRO, componente, campo,
                        "campo obrigatorio vazio"));
            }
        }
    }

    private void verificarCamposProibidos(Componente componente, Map<String, Object> campos,
            List<ProblemaCadastro> problemas) {
        for (String campo : campos.keySet()) {
            if (CAMPOS_DERIVADOS.contains(campo)) {
                problemas.add(problema(CAMPO_DERIVADO, NivelProblema.ERRO, componente, campo,
                        "campo derivado nao pode ser gravado: calcule em tempo de execucao"));
            }
            if (CAMPOS_GENERICOS.contains(campo)) {
                problemas.add(problema(CAMPO_GENERICO, NivelProblema.ERRO, componente, campo,
                        "campo generico nao e permitido: use um campo atomico por informacao"));
            }
        }
    }

    private void verificarNumeroComTexto(Componente componente, Map<String, Object> campos,
            List<ProblemaCadastro> problemas) {
        for (Map.Entry<String, Object> entrada : campos.entrySet()) {
            String campo = entrada.getKey();
            Object valor = entrada.getValue();
            if (valor == null || CAMPOS_TEXTUAIS.contains(campo)) {
                continue;
            }
            if (!(valor instanceof CharSequence texto)) {
                continue;
            }
            String unidade = unidadeDoCampo(campo);
            if (unidade != null && contemUnidade(texto.toString(), unidade)) {
                problemas.add(problema(UNIDADE_DUPLICADA, NivelProblema.ERRO, componente, campo,
                        "valor '" + texto + "' repete a unidade " + unidade + " que ja esta no nome do campo"));
            } else {
                problemas.add(problema(NUMERO_COM_TEXTO, NivelProblema.ERRO, componente, campo,
                        "campo numerico recebeu texto: '" + texto + "'"));
            }
        }
    }

    private void verificarDominiosEnum(Componente componente, Map<String, Object> campos,
            List<ProblemaCadastro> problemas) {
        verificarEnum(componente, "categoria", campos.get("categoria"), CategoriaComponente.class, problemas);

        Map<String, Class<? extends Enum<?>>> enums = CAMPOS_ENUM.get(componente.getCategoria());
        if (enums == null) {
            return;
        }
        for (Map.Entry<String, Class<? extends Enum<?>>> entrada : enums.entrySet()) {
            verificarEnum(componente, entrada.getKey(), campos.get(entrada.getKey()), entrada.getValue(), problemas);
        }
    }

    private void verificarEnum(Componente componente, String campo, Object valor,
            Class<? extends Enum<?>> tipo, List<ProblemaCadastro> problemas) {
        if (valor == null) {
            return;
        }
        if (valor instanceof Collection<?> itens) {
            for (Object item : itens) {
                verificarEnum(componente, campo, item, tipo, problemas);
            }
            return;
        }
        if (tipo.isInstance(valor)) {
            return;
        }
        if (valor instanceof CharSequence texto) {
            for (Object constante : tipo.getEnumConstants()) {
                if (((Enum<?>) constante).name().equals(texto.toString())) {
                    return;
                }
            }
        }
        problemas.add(problema(DOMINIO_ENUM, NivelProblema.ERRO, componente, campo,
                "valor '" + valor + "' fora do dominio " + tipo.getSimpleName()));
    }

    private void verificarValoresPositivos(Componente componente, Map<String, Object> campos,
            List<ProblemaCadastro> problemas) {
        for (String campo : CAMPOS_POSITIVOS) {
            Object valor = campos.get(campo);
            if (valor instanceof Number numero && numero.doubleValue() <= 0) {
                problemas.add(problema(VALORES_POSITIVOS, NivelProblema.ERRO, componente, campo,
                        "valor " + numero + " deveria ser maior que zero"));
            }
        }
    }

    private void verificarAplicabilidade(Componente componente, List<ProblemaCadastro> problemas) {
        if (componente instanceof Armazenamento armazenamento) {
            boolean nvme = armazenamento.getInterfaceArmazenamento() == InterfaceArmazenamento.NVME;
            if (nvme) {
                if (armazenamento.getVersaoPCIe() == null) {
                    problemas.add(problema(APLICABILIDADE_NULL, NivelProblema.ERRO, componente, "versaoPCIe",
                            "NVMe exige versaoPCIe; null so vale para SATA"));
                }
                if (armazenamento.getPistasPCIe() == null) {
                    problemas.add(problema(APLICABILIDADE_NULL, NivelProblema.ERRO, componente, "pistasPCIe",
                            "NVMe exige pistasPCIe; null so vale para SATA"));
                }
                if (armazenamento.getVelocidadeSATAGbps() != null) {
                    problemas.add(problema(APLICABILIDADE_NULL, NivelProblema.AVISO, componente,
                            "velocidadeSATAGbps", "campo nao se aplica a NVMe: use null em vez de valor"));
                }
            } else {
                if (armazenamento.getVelocidadeSATAGbps() == null) {
                    problemas.add(problema(APLICABILIDADE_NULL, NivelProblema.ERRO, componente,
                            "velocidadeSATAGbps", "SATA exige velocidadeSATAGbps"));
                }
                if (armazenamento.getVersaoPCIe() != null) {
                    problemas.add(problema(APLICABILIDADE_NULL, NivelProblema.AVISO, componente, "versaoPCIe",
                            "campo nao se aplica a SATA: use null em vez de valor"));
                }
                if (armazenamento.getPistasPCIe() != null) {
                    problemas.add(problema(APLICABILIDADE_NULL, NivelProblema.AVISO, componente, "pistasPCIe",
                            "campo nao se aplica a SATA: use null em vez de valor"));
                }
            }
        }

        if (componente instanceof Processador processador && processador.getTensaoMaximaVolts() == null) {
            problemas.add(problema(APLICABILIDADE_NULL, NivelProblema.AVISO, componente, "tensaoMaximaVolts",
                    "ausente: a regra L02 usara TENSAO_REFERENCIA_CPU (1.25 V)"));
        }

        if (componente instanceof PlacaVideo placaVideo && placaVideo.getPicoTransienteWatts() == null) {
            problemas.add(problema(APLICABILIDADE_NULL, NivelProblema.AVISO, componente, "picoTransienteWatts",
                    "ausente: a regra L06 nao conseguira avaliar picos de energia"));
        }

        if (componente instanceof Fonte fonte && fonte.getConsumoEstimadoWatts() != null) {
            problemas.add(problema(APLICABILIDADE_NULL, NivelProblema.AVISO, componente, "consumoEstimadoWatts",
                    "fonte fornece energia: o campo deve ficar null"));
        }
    }

    private void verificarCoerencia(Componente componente, List<ProblemaCadastro> problemas) {
        if (componente instanceof Processador cpu) {
            if (cpu.getFrequenciaBaseMHz() > cpu.getFrequenciaBoostMHz()) {
                problemas.add(problema(COERENCIA, NivelProblema.ERRO, componente, "frequenciaBaseMHz",
                        "frequencia base (" + cpu.getFrequenciaBaseMHz() + " MHz) maior que o boost ("
                                + cpu.getFrequenciaBoostMHz() + " MHz)"));
            }
            if (cpu.getTdpWatts() > cpu.getConsumoMaximoWatts()) {
                problemas.add(problema(COERENCIA, NivelProblema.ERRO, componente, "tdpWatts",
                        "TDP (" + cpu.getTdpWatts() + " W) maior que o consumo maximo ("
                                + cpu.getConsumoMaximoWatts() + " W)"));
            }
            if (cpu.getFrequenciaMaximaSincronaMTs() != null
                    && cpu.getFrequenciaMemoriaNativaMTs() > cpu.getFrequenciaMaximaSincronaMTs()) {
                problemas.add(problema(COERENCIA, NivelProblema.ERRO, componente, "frequenciaMemoriaNativaMTs",
                        "frequencia nativa maior que a maxima sincrona do IMC"));
            }
            verificarIndice(componente, "indiceDesempenhoSingleThread",
                    cpu.getIndiceDesempenhoSingleThread(), problemas);
            verificarIndice(componente, "indiceDesempenhoMultithread",
                    cpu.getIndiceDesempenhoMultithread(), problemas);
        }

        if (componente instanceof PlacaMae placaMae) {
            if (placaMae.getGeracaoMinimaSlotM2() > placaMae.getGeracaoMaximaSlotM2()) {
                problemas.add(problema(COERENCIA, NivelProblema.ERRO, componente, "geracaoMinimaSlotM2",
                        "geracao minima (" + placaMae.getGeracaoMinimaSlotM2()
                                + ") maior que a maxima (" + placaMae.getGeracaoMaximaSlotM2() + ")"));
            }
            if (placaMae.getQuantidadeSlotsM2() == 0 && placaMae.getGeracaoMaximaSlotM2() > 0) {
                problemas.add(problema(COERENCIA, NivelProblema.ERRO, componente, "quantidadeSlotsM2",
                        "sem slot M.2 nao existe geracao de slot M.2"));
            }
        }

        if (componente instanceof Memoria memoria && memoria.getFrequenciaJEDECBaseMTs() != null
                && memoria.getFrequenciaJEDECBaseMTs() > memoria.getFrequenciaMTs()) {
            problemas.add(problema(COERENCIA, NivelProblema.ERRO, componente, "frequenciaJEDECBaseMTs",
                    "frequencia JEDEC maior que a frequencia anunciada"));
        }

        if (componente instanceof PlacaVideo placaVideo) {
            if (placaVideo.getPicoTransienteWatts() != null
                    && placaVideo.getPicoTransienteWatts() < placaVideo.getTdpWatts()) {
                problemas.add(problema(COERENCIA, NivelProblema.ERRO, componente, "picoTransienteWatts",
                        "pico transiente menor que o TDP da placa"));
            }
            if (placaVideo.getFonteRecomendadaWatts() != null
                    && placaVideo.getFonteRecomendadaWatts() < placaVideo.getTdpWatts()) {
                problemas.add(problema(COERENCIA, NivelProblema.ERRO, componente, "fonteRecomendadaWatts",
                        "fonte recomendada menor que o TDP da placa"));
            }
            verificarIndice(componente, "indiceDesempenhoGPU", placaVideo.getIndiceDesempenhoGPU(), problemas);
        }

        if (componente instanceof Armazenamento armazenamento
                && armazenamento.getConsumoPicoWatts() != null
                && armazenamento.getConsumoMedioWatts() != null
                && armazenamento.getConsumoPicoWatts() < armazenamento.getConsumoMedioWatts()) {
            problemas.add(problema(COERENCIA, NivelProblema.ERRO, componente, "consumoPicoWatts",
                    "consumo de pico menor que o consumo medio"));
        }

        if (componente instanceof Fonte fonte && fonte.getPotenciaTrilho12VWatts() > fonte.getPotenciaTotalWatts()) {
            problemas.add(problema(COERENCIA, NivelProblema.ERRO, componente, "potenciaTrilho12VWatts",
                    "trilho 12 V (" + fonte.getPotenciaTrilho12VWatts() + " W) maior que a potencia total ("
                            + fonte.getPotenciaTotalWatts() + " W)"));
        }
    }

    private void verificarIndice(Componente componente, String campo, int indice,
            List<ProblemaCadastro> problemas) {
        if (indice < 0 || indice > 100) {
            problemas.add(problema(COERENCIA, NivelProblema.ERRO, componente, campo,
                    "indice de desempenho fora da faixa 0-100: " + indice));
        }
    }

    private static ProblemaCadastro problema(int verificacao, NivelProblema nivel, Componente componente,
            String campo, String descricao) {
        return new ProblemaCadastro(verificacao, nivel, componente.getId(), campo, descricao);
    }

    private static boolean possuiErro(List<ProblemaCadastro> problemas) {
        for (ProblemaCadastro problema : problemas) {
            if (problema.isErro()) {
                return true;
            }
        }
        return false;
    }

    private static String unidadeDoCampo(String campo) {
        if (campo == null) {
            return null;
        }
        for (Map.Entry<String, String> sufixo : UNIDADES_POR_SUFIXO.entrySet()) {
            if (campo.endsWith(sufixo.getKey())) {
                return sufixo.getValue();
            }
        }
        return null;
    }

    private static boolean contemUnidade(String texto, String unidade) {
        return Pattern.compile("(?i)\\d\\s*" + Pattern.quote(unidade)).matcher(texto).find();
    }

    private static Map<String, String> criarUnidades() {
        Map<String, String> unidades = new LinkedHashMap<>();
        unidades.put("Watts", "W");
        unidades.put("Volts", "V");
        unidades.put("Amperes", "A");
        unidades.put("Percentual", "%");
        unidades.put("Gbps", "Gb/s");
        unidades.put("MTs", "MT/s");
        unidades.put("GHz", "GHz");
        unidades.put("MHz", "MHz");
        unidades.put("MBs", "MB/s");
        unidades.put("GBs", "GB/s");
        unidades.put("Mm", "mm");
        unidades.put("GB", "GB");
        unidades.put("TB", "TB");
        unidades.put("Hz", "Hz");
        return unidades;
    }

    private static Map<CategoriaComponente, List<String>> criarCamposObrigatorios() {
        Map<CategoriaComponente, List<String>> mapa = new EnumMap<>(CategoriaComponente.class);

        mapa.put(CategoriaComponente.CPU, List.of(
                "soquete", "nucleosFisicos", "threads", "frequenciaBaseMHz", "frequenciaBoostMHz",
                "tdpWatts", "consumoMaximoWatts", "tiposMemoriaSuportados", "canaisMemoria",
                "frequenciaMemoriaNativaMTs", "capacidadeMaximaMemoriaGB", "suportaECC",
                "versaoPCIeMaxima", "pistasPCIeLivres", "possuiVideoIntegrado",
                "desbloqueadoOverclock", "indiceDesempenhoSingleThread", "indiceDesempenhoMultithread"));

        mapa.put(CategoriaComponente.PLACA_MAE, List.of(
                "soqueteCPU", "chipset", "formato", "comprimentoMm", "larguraMm",
                "suportaAtualizacaoBIOSSemCPU", "vrmFasesCPU", "vrmCorrentePorFaseA",
                "quantidadeSlotsMemoria", "tipoMemoria", "canaisMemoria",
                "capacidadeMaximaMemoriaGB", "frequenciaMemoriaMaximaMTs", "suportaPerfilEXPO",
                "suportaPerfilXMP", "suportaECC", "quantidadeSlotsM2", "geracaoMaximaSlotM2",
                "geracaoMinimaSlotM2", "quantidadeSlotsPCIe16", "versaoSlotPCIe16",
                "pistasSlotPCIe16", "quantidadePortasSATA", "velocidadeSATAGbps",
                "quantidadeConectoresCPU8pin", "quantidadeConectoresATX24pin"));

        mapa.put(CategoriaComponente.MEMORIA, List.of(
                "tipo", "capacidadePorPenteGB", "quantidadePentes", "frequenciaMTs",
                "latenciaCAS", "perfilEXPO", "perfilXMP", "possuiECC"));

        mapa.put(CategoriaComponente.PLACA_VIDEO, List.of(
                "fabricanteChip", "memoriaVRAMGB", "versaoPCIe", "pistasPCIe", "comprimentoMm",
                "espessuraSlots", "tdpWatts", "quantidadeConectores16pin",
                "quantidadeConectores8pin", "quantidadeConectores6pin", "resolucaoAlvo",
                "indiceDesempenhoGPU"));

        mapa.put(CategoriaComponente.ARMAZENAMENTO, List.of(
                "tipoMidia", "interface", "formato", "capacidadeGB", "leituraSequencialMBs",
                "escritaSequencialMBs", "consumoMedioWatts"));

        mapa.put(CategoriaComponente.FONTE, List.of(
                "potenciaTotalWatts", "potenciaTrilho12VWatts", "certificacao80Plus",
                "modularidade", "padraoATX", "quantidadeConectores16pin12VHPWR",
                "quantidadeConectoresPCIe8pin", "quantidadeConectoresPCIe6pin",
                "quantidadeConectoresCPU8pin", "quantidadeConectoresCPU4pin",
                "quantidadeConectoresSATA", "comprimentoMm"));

        return mapa;
    }

    private static Map<CategoriaComponente, Map<String, Class<? extends Enum<?>>>> criarCamposEnum() {
        Map<CategoriaComponente, Map<String, Class<? extends Enum<?>>>> mapa =
                new EnumMap<>(CategoriaComponente.class);

        mapa.put(CategoriaComponente.CPU, Map.of(
                "soquete", Soquete.class,
                "tiposMemoriaSuportados", TipoMemoria.class));

        mapa.put(CategoriaComponente.PLACA_MAE, Map.of(
                "soqueteCPU", Soquete.class,
                "chipset", Chipset.class,
                "formato", FormatoPlacaMae.class,
                "tipoMemoria", TipoMemoria.class));

        mapa.put(CategoriaComponente.MEMORIA, Map.of("tipo", TipoMemoria.class));

        mapa.put(CategoriaComponente.PLACA_VIDEO, Map.of(
                "fabricanteChip", FabricanteChip.class,
                "tipoMemoriaVRAM", TipoMemoriaVRAM.class,
                "resolucaoAlvo", Resolucao.class));

        mapa.put(CategoriaComponente.ARMAZENAMENTO, Map.of(
                "tipoMidia", TipoMidia.class,
                "interface", InterfaceArmazenamento.class,
                "formato", FormatoArmazenamento.class));

        mapa.put(CategoriaComponente.FONTE, Map.of(
                "certificacao80Plus", Certificado80Plus.class,
                "modularidade", Modularidade.class,
                "padraoATX", PadraoATX.class));

        return mapa;
    }
}
