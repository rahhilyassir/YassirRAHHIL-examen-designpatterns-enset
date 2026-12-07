package ma.enset.logistique.ext;

import ma.enset.logistique.legacy.AncienCalculateurAdapter;
import ma.enset.logistique.tarif.OptionManutentionSpeciale;
import ma.enset.logistique.tarif.OptionSuiviRenforce;
import ma.enset.logistique.tarif.OptionTarifaire;
import ma.enset.logistique.tarif.PolitiqueTarifaire;
import ma.enset.logistique.tarif.TarifExpress;
import ma.enset.logistique.tarif.TarifStandard;

import java.util.Locale;

/**
 * Pattern : Factory — role : cree politiques et options a partir d'un code stable.
 */
public final class PolitiqueTarifaireFactory {

    public static final String STANDARD = "STANDARD";
    public static final String EXPRESS = "EXPRESS";
    public static final String LEGACY = "LEGACY";
    public static final String SUIVI = "SUIVI";
    public static final String MANUTENTION = "MANUTENTION";

    private PolitiqueTarifaireFactory() {
    }

    public static PolitiqueTarifaire creerPolitique(String code) {
        return switch (normaliser(code)) {
            case STANDARD -> new TarifStandard();
            case EXPRESS -> new TarifExpress();
            case LEGACY -> new AncienCalculateurAdapter();
            default -> throw new IllegalArgumentException("Code de politique inconnu : " + code);
        };
    }

    public static OptionTarifaire creerOption(String code) {
        return switch (normaliser(code)) {
            case SUIVI -> new OptionSuiviRenforce();
            case MANUTENTION -> new OptionManutentionSpeciale();
            default -> throw new IllegalArgumentException("Code d'option inconnu : " + code);
        };
    }

    private static String normaliser(String code) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Le code est obligatoire");
        }
        return code.trim().toUpperCase(Locale.ROOT);
    }
}
