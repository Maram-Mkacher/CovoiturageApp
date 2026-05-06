package exceptions;

// Rassemble toutes les exceptions métier du projet

public class CovoiturageException extends RuntimeException {
    public CovoiturageException(String message) {
        super(message);
    }
}

class TrajetCompletException extends CovoiturageException {
    public TrajetCompletException() {
        super("Le trajet est complet, aucune place disponible.");
    }
}

class UtilisateurSuspenduException extends CovoiturageException {
    public UtilisateurSuspenduException(String nom) {
        super("Le compte de " + nom + " est suspendu ou bloqué.");
    }
}

class ReservationIntrouvableException extends CovoiturageException {
    public ReservationIntrouvableException(int id) {
        super("Aucune réservation trouvée avec l'id : " + id);
    }
}

class PaiementEchecException extends CovoiturageException {
    public PaiementEchecException() {
        super("Le paiement a échoué. Vérifiez votre moyen de paiement.");
    }
}