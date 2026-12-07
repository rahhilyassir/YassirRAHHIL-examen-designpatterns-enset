package ma.enset.logistique.observer;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Service d'information client : traduit chaque changement d'etat en message.
 * Pattern : Observer — role : observateur concret destine au client.
 */
public final class ServiceInfoClient implements ExpeditionObserver {

    private final List<String> messages = new CopyOnWriteArrayList<>();

    @Override
    public void recevoir(EvenementExpedition evenement) {
        String reference = evenement.expedition().getColis().getReference();
        String message = switch (evenement.nouvelEtat()) {
            case "En transit" -> "Votre colis " + reference + " est en transit";
            case "Livrée" -> "Votre colis " + reference + " a été livré";
            default -> "Votre colis " + reference + " est " + evenement.nouvelEtat();
        };
        messages.add(message);
    }

    public List<String> messages() {
        return List.copyOf(messages);
    }
}
