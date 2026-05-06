package services;

import modeles.*;

public class NotificationService {

    // ----------------------------------------------------------------
    // Méthodes génériques de l'interface INotifiable
    // ----------------------------------------------------------------
    public void notifierSMS(User user, String message) {
        user.notifierSMS(message);
    }

    public void notifierEmail(User user, String sujet, String message) {
        user.notifierEmail(sujet, message);
    }

    // ----------------------------------------------------------------
    // Notifications métier spécifiques
    // ----------------------------------------------------------------
    public void notifierReservationConfirmee(Passager passager, Trajet trajet) {
        String msg = "Votre réservation pour le trajet " + trajet.getDepart()
                + " → " + trajet.getDestination() + " est confirmée. Prix : " + trajet.getPrix() + "€";
        passager.notifierEmail("Réservation confirmée", msg);
        passager.notifierSMS(msg);
    }

    public void notifierAnnulationPassager(Passager passager, Trajet trajet, double montantRembourse) {
        String msg = "Votre réservation sur le trajet " + trajet.getDepart()
                + " → " + trajet.getDestination() + " a été annulée. Remboursement : " + montantRembourse + "€";
        passager.notifierEmail("Annulation réservation", msg);
        passager.notifierSMS(msg);
    }

    public void notifierAnnulationChauffeur(Passager passager, Trajet trajet) {
        String msg = "Le chauffeur a annulé le trajet " + trajet.getDepart()
                + " → " + trajet.getDestination() + " prévu le " + trajet.getDate()
                + ". Vous serez remboursé intégralement.";
        passager.notifierEmail("Trajet annulé par le chauffeur", msg);
        passager.notifierSMS(msg);
    }

    public void notifierTrajetComplet(Chauffeur chauffeur, Trajet trajet) {
        String msg = "Votre trajet " + trajet.getDepart() + " → " + trajet.getDestination()
                + " est maintenant COMPLET. Toutes les places sont réservées.";
        chauffeur.notifierEmail("Trajet complet", msg);
    }

    public void notifierTrajetClos(Passager passager, Trajet trajet) {
        String msg = "Le trajet " + trajet.getDepart() + " → " + trajet.getDestination()
                + " a été clos par le chauffeur. Merci d'avoir voyagé avec nous !";
        passager.notifierEmail("Trajet terminé", msg);
    }

    public void notifierCompteSuspendu(User user) {
        user.notifierEmail("Compte suspendu", "Votre compte a été suspendu. Contactez l'administration.");
        user.notifierSMS("Votre compte a été suspendu.");
    }
}