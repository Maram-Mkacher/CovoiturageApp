package services;

import modeles.*;
import exceptions.CovoiturageException;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;
import database.Database;


public class AuthService {

    private int tentativesEchouees = 0;
    private static final int MAX_TENTATIVES = 3;

    // ----------------------------------------------------------------
    // creerCompte() — insère dans la base de données
    // ----------------------------------------------------------------
    public User creerCompte(String nom, String email, String password, String type) {
        if (nom == null || nom.isBlank() || email == null || email.isBlank()
                || password == null || password.length() < 4) {
            throw new CovoiturageException("Informations invalides. Vérifiez nom, email et mot de passe (min 4 caractères).");
        }

        try {
            Connection conn = Database.getConnection();

            // Vérifier si email existe déjà
            PreparedStatement check = conn.prepareStatement(
                "SELECT id FROM users WHERE email = ?");
            check.setString(1, email);
            if (check.executeQuery().next())
                throw new CovoiturageException("Un compte avec cet email existe déjà : " + email);

            // Insérer dans la DB
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO users (nom, email, password, statut, type) VALUES (?,?,?,?,?)",
                Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, nom);
            ps.setString(2, email);
            ps.setString(3, password);
            ps.setString(4, "ACTIF");
            ps.setString(5, type.toUpperCase());
            ps.executeUpdate();

            // Récupérer l'id généré automatiquement
            ResultSet keys = ps.getGeneratedKeys();
            keys.next();
            int id = keys.getInt(1);

            // Construire l'objet Java
            User user = construireUser(id, nom, email, password, "ACTIF", type);
            System.out.println("[AUTH] Compte créé : " + user);
            return user;

        } catch (SQLException e) {
            throw new CovoiturageException("Erreur base de données : " + e.getMessage());
        }
    }

    // ----------------------------------------------------------------
    // modifierCompte() — UPDATE dans la base de données
    // ----------------------------------------------------------------
    public void modifierCompte(User user, String nouveauNom, String nouvelEmail) {
        verifierActif(user);

        try {
            Connection conn = Database.getConnection();

            if (nouveauNom != null && !nouveauNom.isBlank()) {
                PreparedStatement ps = conn.prepareStatement(
                    "UPDATE users SET nom = ? WHERE id = ?");
                ps.setString(1, nouveauNom);
                ps.setInt(2, user.getId());
                ps.executeUpdate();
                user.setNom(nouveauNom);
            }

            if (nouvelEmail != null && !nouvelEmail.isBlank()
                    && !nouvelEmail.equals(user.getEmail())) {
                // Vérifier que le nouvel email n'existe pas déjà
                PreparedStatement check = conn.prepareStatement(
                    "SELECT id FROM users WHERE email = ?");
                check.setString(1, nouvelEmail);
                if (check.executeQuery().next())
                    throw new CovoiturageException("Cet email est déjà utilisé.");

                PreparedStatement ps = conn.prepareStatement(
                    "UPDATE users SET email = ? WHERE id = ?");
                ps.setString(1, nouvelEmail);
                ps.setInt(2, user.getId());
                ps.executeUpdate();
                user.setEmail(nouvelEmail);
            }

            System.out.println("[AUTH] Compte modifié : " + user);

        } catch (SQLException e) {
            throw new CovoiturageException("Erreur base de données : " + e.getMessage());
        }
    }

    // ----------------------------------------------------------------
    // authentifier() — SELECT depuis la base de données
    // ----------------------------------------------------------------
    public User authentifier(String email, String password) {
        try {
            Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM users WHERE email = ?");
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();

            if (!rs.next())
                throw new CovoiturageException("Aucun compte trouvé pour : " + email);

            String statut = rs.getString("statut");
            if ("SUSPENDU".equals(statut) || "BLOQUE".equals(statut))
                throw new CovoiturageException("Compte " + statut.toLowerCase() + " : " + rs.getString("nom"));

            if (!rs.getString("password").equals(password)) {
                tentativesEchouees++;
                if (tentativesEchouees >= MAX_TENTATIVES) {
                    bloquerUtilisateurById(rs.getInt("id"));
                    throw new CovoiturageException("Compte bloqué après " + MAX_TENTATIVES + " tentatives échouées.");
                }
                throw new CovoiturageException("Mot de passe incorrect. Tentatives restantes : "
                        + (MAX_TENTATIVES - tentativesEchouees));
            }

            tentativesEchouees = 0;
            User user = construireUser(
                rs.getInt("id"), rs.getString("nom"),
                rs.getString("email"), rs.getString("password"),
                rs.getString("statut"), rs.getString("type"));

            System.out.println("[AUTH] Connexion réussie : " + user.getNom());
            return user;

        } catch (SQLException e) {
            throw new CovoiturageException("Erreur base de données : " + e.getMessage());
        }
    }

    // ----------------------------------------------------------------
    // deconnecter()
    // ----------------------------------------------------------------
    public void deconnecter(User user) {
        System.out.println("[AUTH] Déconnexion de : " + user.getNom());
    }

    // ----------------------------------------------------------------
    // suspendreCompte() — UPDATE statut dans la DB
    // ----------------------------------------------------------------
    public void suspendreCompte(Admin admin, User cible) {
        changerStatut(cible.getId(), "SUSPENDU");
        cible.setStatut("SUSPENDU");
        cible.notifierEmail("Compte suspendu",
                "Votre compte a été suspendu par un administrateur.");
        System.out.println("[AUTH] Compte suspendu : " + cible.getNom());
    }

    // ----------------------------------------------------------------
    // bloquerUtilisateur() — UPDATE statut dans la DB
    // ----------------------------------------------------------------
    public void bloquerUtilisateur(User user) {
        changerStatut(user.getId(), "BLOQUE");
        user.setStatut("BLOQUE");
        user.notifierEmail("Compte bloqué",
                "Votre compte a été bloqué suite à des tentatives de connexion répétées.");
        System.out.println("[AUTH] Compte bloqué : " + user.getNom());
    }

    // ----------------------------------------------------------------
    // getUtilisateurs() — SELECT tous les users depuis la DB
    // ----------------------------------------------------------------
    public Map<String, User> getUtilisateurs() {
        Map<String, User> map = new HashMap<>();
        try {
            Connection conn = Database.getConnection();
            ResultSet rs = conn.createStatement()
                    .executeQuery("SELECT * FROM users ORDER BY id");
            while (rs.next()) {
                User u = construireUser(
                    rs.getInt("id"), rs.getString("nom"),
                    rs.getString("email"), rs.getString("password"),
                    rs.getString("statut"), rs.getString("type"));
                map.put(u.getEmail(), u);
            }
        } catch (SQLException e) {
            throw new CovoiturageException("Erreur base de données : " + e.getMessage());
        }
        return map; // copie défensive — nouvelle Map construite
    }

    // ----------------------------------------------------------------
    // getUtilisateur() — SELECT un user par son ID
    // ----------------------------------------------------------------
    public User getUtilisateur(int userId) {
        try {
            Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM users WHERE id = ?");
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return construireUser(
                    rs.getInt("id"), rs.getString("nom"),
                    rs.getString("email"), rs.getString("password"),
                    rs.getString("statut"), rs.getString("type"));
            }
        } catch (SQLException e) {
            throw new CovoiturageException("Erreur base de données : " + e.getMessage());
        }
        return null;
    }

    // ----------------------------------------------------------------
    // Méthodes privées
    // ----------------------------------------------------------------

    /** Vérifie que le compte est actif avant toute opération. */
    private void verifierActif(User user) {
        if ("SUSPENDU".equals(user.getStatut()) || "BLOQUE".equals(user.getStatut()))
            throw new CovoiturageException("Compte " + user.getStatut().toLowerCase()
                    + " : " + user.getNom());
    }

    /** Change le statut d'un utilisateur directement par son ID. */
    private void changerStatut(int userId, String statut) {
        try {
            Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE users SET statut = ? WHERE id = ?");
            ps.setString(1, statut);
            ps.setInt(2, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new CovoiturageException("Erreur base de données : " + e.getMessage());
        }
    }

    /** Bloque un utilisateur par ID (utilisé lors des tentatives échouées). */
    private void bloquerUtilisateurById(int userId) {
        changerStatut(userId, "BLOQUE");
        System.out.println("[AUTH] Compte bloqué automatiquement : id=" + userId);
    }

    /**
     * Construit l'objet Java User/Passager/Chauffeur/Admin
     * à partir des données lues depuis la base de données.
     */
    private User construireUser(int id, String nom, String email,
                                 String password, String statut, String type) {
        User user = switch (type.toUpperCase()) {
            case "CHAUFFEUR" -> new Chauffeur(nom, email, password);
            case "ADMIN"     -> new Admin(nom, email, password);
            default          -> new Passager(nom, email, password);
        };
        user.setId(id);      // CRITICAL: override the Java auto-increment with the real DB id
        user.setStatut(statut);
        return user;
    }
}