package ma.enset.logistique.observer;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

/**
 * Tableau de bord : conserve l'historique des evenements recus.
 * Pattern : Observer — role : observateur concret interrogeable.
 */
public final class TableauDeBord implements ExpeditionObserver {

    private final List<EvenementExpedition> historique = new CopyOnWriteArrayList<>();

    @Override
    public void recevoir(EvenementExpedition evenement) {
        historique.add(evenement);
    }

    public List<EvenementExpedition> evenements() {
        return List.copyOf(historique);
    }

    public int nombreEvenements() {
        return historique.size();
    }

    public Map<String, Long> compteParEtat() {
        return historique.stream()
                .collect(Collectors.groupingBy(
                        EvenementExpedition::nouvelEtat,
                        Collectors.counting()));
    }

    public long nombrePourEtat(String etat) {
        return compteParEtat().getOrDefault(etat, 0L);
    }

    public Optional<EvenementExpedition> dernierEvenement() {
        return historique.isEmpty()
                ? Optional.empty()
                : Optional.of(historique.get(historique.size() - 1));
    }
}
