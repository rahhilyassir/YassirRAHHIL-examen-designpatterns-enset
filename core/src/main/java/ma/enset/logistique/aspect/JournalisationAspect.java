package ma.enset.logistique.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;

/**
 * Pattern : Aspect — role : journalise chaque appel des paquets metier et son resultat.
 */
@Aspect
public final class JournalisationAspect {

    @Pointcut("(execution(* ma.enset.logistique.model..*(..))"
            + " || execution(* ma.enset.logistique.tarif..*(..))"
            + " || execution(* ma.enset.logistique.legacy..*(..))"
            + " || execution(* ma.enset.logistique.etat..*(..))"
            + " || execution(* ma.enset.logistique.observer..*(..))"
            + " || execution(* ma.enset.logistique.securite..*(..)))"
            + " && !execution(* *.toString(..))"
            + " && !execution(* *.hashCode(..))"
            + " && !execution(* *.equals(..))")
    void appelsMetier() {
    }

    @Around("appelsMetier()")
    public Object journaliser(ProceedingJoinPoint appel) throws Throwable {
        String methode = appel.getSignature().getDeclaringType().getSimpleName()
                + "." + appel.getSignature().getName();
        try {
            Object resultat = appel.proceed();
            JournalAppels.enregistrerSucces(methode);
            System.out.println("[JOURNAL] " + methode + " -> SUCCES");
            return resultat;
        } catch (Throwable exception) {
            JournalAppels.enregistrerException(methode, exception);
            System.out.println("[JOURNAL] " + methode + " -> EXCEPTION("
                    + exception.getClass().getSimpleName() + ": " + exception.getMessage() + ")");
            throw exception;
        }
    }
}
