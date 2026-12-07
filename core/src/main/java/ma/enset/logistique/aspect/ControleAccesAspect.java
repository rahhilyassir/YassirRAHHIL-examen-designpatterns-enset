package ma.enset.logistique.aspect;

import ma.enset.logistique.securite.AccesRefuseException;
import ma.enset.logistique.securite.ContexteSecurite;
import ma.enset.logistique.securite.Role;
import ma.enset.logistique.securite.Utilisateur;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.DeclarePrecedence;

import java.util.Optional;

/**
 * Pattern : Aspect — role : reserve expedier et confirmerLivraison au role AGENT.
 * La journalisation est declaree prioritaire pour envelopper ce controle.
 */
@Aspect
@DeclarePrecedence("ma.enset.logistique.aspect.JournalisationAspect, "
        + "ma.enset.logistique.aspect.ControleAccesAspect")
public final class ControleAccesAspect {

    @Around("execution(* ma.enset.logistique.model.Expedition.expedier(..))"
            + " || execution(* ma.enset.logistique.model.Expedition.confirmerLivraison(..))")
    public Object controler(ProceedingJoinPoint appel) throws Throwable {
        Optional<Utilisateur> utilisateur = ContexteSecurite.utilisateurCourant();
        if (utilisateur.isEmpty() || utilisateur.get().role() != Role.AGENT) {
            throw new AccesRefuseException(
                    "Accès refusé : un utilisateur de rôle AGENT est requis");
        }
        return appel.proceed();
    }
}
