import modeles.*;
import services.*;
import exceptions.CovoiturageException;
import java.util.Date;

/**
 * Point d'entrée — teste tous les services ensemble.
 * À remplacer plus tard par l'interface graphique.
 */
public class Main {

    public static void main(String[] args) {

        System.out.println("===== DÉMARRAGE COVOITURAGE APP =====\n");

        // ---- Initialisation des services (ordre important) ----
        NotificationService notif          = new NotificationService();
        PaiementService paiement           = new PaiementService(notif);
        TrajetService trajetService        = new TrajetService(notif);
        ReservationService reservationService = new ReservationService(paiement, trajetService, notif);
        AuthService auth                   = new AuthService();
        EvaluationService evaluation       = new EvaluationService();
        ConsultationService consultation   = new ConsultationService(trajetService, reservationService);

        try {
            // ---- 1. Création de comptes ----
            System.out.println("--- Création des comptes ---");
            Chauffeur chauffeur = (Chauffeur) auth.creerCompte("Ali Ben Salem",  "ali@mail.com",     "pass123", "CHAUFFEUR");
            Passager passager1  = (Passager)  auth.creerCompte("Sara Trabelsi",  "sara@mail.com",    "pass456", "PASSAGER");
            Passager passager2  = (Passager)  auth.creerCompte("Youssef Kacem",  "youssef@mail.com", "pass789", "PASSAGER");

            // ---- 2. Véhicule ----
            System.out.println("\n--- Ajout du véhicule ---");
            Vehicule vehicule = new Vehicule("Peugeot", "308", "TU-123-TN");
            chauffeur.setVehicule(vehicule);
            System.out.println("Véhicule enregistré : " + vehicule);

            // ---- 3. Proposer un trajet ----
            System.out.println("\n--- Proposition d'un trajet ---");
            Date dateTrajet = new Date(System.currentTimeMillis() + 48 * 3600 * 1000L);
            Trajet trajet = trajetService.proposerTrajet(chauffeur, "Tunis", "Sousse", dateTrajet, 2, 15.0);

            // ---- 4. Authentification ----
            System.out.println("\n--- Connexion ---");
            auth.authentifier("sara@mail.com", "pass456");

            // ---- 5. Réservations ----
            System.out.println("\n--- Réservations ---");
            MoyenPaiement cb1 = new MoyenPaiement("CARTE",  "****1234",           passager1);
            MoyenPaiement cb2 = new MoyenPaiement("PAYPAL", "youssef@paypal.com", passager2);
            Reservation res1  = reservationService.creerReservation(passager1, trajet, cb1);
            reservationService.creerReservation(passager2, trajet, cb2);
            System.out.println("Statut trajet : " + trajet.getStatut()); // doit être COMPLET

            // ---- 6. Confirmation ----
            System.out.println("\n--- Confirmation par le chauffeur ---");
            reservationService.confirmerReservation(chauffeur, res1);

            // ---- 7. Consultation ----
            System.out.println("\n--- Consultation ---");
            System.out.println("Trajets ouverts : "        + consultation.getTrajets().size());
            System.out.println("Réservations de Sara : "   + consultation.getReservations(passager1).size());

            // ---- 8. Évaluation ----
            System.out.println("\n--- Évaluation ---");
            evaluation.evaluerChauffeur(passager1, chauffeur, 4.5, "Très bon chauffeur, ponctuel !");
            evaluation.evaluerChauffeur(passager2, chauffeur, 5.0, "Parfait !");
            System.out.println("Note finale du chauffeur : " + evaluation.consulterNotesChauffeur(chauffeur));

            // ---- 9. Clore le trajet ----
            System.out.println("\n--- Clôture du trajet ---");
            trajetService.cloreTrajet(chauffeur, trajet);

            // ================================================================
            // NOUVEAUX TESTS
            // ================================================================

            // ---- 10. TEST : Annulation trajet sans réservation ----
            System.out.println("\n--- TEST 10 : Annulation trajet vide ---");
            Date dateTrajet2 = new Date(System.currentTimeMillis() + 48 * 3600 * 1000L);
            Trajet trajet2 = trajetService.proposerTrajet(chauffeur, "Sfax", "Tunis", dateTrajet2, 3, 20.0);
            trajetService.annulerTrajet(chauffeur, trajet2, paiement);
            System.out.println("Statut trajet2 : " + trajet2.getStatut()); // doit afficher ANNULE

            // ---- 11. TEST : Annulation trajet AVEC réservations → remboursement auto ----
            System.out.println("\n--- TEST 11 : Annulation trajet avec passagers ---");
            Passager passager3  = (Passager) auth.creerCompte("Sana Mejri", "sana@mail.com", "pass000", "PASSAGER");
            Date dateTrajet3 = new Date(System.currentTimeMillis() + 48 * 3600 * 1000L);
            Trajet trajet3 = trajetService.proposerTrajet(chauffeur, "Tunis", "Bizerte", dateTrajet3, 3, 12.0);
            MoyenPaiement cb3 = new MoyenPaiement("CARTE", "****5678", passager3);
            reservationService.creerReservation(passager3, trajet3, cb3);
            trajetService.annulerTrajet(chauffeur, trajet3, paiement); // → remboursement 100%
            System.out.println("Statut trajet3 : " + trajet3.getStatut()); // doit afficher ANNULE

            // ---- 12. TEST : Annulation passager > 24h → remboursement total ----
            System.out.println("\n--- TEST 12 : Annulation passager > 24h ---");
            Date dateTrajet4 = new Date(System.currentTimeMillis() + 48 * 3600 * 1000L);
            Trajet trajet4 = trajetService.proposerTrajet(chauffeur, "Tunis", "Monastir", dateTrajet4, 3, 25.0);
            MoyenPaiement cb4 = new MoyenPaiement("PAYPAL", "sana@paypal.com", passager3);
            Reservation res4  = reservationService.creerReservation(passager3, trajet4, cb4);
            reservationService.annulerReservation(passager3, res4); // → remboursement 100% = 25.0 DT

            // ---- 13. TEST : Annulation passager < 24h → remboursement 50% ----
            System.out.println("\n--- TEST 13 : Annulation passager < 24h ---");
            Date dans10h = new Date(System.currentTimeMillis() + 10 * 3600 * 1000L);
            Trajet trajet5 = trajetService.proposerTrajet(chauffeur, "Sousse", "Sfax", dans10h, 3, 30.0);
            MoyenPaiement cb5 = new MoyenPaiement("CARTE", "****9999", passager3);
            Reservation res5  = reservationService.creerReservation(passager3, trajet5, cb5);
            reservationService.annulerReservation(passager3, res5); // → remboursement 50% = 15.0 DT

            // ---- 14. TEST : Capture paiement à la confirmation ----
            System.out.println("\n--- TEST 14 : Capture paiement à la confirmation ---");
            Date dateTrajet6 = new Date(System.currentTimeMillis() + 72 * 3600 * 1000L);
            Trajet trajet6 = trajetService.proposerTrajet(chauffeur, "Tunis", "Gafsa", dateTrajet6, 2, 40.0);
            MoyenPaiement cb6 = new MoyenPaiement("VIREMENT", "RIB-001", passager3);
            Reservation res6  = reservationService.creerReservation(passager3, trajet6, cb6);
            reservationService.confirmerReservation(chauffeur, res6); // → "Capture : 40.0 DT débité"

        } catch (CovoiturageException e) {
            System.err.println("[ERREUR METIER] " + e.getMessage());
        }

        System.out.println("\n===== FIN DES TESTS =====");
    }
}