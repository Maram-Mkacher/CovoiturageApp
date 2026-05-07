// import com.sun.net.httpserver.HttpServer;
// import com.sun.net.httpserver.HttpHandler;
// import com.sun.net.httpserver.HttpExchange;
// import java.io.*;
// import java.net.InetSocketAddress;
// import java.net.URLDecoder;
// import java.nio.charset.StandardCharsets;
// import java.nio.file.Files;
// import java.nio.file.Paths;
// import java.util.*;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import services.NotificationService;
import services.PaiementService;
import services.TrajetService;
import services.ReservationService;
import services.AuthService;
import services.EvaluationService;
import services.ConsultationService;
import exceptions.CovoiturageException;
import modeles.Chauffeur;
import modeles.Passager;
import modeles.Reservation;
import modeles.Trajet;
import modeles.Vehicule;
import modeles.MoyenPaiement;
import modeles.User;
import modeles.Admin;

public class Serveur {

    // ---- Services partagés (singleton) ----
    static NotificationService notif          = new NotificationService();
    static PaiementService paiement           = new PaiementService(notif);
    static TrajetService trajetService        = new TrajetService(notif);
    static ReservationService reservationService = new ReservationService(paiement, trajetService, notif);
    static AuthService auth                   = new AuthService();
    static EvaluationService evaluation       = new EvaluationService();
    static ConsultationService consultation   = new ConsultationService(trajetService, reservationService);

    // Utilisateur connecté (session simple)
    static User userConnecte = null;

    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        System.out.println("[INFO] Enregistrement des routes...");
server.createContext("/logout",            new LogoutHandler());
System.out.println("✓ Route /logout enregistrée");

server.createContext("/login",             new LoginHandler());
System.out.println("✓ Route /login enregistrée");

server.createContext("/inscription",       new InscriptionHandler());
System.out.println("✓ Route /inscription enregistrée");

server.createContext("/trajets",           new TrajetsHandler());
System.out.println("✓ Route /trajets enregistrée");

server.createContext("/reserver",          new ReserverHandler());
System.out.println("✓ Route /reserver enregistrée");

server.createContext("/proposer",          new ProposerHandler());
System.out.println("✓ Route /proposer enregistrée");

server.createContext("/vehicule",          new VehiculeHandler());
System.out.println("✓ Route /vehicule enregistrée");

server.createContext("/admin",             new AdminHandler());
System.out.println("✓ Route /admin enregistrée");

server.createContext("/admin/suspendre",   new SuspendreCompteHandler());
System.out.println("✓ Route /admin/suspendre enregistrée");

server.createContext("/admin/bloquer",     new BloquerCompteHandler());
System.out.println("✓ Route /admin/bloquer enregistrée");

server.createContext("/admin/modifier",    new ModifierCompteHandler());
System.out.println("✓ Route /admin/modifier enregistrée");

server.createContext("/evaluer",           new EvaluerHandler());
System.out.println("✓ Route /evaluer enregistrée");

server.createContext("/annuler",           new AnnulerReservationHandler());
System.out.println("✓ Route /annuler enregistrée");

server.createContext("/",                  exchange -> {
    try {
        String path = exchange.getRequestURI().getPath();
        if (path.equals("/") || path.isEmpty()) {
            redirect(exchange, "/login");
        } else {
            // Unknown path — redirect to login
            redirect(exchange, "/login");
        }
    } catch (Exception e) { e.printStackTrace(); }
});
System.out.println("✓ Route / (catch-all) enregistrée");

        server.setExecutor(null);
        server.start();
        System.out.println("Serveur démarré sur http://localhost:8080");
    }



    // ----------------------------------------------------------------
    // Utilitaires
    // ----------------------------------------------------------------
    static Map<String, String> parseForm(HttpExchange ex) throws Exception {
        InputStreamReader isr = new InputStreamReader(ex.getRequestBody(), StandardCharsets.UTF_8);
        BufferedReader br = new BufferedReader(isr);
        String body = br.readLine();
        Map<String, String> params = new HashMap<>();
        if (body == null) return params;
        for (String pair : body.split("&")) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2)
                params.put(kv[0], URLDecoder.decode(kv[1], "UTF-8"));
        }
        return params;
    }

    static void redirect(HttpExchange ex, String url) throws Exception {
        ex.getResponseHeaders().set("Location", url);
        ex.sendResponseHeaders(302, -1);
        ex.close();
    }

    static void sendHtml(HttpExchange ex, String html) throws Exception {
        byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
        ex.sendResponseHeaders(200, bytes.length);
        ex.getResponseBody().write(bytes);
        ex.close();
    }

    static String getMessage(HttpExchange ex) {
        String query = ex.getRequestURI().getQuery();
        if (query == null) return "";
        for (String p : query.split("&")) {
            String[] kv = p.split("=", 2);
            if (kv.length == 2 && kv[0].equals("msg"))
                try { return URLDecoder.decode(kv[1], "UTF-8"); } catch (Exception e) {}
        }
        return "";
    }

    // ----------------------------------------------------------------
    // Handler : fichiers statiques (HTML/CSS)
    // ----------------------------------------------------------------
    static class FichierHandler implements HttpHandler {
        public void handle(HttpExchange ex) throws IOException {
            try { redirect(ex, "/login"); } catch (Exception e) {}
        }
    }

    // ----------------------------------------------------------------
    // Handler : Login
    // ----------------------------------------------------------------
    static class LoginHandler implements HttpHandler {
        public void handle(HttpExchange ex) throws IOException {
            try {
                if (ex.getRequestMethod().equals("POST")) {
                    Map<String, String> p = parseForm(ex);
                    String email = p.get("email");
                    String pass  = p.get("password");
                    try {
                        userConnecte = auth.authentifier(email, pass);

                        // If chauffeur, reload their vehicule from DB
                        if (userConnecte instanceof Chauffeur) {
                            try {
                                java.sql.Connection conn = database.Database.getConnection();
                                java.sql.PreparedStatement ps = conn.prepareStatement(
                                    "SELECT * FROM vehicules WHERE chauffeur_id = ?");
                                ps.setInt(1, userConnecte.getId());
                                java.sql.ResultSet rs = ps.executeQuery();
                                if (rs.next()) {
                                    ((Chauffeur) userConnecte).setVehicule(new Vehicule(
                                        rs.getString("marque"),
                                        rs.getString("modele"),
                                        rs.getString("immatriculation")));
                                }
                            } catch (java.sql.SQLException ignored) {}
                        }

                        if (userConnecte instanceof Admin)    redirect(ex, "/admin");
                        else if (userConnecte instanceof Chauffeur) redirect(ex, "/proposer");
                        else redirect(ex, "/trajets");
                    } catch (CovoiturageException e) {
                        redirect(ex, "/login?msg=" + e.getMessage().replace(" ", "+"));
                    }
                } else {
                    String msg = getMessage(ex);
                    sendHtml(ex, Pages.login(msg));
                }
            } catch (Exception e) { e.printStackTrace(); }
        }
    }

    // ----------------------------------------------------------------
    // Handler : Inscription
    // ----------------------------------------------------------------
    static class InscriptionHandler implements HttpHandler {
        public void handle(HttpExchange ex) throws IOException {
            try {
                if (ex.getRequestMethod().equals("POST")) {
                    Map<String, String> p = parseForm(ex);
                    try {
                        auth.creerCompte(p.get("nom"), p.get("email"), p.get("password"), p.get("type"));
                        redirect(ex, "/login?msg=Compte+créé+avec+succès,+connectez-vous");
                    } catch (CovoiturageException e) {
                        redirect(ex, "/login?msg=" + e.getMessage().replace(" ", "+"));
                    }
                } else {
                    sendHtml(ex, Pages.inscription());
                }
            } catch (Exception e) { e.printStackTrace(); }
        }
    }

    // ----------------------------------------------------------------
    // Handler : Logout
    // ----------------------------------------------------------------
    static class LogoutHandler implements HttpHandler {
        public void handle(HttpExchange ex) throws IOException {
            try {
                if (userConnecte != null) auth.deconnecter(userConnecte);
                userConnecte = null;
                redirect(ex, "/login");
            } catch (Exception e) { e.printStackTrace(); }
        }
    }

    // ----------------------------------------------------------------
    // Handler : Trajets (Passager)
    // ----------------------------------------------------------------
    static class TrajetsHandler implements HttpHandler {
        public void handle(HttpExchange ex) throws IOException {
            try {
                if (userConnecte == null) { redirect(ex, "/login"); return; }
                String msg = getMessage(ex);
                List<Trajet> trajets = consultation.getTrajets();
                List<Reservation> mesRes = (userConnecte instanceof Passager)
                        ? consultation.getReservations((Passager) userConnecte)
                        : new ArrayList<>();
                sendHtml(ex, Pages.trajets(userConnecte, trajets, mesRes, msg));
            } catch (Exception e) { e.printStackTrace(); }
        }
    }

    // ----------------------------------------------------------------
    // Handler : Réserver
    // ----------------------------------------------------------------
    static class ReserverHandler implements HttpHandler {
        public void handle(HttpExchange ex) throws IOException {
            try {
                if (!(userConnecte instanceof Passager)) { redirect(ex, "/login"); return; }
                if (ex.getRequestMethod().equals("POST")) {
                    Map<String, String> p = parseForm(ex);
                    int trajetId = Integer.parseInt(p.get("trajetId"));
                    String typePaiement = p.get("paiement");
                    Passager passager = (Passager) userConnecte;
                    Trajet trajet = null;
                    for (Trajet t : trajetService.getTousLesTrajets())
                        if (t.getId() == trajetId) { trajet = t; break; }
                    if (trajet == null) { redirect(ex, "/trajets?msg=Trajet+introuvable"); return; }
                    MoyenPaiement moyen = new MoyenPaiement(typePaiement, "****", passager);
                    try {
                        reservationService.creerReservation(passager, trajet, moyen);
                        redirect(ex, "/trajets?msg=Réservation+effectuée+avec+succès");
                    } catch (CovoiturageException e) {
                        redirect(ex, "/trajets?msg=" + e.getMessage().replace(" ", "+"));
                    }
                }
            } catch (Exception e) { e.printStackTrace(); }
        }
    }

    // ----------------------------------------------------------------
    // Handler : Proposer un trajet (Chauffeur)
    // ----------------------------------------------------------------
    static class ProposerHandler implements HttpHandler {
        public void handle(HttpExchange ex) throws IOException {
            try {
                if (!(userConnecte instanceof Chauffeur)) { redirect(ex, "/login"); return; }
                Chauffeur chauffeur = (Chauffeur) userConnecte;
                String msg = getMessage(ex);
                if (ex.getRequestMethod().equals("POST")) {
                    Map<String, String> p = parseForm(ex);
                    try {
                        long ms = Long.parseLong(p.get("date"));
                        Date date = new Date(ms);
                        int places = Integer.parseInt(p.get("places"));
                        double prix = Double.parseDouble(p.get("prix"));
                        trajetService.proposerTrajet(chauffeur, p.get("depart"), p.get("destination"), date, places, prix);
                        redirect(ex, "/proposer?msg=Trajet+proposé+avec+succès");
                    } catch (CovoiturageException e) {
                        redirect(ex, "/proposer?msg=" + e.getMessage().replace(" ", "+"));
                    }
                } else {
                    sendHtml(ex, Pages.chauffeur(chauffeur, msg));
                }
            } catch (Exception e) { e.printStackTrace(); }
        }
    }

    // ----------------------------------------------------------------
    // Handler : Ajouter un véhicule
    // ----------------------------------------------------------------
    static class VehiculeHandler implements HttpHandler {
        public void handle(HttpExchange ex) throws IOException {
            try {
                if (!(userConnecte instanceof Chauffeur)) { redirect(ex, "/login"); return; }
                if (ex.getRequestMethod().equals("POST")) {
                    Map<String, String> p = parseForm(ex);
                    Chauffeur chauffeur = (Chauffeur) userConnecte;
                    Vehicule v = new Vehicule(p.get("marque"), p.get("modele"), p.get("immat"));
                    chauffeur.setVehicule(v);

                    // Persist vehicule to DB
                    try {
                        java.sql.Connection conn = database.Database.getConnection();
                        // Delete old vehicule for this chauffeur if any
                        java.sql.PreparedStatement del = conn.prepareStatement(
                            "DELETE FROM vehicules WHERE chauffeur_id = ?");
                        del.setInt(1, chauffeur.getId());
                        del.executeUpdate();
                        // Insert new vehicule
                        java.sql.PreparedStatement ps = conn.prepareStatement(
                            "INSERT INTO vehicules (marque, modele, immatriculation, chauffeur_id) VALUES (?,?,?,?)");
                        ps.setString(1, v.getMarque());
                        ps.setString(2, v.getModele());
                        ps.setString(3, v.getImmatriculation());
                        ps.setInt(4, chauffeur.getId());
                        ps.executeUpdate();
                    } catch (java.sql.SQLException e) {
                        redirect(ex, "/proposer?msg=Erreur+base+de+données+véhicule:+" + e.getMessage().replace(" ", "+"));
                        return;
                    }

                    redirect(ex, "/proposer?msg=Véhicule+enregistré+avec+succès");
                }
            } catch (Exception e) { e.printStackTrace(); }
        }
    }

    // ----------------------------------------------------------------
    // Handler : Admin
    // ----------------------------------------------------------------
    static class AdminHandler implements HttpHandler {
        public void handle(HttpExchange ex) throws IOException {
            try {
                //verification Admin 
                if (!(userConnecte instanceof Admin)) { redirect(ex, "/login"); return; }
                //generation page Admin 
                String msg = getMessage(ex);
                Map<String, User> users = auth.getUtilisateurs();
                List<Trajet> tousLesTrajets = trajetService.getTousLesTrajets();
                sendHtml(ex, Pages.admin((Admin) userConnecte, users, tousLesTrajets, msg));
            } catch (Exception e) { e.printStackTrace(); }
        }
    }

    // ----------------------------------------------------------------
// Handler : Suspendre un compte utilisateur
// ----------------------------------------------------------------
static class SuspendreCompteHandler implements HttpHandler {
    public void handle(HttpExchange ex) throws IOException {
        System.out.println(">>> SuspendreCompteHandler appelé");
        System.out.println(">>> Méthode : " + ex.getRequestMethod());
        System.out.println(">>> Path : " + ex.getRequestURI().getPath());
        
        try {
            if (!(userConnecte instanceof Admin)) { 
                System.out.println(">>> Accès refusé : pas Admin");
                redirect(ex, "/login"); 
                return; 
            }
            
            if (ex.getRequestMethod().equals("POST")) {
                Map<String, String> params = parseForm(ex);
                System.out.println(">>> Paramètres : " + params);
                
                String userIdStr = params.get("userId");
                System.out.println(">>> userId = " + userIdStr);
                
                if (userIdStr != null && !userIdStr.isEmpty()) {
                    int userId = Integer.parseInt(userIdStr);
                    System.out.println(">>> Recherche utilisateur ID=" + userId);
                    
                    User user = auth.getUtilisateur(userId);
                    System.out.println(">>> Utilisateur trouvé : " + (user != null ? user.getNom() : "NULL"));
                    
                    if (user != null && !(user instanceof Admin)) {
                        user.setStatut("SUSPENDU");
                        System.out.println(">>> ✓ Compte suspendu : " + user.getNom());
                        redirect(ex, "/admin?msg=Compte+suspendu+avec+succès");
                    } else {
                        System.out.println(">>> ✗ Utilisateur null ou Admin");
                        redirect(ex, "/admin?msg=Utilisateur+introuvable+ou+Admin");
                    }
                }
            } else {
                System.out.println(">>> Requête non-POST ignorée");
            }
        } catch (Exception e) { 
            System.out.println(">>> ✗ Exception : " + e.getMessage());
            e.printStackTrace();
            try { ex.sendResponseHeaders(500, -1); } catch (Exception ex2) {}
        }
    }
}

// ----------------------------------------------------------------
// Handler : Bloquer un compte utilisateur
// ----------------------------------------------------------------
static class BloquerCompteHandler implements HttpHandler {
    public void handle(HttpExchange ex) throws IOException {
        try {
            if (!(userConnecte instanceof Admin)) { redirect(ex, "/login"); return; }
            if (ex.getRequestMethod().equals("POST")) {
                Map<String, String> params = parseForm(ex);
                String userIdStr = params.get("userId");
                if (userIdStr != null && !userIdStr.isEmpty()) {
                    int userId = Integer.parseInt(userIdStr);
                    User user = auth.getUtilisateur(userId);
                    if (user != null && !(user instanceof Admin)) {
                        user.setStatut("BLOQUE");
                        redirect(ex, "/admin?msg=Compte+bloqué+avec+succès");
                    } else {
                        redirect(ex, "/admin?msg=Utilisateur+introuvable+ou+Admin");
                    }
                } else {
                    redirect(ex, "/admin?msg=Erreur+lors+du+blocage");
                }
            }
        } catch (Exception e) { 
            e.printStackTrace();
            try { ex.sendResponseHeaders(500, -1); } catch (Exception ex2) {}
        }
    }
}

// ----------------------------------------------------------------
// Handler : Modifier un compte utilisateur
// ----------------------------------------------------------------
static class ModifierCompteHandler implements HttpHandler {
    public void handle(HttpExchange ex) throws IOException {
        try {
            System.out.println("[DEBUG] ModifierCompteHandler appelé - Méthode : " + ex.getRequestMethod());
            
            if (!(userConnecte instanceof Admin)) { 
                redirect(ex, "/login"); 
                return; 
            }
            
            if (ex.getRequestMethod().equals("POST")) {
                Map<String, String> params = parseForm(ex);
                String userIdStr = params.get("userId");
                String nom = params.get("nom");
                String email = params.get("email");
                
                System.out.println("[DEBUG] Modification - userId=" + userIdStr + ", nom=" + nom + ", email=" + email);
                
                if (userIdStr != null && !userIdStr.isEmpty()) {
                    int userId = Integer.parseInt(userIdStr);
                    User user = auth.getUtilisateur(userId);
                    if (user != null && nom != null && email != null) {
                        user.setNom(nom);
                        user.setEmail(email);
                        System.out.println("[INFO] Compte modifié : " + user.getNom());
                        redirect(ex, "/admin?msg=Compte+modifié+avec+succès");
                    } else {
                        redirect(ex, "/admin?msg=Données+invalides");
                    }
                } else {
                    redirect(ex, "/admin?msg=ID+utilisateur+manquant");
                }
            }
        } catch (Exception e) { 
            e.printStackTrace();
            try { ex.sendResponseHeaders(500, -1); } catch (Exception ex2) {}
        }
    }
}
    // ----------------------------------------------------------------
    // Handler : Évaluer
    // ----------------------------------------------------------------
    static class EvaluerHandler implements HttpHandler {
        public void handle(HttpExchange ex) throws IOException {
            try {
                if (!(userConnecte instanceof Passager)) { redirect(ex, "/login"); return; }
                if (ex.getRequestMethod().equals("POST")) {
                    Map<String, String> p = parseForm(ex);
                    int chauffeurId = Integer.parseInt(p.get("chauffeurId"));
                    double note = Double.parseDouble(p.get("note"));
                    String commentaire = p.get("commentaire");
                    Chauffeur cible = null;
                    for (User u : auth.getUtilisateurs().values())
                        if (u instanceof Chauffeur && u.getId() == chauffeurId) { cible = (Chauffeur) u; break; }
                    if (cible != null) {
                        try {
                            evaluation.evaluerChauffeur((Passager) userConnecte, cible, note, commentaire);
                            redirect(ex, "/trajets?msg=Évaluation+envoyée+merci");
                        } catch (CovoiturageException e) {
                            redirect(ex, "/trajets?msg=" + e.getMessage().replace(" ", "+"));
                        }
                    } else redirect(ex, "/trajets?msg=Chauffeur+introuvable");
                }
            } catch (Exception e) { e.printStackTrace(); }
        }
    }

    // ----------------------------------------------------------------
// Handler : Annuler une réservation
// ----------------------------------------------------------------
static class AnnulerReservationHandler implements HttpHandler {
    public void handle(HttpExchange ex) throws IOException {
        try {
            // Vérifier si l'utilisateur est connecté et est un Passager
            if (!(userConnecte instanceof Passager)) {
                redirect(ex, "/login");
                return;
            }

            // Vérifier si la méthode est POST
            if (ex.getRequestMethod().equals("POST")) {
                // Récupérer les paramètres de la requête
                Map<String, String> p = parseForm(ex);
                String reservationIdStr = p.get("reservationId");

                // Vérifier que l'ID de réservation est valide
                if (reservationIdStr == null || reservationIdStr.isEmpty()) {
                    redirect(ex, "/trajets?msg=ID+de+réservation+invalide");
                    return;
                }

                int reservationId = Integer.parseInt(reservationIdStr);

                // Récupérer la réservation
                Reservation reservation = consultation.getToutesReservations()
                        .stream()
                        .filter(r -> r.getId() == reservationId)
                        .findFirst()
                        .orElse(null);

                if (reservation == null) {
                    redirect(ex, "/trajets?msg=Réservation+introuvable");
                    return;
                }

                // Annuler la réservation
                reservationService.annulerReservation((Passager) userConnecte, reservation);

                // Rediriger avec un message de succès
                redirect(ex, "/trajets?msg=Réservation+annulée+avec+succès");
            } else {
                // Si la méthode n'est pas POST, rediriger vers les trajets
                redirect(ex, "/trajets");
            }
        } catch (Exception e) {
            e.printStackTrace();
            ex.sendResponseHeaders(500, -1); // Erreur interne du serveur
        }
    }
}

static String css() {
    return """
    <style>
    .btn {
        padding: 0.5rem 1rem;
        border: none;
        border-radius: 4px;
        cursor: pointer;
        font-size: 0.9rem;
        text-decoration: none;
        display: inline-block;
        transition: background 0.3s;
    }
    .btn-primary { background: #3182ce; color: white; }
    .btn-primary:hover { background: #2c5aa0; }
    .btn-warning { background: #ed8936; color: white; }
    .btn-warning:hover { background: #dd6b20; }
    .btn-danger { background: #f56565; color: white; }
    .btn-danger:hover { background: #e53e3e; }
    .btn-success { background: #38a169; color: white; }
    .btn-success:hover { background: #2f855a; }
    .btn-sm { padding: 0.3rem 0.6rem; font-size: 0.8rem; }
    .badge {
        display: inline-block;
        padding: 0.25rem 0.5rem;
        border-radius: 4px;
        font-size: 0.8rem;
    }
    .badge-green { background: #c6f6d5; color: #22543d; }
    .badge-orange { background: #fed7d7; color: #742a2a; }
    .badge-red { background: #fed7d7; color: #742a2a; }
    </style>
    """;
}

}