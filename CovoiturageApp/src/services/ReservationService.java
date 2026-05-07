package services;

import exceptions.CovoiturageException;
import modeles.Chauffeur;
import modeles.MoyenPaiement;
import modeles.Passager;
import modeles.Reservation;
import modeles.Trajet;
import database.Database;

import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;



public class ReservationService {

    private PaiementService paiementService;
    private TrajetService trajetService;
    private NotificationService notificationService;

    public ReservationService(PaiementService paiementService,
                               TrajetService trajetService,
                               NotificationService notificationService) {
        this.paiementService     = paiementService;
        this.trajetService       = trajetService;
        this.notificationService = notificationService;
    }

    /**
     * Crée une réservation pour un passager sur un trajet.
     * Déclenche immédiatement l'autorisation du paiement.
     * INSERT dans la base de données.
     */
    public Reservation creerReservation(Passager passager, Trajet trajet, MoyenPaiement moyen) {
        if (!"OUVERT".equals(trajet.getStatut()) && !"COMPLET".equals(trajet.getStatut()))
            throw new CovoiturageException("Ce trajet n'est pas disponible à la réservation.");
        if (trajet.getNbPlacesDisponibles() <= 0)
            throw new CovoiturageException("Plus aucune place disponible sur ce trajet.");
        if (dejaMisReservation(passager, trajet))
            throw new CovoiturageException("Vous avez déjà une réservation active sur ce trajet.");

        try {
            Connection conn = Database.getConnection();

            // INSERT dans la base de données
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO reservations (passager_id, trajet_id, statut, moyen_paiement) " +
                "VALUES (?,?,?,?)",
                Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, passager.getId());
            ps.setInt(2, trajet.getId());
            ps.setString(3, "EN_ATTENTE");
            ps.setString(4, moyen.getType());
            ps.executeUpdate();

            // Récupérer l'id généré
            ResultSet keys = ps.getGeneratedKeys();
            keys.next();
            int id = keys.getInt(1);

            // Construire l'objet Java
            Reservation reservation = new Reservation(passager, trajet, moyen);
            reservation.setStatut("EN_ATTENTE");

            // Autorisation immédiate du paiement (étape 1)
            paiementService.payer(reservation);

            // Lier au passager et au trajet
            passager.ajouterReservation(reservation);
            trajetService.ajouterPassager(trajet, reservation);

            System.out.println("[RESERVATION] Créée : " + reservation);
            return reservation;

        } catch (SQLException e) {
            throw new CovoiturageException("Erreur base de données : " + e.getMessage());
        }
    }

    /**
     * Confirme une réservation — réservé au chauffeur du trajet.
     * Déclenche la capture effective du paiement (étape 2).
     * UPDATE statut dans la base de données.
     */
    public void confirmerReservation(Chauffeur chauffeur, Reservation reservation) {
        if (!reservation.getTrajet().getChauffeur().equals(chauffeur))
            throw new CovoiturageException("Seul le chauffeur du trajet peut confirmer la réservation.");
        if (!"EN_ATTENTE".equals(reservation.getStatut()))
            throw new CovoiturageException("Cette réservation n'est pas en attente de confirmation.");

        // UPDATE en base de données
        mettreAJourStatut(reservation.getId(), "CONFIRMEE");
        reservation.setStatut("CONFIRMEE");

        // Capture effective du paiement (étape 2)
        paiementService.capturerPaiement(reservation);
        notificationService.notifierReservationConfirmee(
                reservation.getPassager(), reservation.getTrajet());

        System.out.println("[RESERVATION] Confirmée : " + reservation);
    }

    /**
     * Annule une réservation par le passager.
     * Libère la place + remboursement selon règle des 24h.
     * UPDATE statut dans la base de données.
     */
    public void annulerReservation(Passager passager, Reservation reservation) {
        if (!reservation.getPassager().equals(passager))
            throw new CovoiturageException("Vous ne pouvez annuler que vos propres réservations.");
        if ("ANNULEE".equals(reservation.getStatut()) || "REMBOURSEE".equals(reservation.getStatut()))
            throw new CovoiturageException("Cette réservation est déjà annulée.");

        // Remboursement selon règle des 24h (annulation passager → false)
        paiementService.rembourser(reservation, false);

        // UPDATE en base de données
        mettreAJourStatut(reservation.getId(), "ANNULEE");
        reservation.setStatut("ANNULEE");

        // Libérer la place dans le trajet
        trajetService.retirerPassager(reservation.getTrajet(), reservation);

        System.out.println("[RESERVATION] Annulée par le passager : " + reservation.getId());
    }

    /**
     * Rembourse une réservation.
     * annulationChauffeur = true  → 100% remboursé
     * annulationChauffeur = false → selon règle des 24h
     */
    public double rembourserReservation(Reservation reservation, boolean annulationChauffeur) {
        double montant = paiementService.rembourser(reservation, annulationChauffeur);

        // UPDATE en base de données
        mettreAJourStatut(reservation.getId(), "REMBOURSEE");
        reservation.setStatut("REMBOURSEE");

        return montant;
    }

    // ----------------------------------------------------------------
    // Getters — lecture depuis la base de données
    // ----------------------------------------------------------------

    /** Retourne toutes les réservations (pour l'admin). */
    public List<Reservation> getToutesLesReservations() {
        return lireReservations("SELECT * FROM reservations ORDER BY date_reservation DESC");
    }

    /** Retourne les réservations d'un passager spécifique. */
    public List<Reservation> getReservationsDuPassager(Passager passager) {
        return lireReservations(
            "SELECT * FROM reservations WHERE passager_id = " + passager.getId()
            + " ORDER BY date_reservation DESC");
    }

    /** Retourne les réservations d'un trajet spécifique. */
    public List<Reservation> getReservationsDuTrajet(Trajet trajet) {
        return lireReservations(
            "SELECT * FROM reservations WHERE trajet_id = " + trajet.getId());
    }

    // ----------------------------------------------------------------
    // Méthodes privées
    // ----------------------------------------------------------------

    /** Vérifie qu'un passager n'a pas déjà une réservation active sur ce trajet. */
    private boolean dejaMisReservation(Passager passager, Trajet trajet) {
        try {
            Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT id FROM reservations WHERE passager_id = ? AND trajet_id = ? " +
                "AND statut NOT IN ('ANNULEE', 'REMBOURSEE')");
            ps.setInt(1, passager.getId());
            ps.setInt(2, trajet.getId());
            return ps.executeQuery().next(); // true si une ligne existe
        } catch (SQLException e) {
            throw new CovoiturageException("Erreur base de données : " + e.getMessage());
        }
    }

    /** Met à jour le statut d'une réservation dans la base de données. */
    private void mettreAJourStatut(int reservationId, String statut) {
        try {
            Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE reservations SET statut = ? WHERE id = ?");
            ps.setString(1, statut);
            ps.setInt(2, reservationId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new CovoiturageException("Erreur base de données : " + e.getMessage());
        }
    }

    /**
     * Lit les réservations depuis la DB et les convertit en objets Java.
     * Charge le passager et le trajet associés via JOIN.
     */
    private List<Reservation> lireReservations(String sql) {
        List<Reservation> liste = new ArrayList<>();
        try {
            Connection conn = Database.getConnection();
            ResultSet rs = conn.createStatement().executeQuery(sql);

            while (rs.next()) {
                // Charger le passager
                int passagerId = rs.getInt("passager_id");
                PreparedStatement psPassager = conn.prepareStatement(
                    "SELECT * FROM users WHERE id = ?");
                psPassager.setInt(1, passagerId);
                ResultSet rsPassager = psPassager.executeQuery();
                Passager passager = null;
                if (rsPassager.next()) {
                    passager = new Passager(
                        rsPassager.getString("nom"),
                        rsPassager.getString("email"),
                        rsPassager.getString("password"));
                    passager.setId(rsPassager.getInt("id"));   // apply real DB id
                    passager.setStatut(rsPassager.getString("statut"));
                }

                // Charger le trajet
                int trajetId = rs.getInt("trajet_id");
                PreparedStatement psTrajet = conn.prepareStatement(
                    "SELECT t.*, u.nom as c_nom, u.email as c_email, u.password as c_pass, u.statut as c_statut " +
                    "FROM trajets t JOIN users u ON t.chauffeur_id = u.id WHERE t.id = ?");
                psTrajet.setInt(1, trajetId);
                ResultSet rsTrajet = psTrajet.executeQuery();
                Trajet trajet = null;
                if (rsTrajet.next()) {
                    Chauffeur chauffeur = new Chauffeur(
                        rsTrajet.getString("c_nom"),
                        rsTrajet.getString("c_email"),
                        rsTrajet.getString("c_pass"));
                    chauffeur.setStatut(rsTrajet.getString("c_statut"));

                    trajet = new Trajet(
                        rsTrajet.getString("depart"),
                        rsTrajet.getString("destination"),
                        new Date(rsTrajet.getTimestamp("date_trajet").getTime()),
                        rsTrajet.getInt("nb_places"),
                        rsTrajet.getDouble("prix"),
                        chauffeur);
                    trajet.setId(rsTrajet.getInt("id"));   // apply real DB id
                    trajet.setStatut(rsTrajet.getString("statut"));
                }

                // Construire la réservation
                MoyenPaiement moyen = new MoyenPaiement(
                    rs.getString("moyen_paiement"), "****", passager);
                Reservation reservation = new Reservation(passager, trajet, moyen);
                reservation.setId(rs.getInt("id"));   // apply real DB id
                reservation.setStatut(rs.getString("statut"));
                liste.add(reservation);
            }
        } catch (SQLException e) {
            throw new CovoiturageException("Erreur base de données : " + e.getMessage());
        }
        return liste;
    }
}