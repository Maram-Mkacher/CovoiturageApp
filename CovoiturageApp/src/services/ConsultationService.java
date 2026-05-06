package services;

import modeles.*;
import database.Database;
import exceptions.CovoiturageException;
import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;



public class ConsultationService {

    private TrajetService trajetService;
    private ReservationService reservationService;

    public ConsultationService(TrajetService trajetService, ReservationService reservationService) {
        this.trajetService       = trajetService;
        this.reservationService  = reservationService;
    }

    /**
     * Retourne tous les trajets ouverts (pour un passager).
     * Délègue à TrajetService qui lit depuis la DB.
     */
    public List<Trajet> getTrajets() {
        return trajetService.getTrajetsOuverts();
    }

    /**
     * Recherche des trajets par départ et/ou destination.
     * SELECT direct en base de données avec LIKE.
     */
    public List<Trajet> rechercherTrajets(String depart, String destination) {
        List<Trajet> resultats = new ArrayList<>();
        try {
            Connection conn = Database.getConnection();

            // Construction dynamique de la requête selon les filtres
            StringBuilder sql = new StringBuilder(
                "SELECT t.*, u.nom as c_nom, u.email as c_email, " +
                "u.password as c_pass, u.statut as c_statut " +
                "FROM trajets t JOIN users u ON t.chauffeur_id = u.id " +
                "WHERE t.statut = 'OUVERT'");

            if (depart != null && !depart.isBlank())
                sql.append(" AND t.depart LIKE '%").append(depart).append("%'");
            if (destination != null && !destination.isBlank())
                sql.append(" AND t.destination LIKE '%").append(destination).append("%'");

            sql.append(" ORDER BY t.date_trajet");

            ResultSet rs = conn.createStatement().executeQuery(sql.toString());
            while (rs.next()) {
                Chauffeur chauffeur = new Chauffeur(
                    rs.getString("c_nom"),
                    rs.getString("c_email"),
                    rs.getString("c_pass"));
                chauffeur.setStatut(rs.getString("c_statut"));

                Trajet trajet = new Trajet(
                    rs.getString("depart"),
                    rs.getString("destination"),
                    new Date(rs.getTimestamp("date_trajet").getTime()),
                    rs.getInt("nb_places"),
                    rs.getDouble("prix"),
                    chauffeur);
                trajet.setStatut(rs.getString("statut"));
                resultats.add(trajet);
            }
        } catch (SQLException e) {
            throw new CovoiturageException("Erreur base de données : " + e.getMessage());
        }
        return resultats;
    }

    /**
     * Retourne les réservations d'un passager spécifique.
     * Délègue à ReservationService qui lit depuis la DB.
     */
    public List<Reservation> getReservations(Passager passager) {
        return reservationService.getReservationsDuPassager(passager);
    }

    /**
     * Retourne toutes les réservations (pour l'Admin).
     * Délègue à ReservationService qui lit depuis la DB.
     */
    public List<Reservation> getToutesReservations() {
        return reservationService.getToutesLesReservations();
    }

    /**
     * Retourne tous les véhicules depuis la base de données.
     * SELECT direct dans la table vehicules.
     */
    public List<Vehicule> getVehicules() {
        List<Vehicule> vehicules = new ArrayList<>();
        try {
            Connection conn = Database.getConnection();
            ResultSet rs = conn.createStatement()
                .executeQuery("SELECT * FROM vehicules ORDER BY id");
            while (rs.next()) {
                vehicules.add(new Vehicule(
                    rs.getString("marque"),
                    rs.getString("modele"),
                    rs.getString("immatriculation")));
            }
        } catch (SQLException e) {
            throw new CovoiturageException("Erreur base de données : " + e.getMessage());
        }
        return vehicules; // nouvelle liste = copie défensive
    }

    /**
     * Retourne les moyens de paiement utilisés par un passager.
     * SELECT depuis les réservations du passager.
     */
    public List<MoyenPaiement> getMoyenPaiement(Passager passager) {
        List<MoyenPaiement> moyens = new ArrayList<>();
        try {
            Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT DISTINCT moyen_paiement FROM reservations " +
                "WHERE passager_id = ? AND moyen_paiement IS NOT NULL");
            ps.setInt(1, passager.getId());
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                moyens.add(new MoyenPaiement(
                    rs.getString("moyen_paiement"), "****", passager));
            }
        } catch (SQLException e) {
            throw new CovoiturageException("Erreur base de données : " + e.getMessage());
        }
        return moyens; // nouvelle liste = copie défensive
    }
}