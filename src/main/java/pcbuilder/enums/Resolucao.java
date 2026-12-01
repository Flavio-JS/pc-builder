package pcbuilder.enums;

public enum Resolucao {

    FHD_1080P("1080p"),
    QHD_1440P("1440p"),
    UHD_4K("4K");

    private final String rotulo;

    Resolucao(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }
}
