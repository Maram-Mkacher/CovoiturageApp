package services;

import exceptions.CovoiturageException;
import modeles.Chauffeur;
import modeles.Reservation;
import modeles.Trajet;
import modeles.Vehicule;
import database.Database;

import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;



public class TrajetService {

    private NotificationService notificationService;

    public TrajetService(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    public Trajet proposerTrajet(Chauffeur chauffeur, String depart, String destination,
                                  Date date, int nbPlaces, double prix) {
        if (chauffeur.getVehicule() == null)
            throw new CovoiturageException("Le chauffeur doit avoir un véhicule avant de proposer un trajet.");
        if (nbPlaces <= 0)
            throw new CovoiturageException("Le nombre de places doit être supérieur à 0.");
        if (prix < 0)
            throw new CovoiturageException("Le prix ne peut pas être négatif.");
        if (date.before(new Date()))
            throw new CovoiturageException("La date du trajet ne peut pas être dans le passé.");

        try {
            Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO trajets (depart, destination, date_trajet, nb_places, " +
                "nb_places_disponibles, prix, statut, chauffeur_id) VALUES (?,?,?,?,?,?,?,?)",
                Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, depart);
            ps.setString(2, destination);
            ps.setTimestamp(3, new Timestamp(date.getTime()));
            ps.setInt(4, nbPlaces);
            ps.setInt(5, nbPlaces);
            ps.setDouble(6, prix);
            ps.setString(7, "OUVERT");
            ps.setInt(8, chauffeur.getId());
            ps.executeUpdate();

            Trajet trajet = new Trajet(depart, destination, date, nbPlaces, prix, chauffeur);
            chauffeur.ajouterTrajet(trajet);
            System.out.println("[TRAJET] Nouveau trajet proposé : " + trajet);
            return trajet;

        } catch (SQLException e) {
            throw new CovoiturageException("Erreur base de données : " + e.getMessage());
        }
    }

    public void annulerTrajet(Chauffeur chauffeur, Trajet trajet, PaiementService paiementService) {
        if (!trajet.getChauffeur().equals(chauffeur))
            throw new CovoiturageException("Seul le chauffeur du trajet peut l'annuler.");
        if ("CLOS".equals(trajet.getStatut()) || "ANNULE".equals(trajet.getStatut()))
            throw new CovoiturageException("Ce trajet est déjà clos ou annulé.");

        List<Reservation> reservationsActives = getReservationsActives(trajet);

        if (reservationsActives.isEmpty()) {
            mettreAJourStatut(trajet.getId(), "ANNULE");
            trajet.setStatut("ANNULE");
            System.out.println("[TRAJET] Annulé sans réservation : " + trajet);
            return;
        }

        boolean moinsDe24h = calculerHeuresAvantDepart(trajet) < 24;
        for (Reservation r : reservationsActives) {
            paiementService.rembourser(r, true);
            notificationService.notifierAnnulationChauffeur(r.getPassager(), trajet);
            mettreAJourStatutReservation(r.getId(), "ANNULEE");
            r.setStatut("ANNULEE");
        }

        if (moinsDe24h) {
            double penalite = Math.round(trajet.getPrix() * 0.20 * reservationsActives.size() * 100.0) / 100.0;
            System.out.println("[TRAJET] Pénalité chauffeur : " + penalite + " DT");
        }

        mettreAJourStatut(trajet.getId(), "ANNULE");
        trajet.setStatut("ANNULE");
        System.out.println("[TRAJET] Trajet annulé avec " + reservationsActives.size() + " réservation(s) remboursée(s).");
    }

    public void ajouterPassager(Trajet trajet, Reservation reservation) {
        verifierTrajetOuvert(trajet);
        if (!verifierDisponibilite(trajet))
            throw new CovoiturageException("Le trajet est complet, impossible d'ajouter un passager.");

        decrementerPlace(trajet.getId());
        trajet.ajouterReservation(reservation);

        if ("COMPLET".equals(trajet.getStatut()))
            notificationService.notifierTrajetComplet(trajet.getChauffeur(), trajet);

        System.out.println("[TRAJET] Passager ajouté : " + reservation.getPassager().getNom()
                + " | Places restantes : " + trajet.getNbPlacesDisponibles());
    }

    public void retirerPassager(Trajet trajet, Reservation reservation) {
        if ("CLOS".equals(trajet.getStatut()) || "ANNULE".equals(trajet.getStatut()))
            throw new CovoiturageException("Impossible de modifier un trajet clos ou annulé.");

        incrementerPlace(trajet.getId());
        trajet.retirerReservation(reservation);

        if ("COMPLET".equals(trajet.getStatut())) {
            mettreAJourStatut(trajet.getId(), "OUVERT");
            trajet.setStatut("OUVERT");
        }

        System.out.println("[TRAJET] Passager retiré : " + reservation.getPassager().getNom());
    }

    public void cloreTrajet(Chauffeur chauffeur, Trajet trajet) {
        if (!trajet.getChauffeur().equals(chauffeur))
            throw new CovoiturageException("Seul le chauffeur du trajet peut le clore.");
        if ("CLOS".equals(trajet.getStatut()))
            throw new CovoiturageException("Le trajet est déjà clos.");

        mettreAJourStatut(trajet.getId(), "CLOS");
        trajet.setStatut("CLOS");

        for (Reservation r : trajet.getReservations())
            notificationService.notifierTrajetClos(r.getPassager(), trajet);

        System.out.println("[TRAJET] Trajet clos : " + trajet);
    }

    // ---- Getters depuis la DB ----

    public List<Trajet> getTousLesTrajets() {
        return lireTrajets("SELECT * FROM trajets ORDER BY date_trajet");
    }

    public List<Trajet> getTrajetsOuverts() {
        return lireTrajets("SELECT * FROM trajets WHERE statut = 'OUVERT' ORDER BY date_trajet");
    }

    public List<Trajet> getTrajetsDuChauffeur(int chauffeurId) {
        return lireTrajets("SELECT * FROM trajets WHERE chauffeur_id = " + chauffeurId + " ORDER BY date_trajet");
    }

    // ---- Méthodes privées logique métier ----

    private void verifierTrajetOuvert(Trajet trajet) {
        if (!"OUVERT".equals(trajet.getStatut()) && !"COMPLET".equals(trajet.getStatut()))
            throw new CovoiturageException("Le trajet n'est pas disponible (statut : " + trajet.getStatut() + ").");
    }

    private boolean verifierDisponibilite(Trajet trajet) {
        return trajet.getNbPlacesDisponibles() > 0;
    }

    private long calculerHeuresAvantDepart(Trajet trajet) {
        long diff = trajet.getDate().getTime() - new Date().getTime();
        return diff / (1000 * 60 * 60);
    }

    private List<Reservation> getReservationsActives(Trajet trajet) {
        List<Reservation> actives = new ArrayList<>();
        for (Reservation r : trajet.getReservations())
            if (!"ANNULEE".equals(r.getStatut()) && !"REMBOURSEE".equals(r.getStatut()))
                actives.add(r);
        return actives;
    }

    // ---- Méthodes privées base de données ----

    private void mettreAJourStatut(int trajetId, String statut) {
        try {
            Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE trajets SET statut = ? WHERE id = ?");
            ps.setString(1, statut);
            ps.setInt(2, trajetId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new CovoiturageException("Erreur base de données : " + e.getMessage());
        }
    }

    private void mettreAJourStatutReservation(int reservationId, String statut) {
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

    void decrementerPlace(int trajetId) {
        try {
            Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE trajets SET nb_places_disponibles = nb_places_disponibles - 1 " +
                "WHERE id = ? AND nb_places_disponibles > 0");
            ps.setInt(1, trajetId);
            ps.executeUpdate();

            // Vérifier si COMPLET
            PreparedStatement check = conn.prepareStatement(
                "SELECT nb_places_disponibles FROM trajets WHERE id = ?");
            check.setInt(1, trajetId);
            ResultSet rs = check.executeQuery();
            if (rs.next() && rs.getInt(1) == 0)
                mettreAJourStatut(trajetId, "COMPLET");

        } catch (SQLException e) {
            throw new CovoiturageException("Erreur base de données : " + e.getMessage());
        }
    }

    private void incrementerPlace(int trajetId) {
        try {
            Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE trajets SET nb_places_disponibles = nb_places_disponibles + 1 WHERE id = ?");
            ps.setInt(1, trajetId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new CovoiturageException("Erreur base de données : " + e.getMessage());
        }
    }

    private List<Trajet> lireTrajets(String sql) {
        List<Trajet> liste = new ArrayList<>();
        try {
            Connection conn = Database.getConnection();
            ResultSet rs = conn.createStatement().executeQuery(sql);
            while (rs.next()) {
                // Charger le chauffeur
                int chauffeurId = rs.getInt("chauffeur_id");
                PreparedStatement psChauffeur = conn.prepareStatement(
                    "SELECT * FROM users WHERE id = ?");
                psChauffeur.setInt(1, chauffeurId);
                ResultSet rsChauffeur = psChauffeur.executeQuery();

                Chauffeur chauffeur = null;
                if (rsChauffeur.next()) {
                    chauffeur = new Chauffeur(
                        rsChauffeur.getString("nom"),
                        rsChauffeur.getString("email"),
                        rsChauffeur.getString("password"));
                    chauffeur.setId(chauffeurId);   // apply real DB id
                    chauffeur.setStatut(rsChauffeur.getString("statut"));

                    // Charger le véhicule
                    PreparedStatement psVehicule = conn.prepareStatement(
                        "SELECT * FROM vehicules WHERE chauffeur_id = ?");
                    psVehicule.setInt(1, chauffeurId);
                    ResultSet rsVehicule = psVehicule.executeQuery();
                    if (rsVehicule.next()) {
                        chauffeur.setVehicule(new Vehicule(
                            rsVehicule.getString("marque"),
                            rsVehicule.getString("modele"),
                            rsVehicule.getString("immatriculation")));
                    }
                }

                // Construire le trajet
                Trajet trajet = new Trajet(
                    rs.getString("depart"),
                    rs.getString("destination"),
                    new Date(rs.getTimestamp("date_trajet").getTime()),
                    rs.getInt("nb_places"),
                    rs.getDouble("prix"),
                    chauffeur);
                trajet.setId(rs.getInt("id"));   // apply real DB id
                trajet.setStatut(rs.getString("statut"));
                liste.add(trajet);
            }
        } catch (SQLException e) {
            throw new CovoiturageException("Erreur base de données : " + e.getMessage());
        }
        return liste;
    }
}