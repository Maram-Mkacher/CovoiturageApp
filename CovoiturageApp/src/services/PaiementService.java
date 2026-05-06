package services;

import exceptions.CovoiturageException;
import modeles.MoyenPaiement;
import modeles.Reservation;
import modeles.Trajet;

import java.util.Date;

public class PaiementService {

    private NotificationService notificationService;

    public PaiementService(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    /**
     * Étape 1 — Autorisation immédiate à la création de la réservation.
     * Le montant est réservé sur le compte du passager mais pas encore débité.
     */
    public boolean payer(Reservation reservation) {
        MoyenPaiement moyen = reservation.getMoyenPaiement();
        double montant = reservation.getTrajet().getPrix();

        if (moyen == null)
            throw new CovoiturageException("Aucun moyen de paiement associé à cette réservation.");
        if (!autoriserPaiement(moyen, montant))
            throw new CovoiturageException("Paiement refusé pour le moyen : " + moyen.getType());

        System.out.println("[PAIEMENT] Autorisation : " + montant + " DT réservés via "
                + moyen.getType() + " pour " + reservation.getPassager().getNom());
        return true;
    }

    /**
     * Étape 2 — Capture du paiement à la confirmation par le chauffeur.
     * Le montant précédemment autorisé est maintenant définitivement débité.
     */
    public void capturerPaiement(Reservation reservation) {
        double montant = reservation.getTrajet().getPrix();
        System.out.println("[PAIEMENT] Capture : " + montant + " DT débité définitivement pour "
                + reservation.getPassager().getNom());
    }

    /**
     * Rembourse selon les règles métier :
     * - annulationChauffeur = true  → 100% remboursé + pénalité 20% à sa charge
     * - annulationChauffeur = false → 100% si > 24h avant départ, 50% si < 24h
     */
    public double rembourser(Reservation reservation, boolean annulationChauffeur) {
        double prix = reservation.getTrajet().getPrix();
        double montant;

        if (annulationChauffeur) {
            montant = prix;
            double penalite = Math.round(prix * 0.20 * 100.0) / 100.0;
            System.out.println("[PAIEMENT] Annulation chauffeur → remboursement 100% : "
                    + montant + " DT | pénalité chauffeur : " + penalite + " DT");
        } else {
            long heures = calculerHeuresAvantDepart(reservation.getTrajet());
            if (heures > 24) {
                montant = prix;
                System.out.println("[PAIEMENT] Annulation > 24h → remboursement total : " + montant + " DT");
            } else {
                montant = prix * 0.50;
                System.out.println("[PAIEMENT] Annulation < 24h → remboursement 50% : " + montant + " DT");
            }
        }

        notificationService.notifierAnnulationPassager(
                reservation.getPassager(), reservation.getTrajet(), montant);
        return montant;
    }

    // ----------------------------------------------------------------
    // Méthodes privées
    // ----------------------------------------------------------------

    /** Simule l'autorisation bancaire — accepte tout moyen valide avec montant > 0. */
    private boolean autoriserPaiement(MoyenPaiement moyen, double montant) {
        return moyen != null && montant > 0;
    }

    /** Calcule le nombre d'heures restantes avant le départ du trajet. */
    private long calculerHeuresAvantDepart(Trajet trajet) {
        long diff = trajet.getDate().getTime() - new Date().getTime();
        return diff / (1000 * 60 * 60);
    }
}