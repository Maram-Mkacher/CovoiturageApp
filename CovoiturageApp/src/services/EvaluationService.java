package services;

import modeles.*;
import database.Database;
import exceptions.CovoiturageException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EvaluationService {

    /**
     * Permet à un passager de noter un chauffeur.
     * INSERT dans la base de données + recalcul de la moyenne.
     */
    public Evaluation evaluerChauffeur(Passager passager, Chauffeur chauffeur,
                                        double note, String commentaire) {
        if (note < 1.0 || note > 5.0)
            throw new CovoiturageException("La note doit être entre 1 et 5.");

        try {
            Connection conn = Database.getConnection();

            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO evaluations (note, commentaire, passager_id, chauffeur_id) " +
                "VALUES (?,?,?,?)",
                Statement.RETURN_GENERATED_KEYS);
            ps.setDouble(1, note);
            ps.setString(2, commentaire);
            ps.setInt(3, passager.getId());
            ps.setInt(4, chauffeur.getId());
            ps.executeUpdate();

            Evaluation evaluation = new Evaluation(note, commentaire, passager, chauffeur);

            double nouvelleMoyenne = calculerMoyenne(chauffeur);
            chauffeur.setNote(nouvelleMoyenne);

            System.out.println("[EVALUATION] " + passager.getNom() + " a noté "
                    + chauffeur.getNom() + " : " + note + "/5 → moyenne : " + nouvelleMoyenne);

            return evaluation;

        } catch (SQLException e) {
            throw new CovoiturageException("Erreur base de données : " + e.getMessage());
        }
    }

    /**
     * Retourne la moyenne des notes d'un chauffeur depuis la DB.
     */
    public double consulterNotesChauffeur(Chauffeur chauffeur) {
        return calculerMoyenne(chauffeur);
    }

    /**
     * Retourne toutes les évaluations d'un chauffeur depuis la DB.
     */
    public List<Evaluation> getEvaluationsDuChauffeur(Chauffeur chauffeur) {
        List<Evaluation> liste = new ArrayList<>();
        try {
            Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT e.*, u.nom as p_nom, u.email as p_email, u.password as p_pass " +
                "FROM evaluations e JOIN users u ON e.passager_id = u.id " +
                "WHERE e.chauffeur_id = ? ORDER BY e.date_eval DESC");
            ps.setInt(1, chauffeur.getId());
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Passager passager = new Passager(
                    rs.getString("p_nom"),
                    rs.getString("p_email"),
                    rs.getString("p_pass"));
                liste.add(new Evaluation(
                    rs.getDouble("note"),
                    rs.getString("commentaire"),
                    passager, chauffeur));
            }
        } catch (SQLException e) {
            throw new CovoiturageException("Erreur base de données : " + e.getMessage());
        }
        return liste;
    }

    // ----------------------------------------------------------------
    // Méthode privée — AVG() directement en SQL
    // ----------------------------------------------------------------
    private double calculerMoyenne(Chauffeur chauffeur) {
        try {
            Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT AVG(note) as moyenne FROM evaluations WHERE chauffeur_id = ?");
            ps.setInt(1, chauffeur.getId());
            ResultSet rs = ps.executeQuery();

            if (rs.next() && rs.getObject("moyenne") != null)
                return Math.round(rs.getDouble("moyenne") * 10.0) / 10.0;
            return 0.0;

        } catch (SQLException e) {
            throw new CovoiturageException("Erreur base de données : " + e.getMessage());
        }
    }
}