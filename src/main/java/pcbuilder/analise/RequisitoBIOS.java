package pcbuilder.analise;

import pcbuilder.enums.Chipset;
import pcbuilder.enums.Soquete;
import pcbuilder.modelo.PlacaMae;
import pcbuilder.modelo.Processador;

public final class RequisitoBIOS {

    private RequisitoBIOS() {
    }

    public static int anoDoChipset(Chipset chipset) {
        if (chipset == null) {
            return 0;
        }
        switch (chipset) {
            case A320:
            case B350:
                return 2017;
            case B450:
                return 2018;
            case X570:
                return 2019;
            case A520:
            case B550:
                return 2020;
            case B650:
            case B650E:
            case X670:
            case X670E:
                return 2022;
            case A620:
                return 2023;
            case X870:
            case X870E:
                return 2024;
            case B850:
                return 2025;
            case H410:
            case B460:
            case Z490:
                return 2020;
            case H510:
            case B560:
            case Z590:
                return 2021;
            case Z690:
                return 2021;
            case H610:
            case B660:
            case Z790:
                return 2022;
            case B760:
                return 2023;
            case Z890:
                return 2024;
            case B860:
                return 2025;
            default:
                return 0;
        }
    }

    public static boolean podeExigirAtualizacao(Processador cpu, PlacaMae placaMae) {
        Chipset chipset = placaMae.getChipset();
        Integer ano = cpu.getAnoLancamento();
        Soquete soquete = cpu.getSoquete();
        if (chipset == null || ano == null || soquete == null) {
            return false;
        }
        switch (soquete) {
            case AM5:
                return ano >= 2024 && chipsetAm5Serie600(chipset);
            case AM4:
                return ano >= 2020 && chipsetAm4AnteriorB550(chipset);
            case LGA1700:
                return ano >= 2023 && chipsetIntelSerie600(chipset);
            case LGA1200:
                return ano >= 2021 && chipsetIntelSerie400(chipset);
            default:
                return false;
        }
    }

    private static boolean chipsetAm5Serie600(Chipset chipset) {
        switch (chipset) {
            case A620:
            case B650:
            case B650E:
            case X670:
            case X670E:
                return true;
            default:
                return false;
        }
    }

    private static boolean chipsetAm4AnteriorB550(Chipset chipset) {
        switch (chipset) {
            case A320:
            case B350:
            case B450:
            case X570:
                return true;
            default:
                return false;
        }
    }

    private static boolean chipsetIntelSerie600(Chipset chipset) {
        switch (chipset) {
            case H610:
            case B660:
            case Z690:
                return true;
            default:
                return false;
        }
    }

    private static boolean chipsetIntelSerie400(Chipset chipset) {
        switch (chipset) {
            case H410:
            case B460:
            case Z490:
                return true;
            default:
                return false;
        }
    }
}
