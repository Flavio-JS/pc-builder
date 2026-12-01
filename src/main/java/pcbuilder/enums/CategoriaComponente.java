package pcbuilder.enums;

public enum CategoriaComponente {

    CPU("Processador"),
    PLACA_MAE("Placa-Mae"),
    MEMORIA("Memoria"),
    PLACA_VIDEO("Placa de Video"),
    ARMAZENAMENTO("Armazenamento"),
    FONTE("Fonte"),
    COOLER("Cooler"),
    GABINETE("Gabinete"),
    MONITOR("Monitor");

    private final String rotulo;

    CategoriaComponente(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }
}
