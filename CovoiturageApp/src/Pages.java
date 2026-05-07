import java.util.*;
import modeles.Admin;
import modeles.Chauffeur;
import modeles.Passager;
import modeles.Reservation;
import modeles.Trajet;
import modeles.User;
import modeles.Vehicule;

/**
 * Toutes les pages HTML de l'application.
 * Chaque méthode retourne une String HTML complète.
 */
public class Pages {

    // ----------------------------------------------------------------
    // CSS commun (inclus dans chaque page)
    // ----------------------------------------------------------------
    static String css() {
        return """
        <style>
          * { margin:0; padding:0; box-sizing:border-box; }
          body { font-family: 'Segoe UI', sans-serif; background:#f0f4f8; color:#1a202c; min-height:100vh; }

          /* NAV */
          nav { background:#2d3748; padding:0 2rem; display:flex; align-items:center;
                justify-content:space-between; height:60px; position:sticky; top:0; z-index:100; }
          nav .brand { color:#63b3ed; font-size:1.2rem; font-weight:700; text-decoration:none; }
          nav .nav-links { display:flex; gap:1rem; align-items:center; }
          nav a { color:#e2e8f0; text-decoration:none; padding:6px 14px; border-radius:6px;
                  font-size:0.9rem; transition:background 0.2s; }
          nav a:hover { background:#4a5568; }
          nav .btn-logout { background:#e53e3e; color:white !important; }
          nav .btn-logout:hover { background:#c53030 !important; }

          /* LAYOUT */
          .container { max-width:1100px; margin:0 auto; padding:2rem 1rem; }
          .page-title { font-size:1.6rem; font-weight:700; color:#2d3748; margin-bottom:1.5rem; }

          /* CARD */
          .card { background:white; border-radius:12px; padding:1.5rem;
                  box-shadow:0 2px 8px rgba(0,0,0,0.08); margin-bottom:1rem; }
          .card h2 { font-size:1.1rem; color:#2d3748; margin-bottom:1rem; font-weight:600; }

          /* FORM */
          .form-group { margin-bottom:1rem; }
          label { display:block; font-size:0.85rem; font-weight:600;
                  color:#4a5568; margin-bottom:4px; }
          input, select, textarea {
            width:100%; padding:10px 14px; border:1.5px solid #e2e8f0;
            border-radius:8px; font-size:0.95rem; transition:border 0.2s;
            background:white; color:#1a202c;
          }
          input:focus, select:focus, textarea:focus {
            outline:none; border-color:#63b3ed;
          }
          .form-row { display:grid; grid-template-columns:1fr 1fr; gap:1rem; }

          /* BUTTONS */
          .btn { display:inline-block; padding:10px 22px; border-radius:8px; border:none;
                 font-size:0.95rem; font-weight:600; cursor:pointer; text-decoration:none;
                 transition:all 0.2s; text-align:center; }
          .btn-primary { background:#3182ce; color:white; }
          .btn-primary:hover { background:#2b6cb0; }
          .btn-success { background:#38a169; color:white; }
          .btn-success:hover { background:#2f855a; }
          .btn-danger  { background:#e53e3e; color:white; }
          .btn-danger:hover  { background:#c53030; }
          .btn-sm { padding:6px 14px; font-size:0.85rem; }

          /* ALERT */
          .alert { padding:12px 16px; border-radius:8px; margin-bottom:1.2rem;
                   font-size:0.9rem; font-weight:500; }
          .alert-success { background:#c6f6d5; color:#276749; border:1px solid #9ae6b4; }
          .alert-error   { background:#fed7d7; color:#9b2c2c; border:1px solid #fc8181; }
          .alert-info    { background:#bee3f8; color:#2a4365; border:1px solid #90cdf4; }

          /* BADGE */
          .badge { display:inline-block; padding:3px 10px; border-radius:20px;
                   font-size:0.78rem; font-weight:600; }
          .badge-green  { background:#c6f6d5; color:#276749; }
          .badge-blue   { background:#bee3f8; color:#2a4365; }
          .badge-red    { background:#fed7d7; color:#9b2c2c; }
          .badge-gray   { background:#e2e8f0; color:#4a5568; }
          .badge-orange { background:#feebc8; color:#7b341e; }

          /* TABLE */
          table { width:100%; border-collapse:collapse; font-size:0.9rem; }
          th { text-align:left; padding:10px 12px; background:#f7fafc;
               color:#4a5568; font-weight:600; border-bottom:2px solid #e2e8f0; }
          td { padding:10px 12px; border-bottom:1px solid #f0f4f8; vertical-align:middle; }
          tr:last-child td { border-bottom:none; }
          tr:hover td { background:#f7fafc; }

          /* TRAJET CARD */
          .trajet-grid { display:grid; grid-template-columns:repeat(auto-fill,minmax(320px,1fr)); gap:1rem; }
          .trajet-card { background:white; border-radius:12px; padding:1.2rem;
                         box-shadow:0 2px 8px rgba(0,0,0,0.08);
                         border-left:4px solid #3182ce; }
          .trajet-route { font-size:1.1rem; font-weight:700; color:#2d3748; margin-bottom:8px; }
          .trajet-info  { font-size:0.85rem; color:#718096; margin-bottom:4px; }
          .trajet-footer { display:flex; justify-content:space-between;
                           align-items:center; margin-top:12px; }
          .trajet-prix { font-size:1.2rem; font-weight:700; color:#38a169; }

          /* LOGIN PAGE */
          .login-wrap { min-height:100vh; display:flex; align-items:center;
                        justify-content:center; background:linear-gradient(135deg,#667eea,#764ba2); }
          .login-card { background:white; border-radius:16px; padding:2.5rem;
                        width:100%; max-width:420px; box-shadow:0 20px 60px rgba(0,0,0,0.2); }
          .login-title { font-size:1.5rem; font-weight:700; color:#2d3748;
                         text-align:center; margin-bottom:0.4rem; }
          .login-sub   { text-align:center; color:#718096; font-size:0.9rem; margin-bottom:1.8rem; }

          /* STATS */
          .stats-grid { display:grid; grid-template-columns:repeat(auto-fit,minmax(160px,1fr)); gap:1rem; margin-bottom:1.5rem; }
          .stat-card { background:white; border-radius:10px; padding:1.2rem;
                       box-shadow:0 2px 6px rgba(0,0,0,0.06); text-align:center; }
          .stat-num  { font-size:2rem; font-weight:700; color:#3182ce; }
          .stat-label{ font-size:0.8rem; color:#718096; margin-top:4px; }

          /* TABS */
          .tabs { display:flex; gap:4px; margin-bottom:1.5rem; }
          .tab { padding:8px 20px; border-radius:8px; cursor:pointer; font-size:0.9rem;
                 font-weight:600; border:none; background:#e2e8f0; color:#4a5568; }
          .tab.active { background:#3182ce; color:white; }

          /* MODAL */
          .modal-overlay { display:none; position:fixed; inset:0;
                           background:rgba(0,0,0,0.5); z-index:200; align-items:center; justify-content:center; }
          .modal-overlay.open { display:flex; }
          .modal { background:white; border-radius:16px; padding:2rem;
                   width:100%; max-width:440px; }
          .modal h3 { margin-bottom:1rem; font-size:1.1rem; }
        </style>
        """;
    }

    // ----------------------------------------------------------------
    // NAV BAR
    // ----------------------------------------------------------------
    static String nav(User user) {
        if (user == null) return "";
        String role = user instanceof Admin ? "Admin" : user instanceof Chauffeur ? "Chauffeur" : "Passager";
        String links = "";
        if (user instanceof Passager) {
            links = "<a href='/trajets'>Trajets</a>";
        } else if (user instanceof Chauffeur) {
            links = "<a href='/proposer'>Mes trajets</a>";
        } else {
            links = "<a href='/admin'>Tableau de bord</a>";
        }
        return """
        <nav>
          <a class='brand' href='/'>🚗 CovoiturageApp</a>
          <div class='nav-links'>
            %s
            <span style='color:#a0aec0;font-size:0.85rem'>%s — %s</span>
            <a href='/logout' class='btn-logout'>Déconnexion</a>
          </div>
        </nav>
        """.formatted(links, user.getNom(), role);
    }

    // ----------------------------------------------------------------
    // PAGE LOGIN
    // ----------------------------------------------------------------
    static String login(String msg) {
        String alertHtml = "";
        if (!msg.isEmpty()) {
            boolean isSuccess = msg.contains("succès") || msg.contains("créé");
            alertHtml = "<div class='alert " + (isSuccess ? "alert-success" : "alert-error") + "'>" + msg + "</div>";
        }
        return """
        <!DOCTYPE html><html lang='fr'><head>
        <meta charset='UTF-8'><meta name='viewport' content='width=device-width,initial-scale=1'>
        <title>Connexion — CovoiturageApp</title>
        """ + css() + """
        </head><body>
        <div class='login-wrap'>
          <div class='login-card'>
            <div style='text-align:center;font-size:2.5rem;margin-bottom:0.5rem'>🚗</div>
            <div class='login-title'>CovoiturageApp</div>
            <div class='login-sub'>Connectez-vous à votre compte</div>
            %s
            <form method='POST' action='/login'>
              <div class='form-group'>
                <label>Email</label>
                <input type='email' name='email' placeholder='votre@email.com' required>
              </div>
              <div class='form-group'>
                <label>Mot de passe</label>
                <input type='password' name='password' placeholder='••••••' required>
              </div>
              <button type='submit' class='btn btn-primary' style='width:100%%;margin-top:0.5rem'>
                Se connecter
              </button>
            </form>
            <div style='text-align:center;margin-top:1.2rem;font-size:0.88rem;color:#718096'>
              Pas encore de compte ?
              <a href='/inscription' style='color:#3182ce;font-weight:600'>S'inscrire</a>
            </div>
            <div style='margin-top:1.5rem;padding:1rem;background:#f7fafc;border-radius:8px;font-size:0.8rem;color:#718096'>
              <strong>Comptes de test :</strong><br>
              ali@mail.com / 1234 (Chauffeur)<br>
              sara@mail.com / 1234 (Passager)<br>
              admin@mail.com / 1234 (Admin)
            </div>
          </div>
        </div>
        </body></html>
        """.formatted(alertHtml);
    }

    // ----------------------------------------------------------------
    // PAGE INSCRIPTION
    // ----------------------------------------------------------------
    static String inscription() {
        return """
        <!DOCTYPE html><html lang='fr'><head>
        <meta charset='UTF-8'><meta name='viewport' content='width=device-width,initial-scale=1'>
        <title>Inscription — CovoiturageApp</title>
        """ + css() + """
        </head><body>
        <div class='login-wrap'>
          <div class='login-card'>
            <div class='login-title'>Créer un compte</div>
            <div class='login-sub'>Rejoignez la communauté CovoiturageApp</div>
            <form method='POST' action='/inscription'>
              <div class='form-group'>
                <label>Nom complet</label>
                <input type='text' name='nom' placeholder='Prénom Nom' required>
              </div>
              <div class='form-group'>
                <label>Email</label>
                <input type='email' name='email' placeholder='votre@email.com' required>
              </div>
              <div class='form-group'>
                <label>Mot de passe</label>
                <input type='password' name='password' placeholder='Minimum 4 caractères' required>
              </div>
              <div class='form-group'>
                <label>Type de compte</label>
                <select name='type'>
                  <option value='PASSAGER'>Passager</option>
                  <option value='CHAUFFEUR'>Chauffeur</option>
                </select>
              </div>
              <button type='submit' class='btn btn-success' style='width:100%%;margin-top:0.5rem'>
                Créer mon compte
              </button>
            </form>
            <div style='text-align:center;margin-top:1rem;font-size:0.88rem;color:#718096'>
              Déjà un compte ? <a href='/login' style='color:#3182ce;font-weight:600'>Se connecter</a>
            </div>
          </div>
        </div>
        </body></html>
        """;
    }

    // ----------------------------------------------------------------
    // PAGE PASSAGER — liste des trajets
    // ----------------------------------------------------------------
    static String trajets(User user, List<Trajet> trajets, List<Reservation> mesRes, String msg) {
        String alertHtml = msg.isEmpty() ? "" :
            "<div class='alert " + (msg.contains("succès") || msg.contains("merci") ? "alert-success" : "alert-error") + "'>" + msg + "</div>";

        // Carte par trajet
        StringBuilder cards = new StringBuilder();
        if (trajets.isEmpty()) {
            cards.append("<div class='alert alert-info'>Aucun trajet disponible pour le moment.</div>");
        }
        for (Trajet t : trajets) {
            String badgeStatut = switch (t.getStatut()) {
                case "OUVERT"   -> "<span class='badge badge-green'>Ouvert</span>";
                case "COMPLET"  -> "<span class='badge badge-red'>Complet</span>";
                default         -> "<span class='badge badge-gray'>" + t.getStatut() + "</span>";
            };
            String btnReserver = "";
            if (user instanceof Passager && "OUVERT".equals(t.getStatut())) {
                btnReserver = """
                <button class='btn btn-primary btn-sm' onclick='ouvrirReservation(%d,%.1f)'>
                  Réserver
                </button>
                """.formatted(t.getId(), t.getPrix());
            }
            cards.append("""
            <div class='trajet-card'>
              <div class='trajet-route'>%s → %s</div>
              <div class='trajet-info'>📅 %tA %td %tB %tY</div>
              <div class='trajet-info'>👤 Chauffeur : %s</div>
              <div class='trajet-info'>💺 Places : %d/%d  %s</div>
              <div class='trajet-footer'>
                <span class='trajet-prix'>%.1f DT</span>
                %s
              </div>
            </div>
            """.formatted(
                t.getDepart(), t.getDestination(),
                t.getDate(), t.getDate(), t.getDate(), t.getDate(),
                t.getChauffeur().getNom(),
                t.getNbPlacesDisponibles(), t.getNbPlaces(), badgeStatut,
                t.getPrix(),
                btnReserver
            ));
        }

        // Mes réservations
        StringBuilder resHtml = new StringBuilder();
        if (!mesRes.isEmpty()) {
            resHtml.append("<table><tr><th>Trajet</th><th>Date réservation</th><th>Statut</th><th>Prix</th></tr>");
            for (Reservation r : mesRes) {
                String badgeRes = switch (r.getStatut()) {
                    case "CONFIRMEE"  -> "<span class='badge badge-green'>Confirmée</span>";
                    case "EN_ATTENTE" -> "<span class='badge badge-orange'>En attente</span>";
                    case "ANNULEE"    -> "<span class='badge badge-red'>Annulée</span>";
                    default           -> "<span class='badge badge-gray'>" + r.getStatut() + "</span>";
                };
                resHtml.append("""
<tr>
  <td>%s → %s</td>
  <td>%td/%tm/%tY</td>
  <td>%s</td>
  <td>%.1f DT</td>
  <td>
    %s
  </td>
</tr>
""".formatted(
    r.getTrajet().getDepart(), r.getTrajet().getDestination(),
    r.getDateReservation(), r.getDateReservation(), r.getDateReservation(),
    badgeRes,
    r.getTrajet().getPrix(),
    // Ajouter un bouton d'annulation uniquement si la réservation n'est pas annulée
    "ANNULEE".equals(r.getStatut()) ? "" : """
    <form method='POST' action='/annuler' style='display:inline'>
      <input type='hidden' name='reservationId' value='%d'>
      <button type='submit' class='btn btn-danger btn-sm'>Annuler</button>
    </form>
    """.formatted(r.getId())
));
            }
            resHtml.append("</table>");
        } else {
            resHtml.append("<p style='color:#718096;font-size:0.9rem'>Aucune réservation pour le moment.</p>");
        }

        return """
        <!DOCTYPE html><html lang='fr'><head>
        <meta charset='UTF-8'><meta name='viewport' content='width=device-width,initial-scale=1'>
        <title>Trajets — CovoiturageApp</title>
        """ + css() + """
        </head><body>
        """ + nav(user) + """
        <div class='container'>
          %s
          <div class='page-title'>Trajets disponibles</div>
          <div class='trajet-grid'>%s</div>

          <div style='margin-top:2rem'>
            <div class='page-title' style='font-size:1.2rem'>Mes réservations</div>
            <div class='card'>%s</div>
          </div>
        </div>

        <!-- Modal réservation -->
        <div class='modal-overlay' id='modalRes'>
          <div class='modal'>
            <h3>Confirmer la réservation</h3>
            <form method='POST' action='/reserver'>
              <input type='hidden' name='trajetId' id='trajetId'>
              <div class='form-group'>
                <label>Prix</label>
                <input type='text' id='prixAff' readonly style='background:#f7fafc'>
              </div>
              <div class='form-group'>
                <label>Moyen de paiement</label>
                <select name='paiement'>
                  <option value='CARTE'>Carte bancaire</option>
                  <option value='PAYPAL'>PayPal</option>
                  <option value='VIREMENT'>Virement</option>
                </select>
              </div>
              <div style='display:flex;gap:1rem;margin-top:1rem'>
                <button type='submit' class='btn btn-success' style='flex:1'>Confirmer</button>
                <button type='button' class='btn' style='flex:1;background:#e2e8f0'
                        onclick='fermerModal()'>Annuler</button>
              </div>
            </form>

          </div>
        </div>

        <script>
        function ouvrirReservation(id, prix) {
          document.getElementById('trajetId').value = id;
          document.getElementById('prixAff').value = prix + ' DT';
          document.getElementById('modalRes').classList.add('open');
        }
        function fermerModal() {
          document.getElementById('modalRes').classList.remove('open');
        }
        </script>
        </body></html>
        """.formatted(alertHtml, cards.toString(), resHtml.toString());
    }

    // ----------------------------------------------------------------
    // PAGE CHAUFFEUR
    // ----------------------------------------------------------------
    static String chauffeur(Chauffeur chauffeur, String msg) {
        String alertHtml = msg.isEmpty() ? "" :
            "<div class='alert " + (msg.contains("succès") ? "alert-success" : "alert-error") + "'>" + msg + "</div>";

        String vehiculeInfo = chauffeur.getVehicule() != null
            ? "<span class='badge badge-green'>✓ " + chauffeur.getVehicule().getMarque()
              + " " + chauffeur.getVehicule().getModele()
              + " — " + chauffeur.getVehicule().getImmatriculation() + "</span>"
            : "<span class='badge badge-red'>Aucun véhicule enregistré</span>";

        // Mes trajets — load from DB, not from in-memory list (always empty after login)
        StringBuilder trajetsHtml = new StringBuilder();
        List<Trajet> mesTrajets = new services.TrajetService(new services.NotificationService())
                                        .getTrajetsDuChauffeur(chauffeur.getId());
        if (mesTrajets.isEmpty()) {
            trajetsHtml.append("<p style='color:#718096;font-size:0.9rem'>Aucun trajet proposé.</p>");
        } else {
            trajetsHtml.append("<table><tr><th>Trajet</th><th>Date</th><th>Places</th><th>Prix</th><th>Statut</th></tr>");
            for (Trajet t : mesTrajets) {
                String badge = switch (t.getStatut()) {
                    case "OUVERT"  -> "<span class='badge badge-green'>Ouvert</span>";
                    case "COMPLET" -> "<span class='badge badge-blue'>Complet</span>";
                    case "CLOS"    -> "<span class='badge badge-gray'>Clos</span>";
                    default        -> "<span class='badge badge-gray'>" + t.getStatut() + "</span>";
                };
                trajetsHtml.append("""
                <tr>
                  <td>%s → %s</td>
                  <td>%td/%tm/%tY</td>
                  <td>%d/%d</td>
                  <td>%.1f DT</td>
                  <td>%s</td>
                </tr>
                """.formatted(
                    t.getDepart(), t.getDestination(),
                    t.getDate(), t.getDate(), t.getDate(),
                    t.getNbPlacesDisponibles(), t.getNbPlaces(),
                    t.getPrix(), badge
                ));
            }
            trajetsHtml.append("</table>");
        }

        String formVehicule = chauffeur.getVehicule() == null ? """
        <div class='card' style='border-left:4px solid #e53e3e'>
          <h2>Enregistrer mon véhicule</h2>
          <form method='POST' action='/vehicule'>
            <div class='form-row'>
              <div class='form-group'><label>Marque</label>
                <input name='marque' placeholder='Peugeot' required></div>
              <div class='form-group'><label>Modèle</label>
                <input name='modele' placeholder='308' required></div>
            </div>
            <div class='form-group'><label>Immatriculation</label>
              <input name='immat' placeholder='TU-123-TN' required></div>
            <button type='submit' class='btn btn-primary'>Enregistrer le véhicule</button>
          </form>
        </div>
        """ : "";

        return """
        <!DOCTYPE html><html lang='fr'><head>
        <meta charset='UTF-8'><meta name='viewport' content='width=device-width,initial-scale=1'>
        <title>Chauffeur — CovoiturageApp</title>
        """ + css() + """
        </head><body>
        """ + nav(chauffeur) + """
        <div class='container'>
          %s
          <div class='page-title'>Espace Chauffeur</div>

          <div class='stats-grid'>
            <div class='stat-card'>
              <div class='stat-num'>%d</div>
              <div class='stat-label'>Trajets proposés</div>
            </div>
            <div class='stat-card'>
              <div class='stat-num'>%.1f</div>
              <div class='stat-label'>Note moyenne /5</div>
            </div>
            <div class='stat-card' style='grid-column:span 2'>
              <div style='font-size:0.85rem;color:#718096;margin-bottom:6px'>Mon véhicule</div>
              %s
            </div>
          </div>

          %s

          <div class='card'>
            <h2>Proposer un nouveau trajet</h2>
            <form method='POST' action='/proposer'>
              <div class='form-row'>
                <div class='form-group'><label>Départ</label>
                  <input name='depart' placeholder='Tunis' required></div>
                <div class='form-group'><label>Destination</label>
                  <input name='destination' placeholder='Sousse' required></div>
              </div>
              <div class='form-row'>
                <div class='form-group'><label>Date et heure</label>
                  <input type='datetime-local' name='date' id='dateInput' required></div>
                <div class='form-group'><label>Nombre de places</label>
                  <input type='number' name='places' min='1' max='8' value='3' required></div>
              </div>
              <div class='form-group'><label>Prix par personne (DT)</label>
                <input type='number' name='prix' step='0.5' min='0' value='15' required></div>
              <button type='submit' class='btn btn-success'>Proposer le trajet</button>
            </form>
          </div>

          <div class='card'>
            <h2>Mes trajets</h2>
            %s
          </div>
        </div>
        <script>
        // Convertir datetime-local en timestamp ms pour le serveur
        document.querySelector('form[action="/proposer"]').addEventListener('submit', function(e) {
          var input = document.getElementById('dateInput');
          var ms = new Date(input.value).getTime();
          var hidden = document.createElement('input');
          hidden.type = 'hidden';
          hidden.name = 'date';
          hidden.value = ms;
          this.appendChild(hidden);
          input.removeAttribute('name');
        });
        </script>
        </body></html>
        """.formatted(
            alertHtml,
            mesTrajets.size(),
            chauffeur.getNote(),
            vehiculeInfo,
            formVehicule,
            trajetsHtml.toString()
        );
    }

    // ----------------------------------------------------------------
    // PAGE ADMIN
    // ----------------------------------------------------------------
    static String admin(Admin admin, Map<String, User> users, List<Trajet> trajets, String msg) {
      String alertHtml = msg.isEmpty() ? "" :
          "<div class='alert " + (msg.contains("succès") ? "alert-success" : "alert-error") + "' style='padding:1rem;margin-bottom:1rem;border-radius:4px'>" + msg + "</div>";
  
      int nbPassagers  = (int) users.values().stream().filter(u -> u instanceof Passager).count();
      int nbChauffeurs = (int) users.values().stream().filter(u -> u instanceof Chauffeur).count();
      int nbTrajets    = trajets.size();
      int nbOuverts    = (int) trajets.stream().filter(t -> "OUVERT".equals(t.getStatut())).count();
  
      // Table des utilisateurs
      StringBuilder usersHtml = new StringBuilder();
      usersHtml.append("<table style='width:100%;border-collapse:collapse;border:1px solid #cbd5e0'>");
      usersHtml.append("<thead style='background:#f7fafc'><tr>");
      usersHtml.append("<th style='padding:0.75rem;text-align:left;border:1px solid #cbd5e0'>ID</th>");
      usersHtml.append("<th style='padding:0.75rem;text-align:left;border:1px solid #cbd5e0'>Nom</th>");
      usersHtml.append("<th style='padding:0.75rem;text-align:left;border:1px solid #cbd5e0'>Email</th>");
      usersHtml.append("<th style='padding:0.75rem;text-align:left;border:1px solid #cbd5e0'>Rôle</th>");
      usersHtml.append("<th style='padding:0.75rem;text-align:left;border:1px solid #cbd5e0'>Statut</th>");
      usersHtml.append("<th style='padding:0.75rem;text-align:left;border:1px solid #cbd5e0'>Actions</th>");
      usersHtml.append("</tr></thead><tbody>");
  
      for (User u : users.values()) {
          String role = u instanceof Admin ? "Admin" : u instanceof Chauffeur ? "Chauffeur" : "Passager";
          String badge = switch (u.getStatut()) {
              case "ACTIF"    -> "<span class='badge badge-green'>Actif</span>";
              case "SUSPENDU" -> "<span class='badge badge-orange'>Suspendu</span>";
              case "BLOQUE"   -> "<span class='badge badge-red'>Bloqué</span>";
              default         -> "<span class='badge badge-gray'>" + u.getStatut() + "</span>";
          };
  
          usersHtml.append("<tr style='border:1px solid #cbd5e0'>");
          usersHtml.append("<td style='padding:0.75rem;border:1px solid #cbd5e0'>#" + u.getId() + "</td>");
          usersHtml.append("<td style='padding:0.75rem;border:1px solid #cbd5e0'>" + u.getNom() + "</td>");
          usersHtml.append("<td style='padding:0.75rem;border:1px solid #cbd5e0'>" + u.getEmail() + "</td>");
          usersHtml.append("<td style='padding:0.75rem;border:1px solid #cbd5e0'>" + role + "</td>");
          usersHtml.append("<td style='padding:0.75rem;border:1px solid #cbd5e0'>" + badge + "</td>");
          usersHtml.append("<td style='padding:0.75rem;border:1px solid #cbd5e0'>");
  
          // N'ajouter les boutons que pour les non-Admin
          if (!(u instanceof Admin)) {
            usersHtml.append("""
              <div style='display:flex;gap:0.5rem'>
                <form method='POST' action='/admin/suspendre' style='margin:0;display:inline'>
                  <input type='hidden' name='userId' value='%d'>
                  <button type='submit' class='btn btn-warning btn-sm'>Suspendre</button>
                </form>
                <form method='POST' action='/admin/bloquer' style='margin:0;display:inline'>
                  <input type='hidden' name='userId' value='%d'>
                  <button type='submit' class='btn btn-danger btn-sm'>Bloquer</button>
                </form>
                <form method='POST' action='/admin/modifier' style='margin:0;display:inline'>
                  <input type='hidden' name='userId' value='%d'>
                  <button type='submit' class='btn btn-primary btn-sm'>Modifier</button>
                </form>
              </div>
              """.formatted(u.getId(), u.getId(), u.getId()));
          } else {
              usersHtml.append("<span style='color:#cbd5e0'>Admin - Pas d'action</span>");
          }
          usersHtml.append("</td></tr>");
      }
      usersHtml.append("</tbody></table>");
  
      return """
      <!DOCTYPE html><html lang='fr'><head>
      <meta charset='UTF-8'><meta name='viewport' content='width=device-width,initial-scale=1'>
      <title>Admin Dashboard</title>
      """ + css() + """
      </head><body>
      """ + nav(admin) + """
      <div class='container' style='max-width:1200px;margin:0 auto;padding:2rem'>
        %s
        <h1>Tableau de bord Admin</h1>
        
        <div style='display:grid;grid-template-columns:repeat(4,1fr);gap:1rem;margin-bottom:2rem'>
          <div class='card' style='text-align:center'>
            <div style='font-size:2rem;font-weight:bold;color:#3182ce'>%d</div>
            <div style='color:#718096'>Passagers</div>
          </div>
          <div class='card' style='text-align:center'>
            <div style='font-size:2rem;font-weight:bold;color:#38a169'>%d</div>
            <div style='color:#718096'>Chauffeurs</div>
          </div>
          <div class='card' style='text-align:center'>
            <div style='font-size:2rem;font-weight:bold;color:#ed8936'>%d</div>
            <div style='color:#718096'>Total trajets</div>
          </div>
          <div class='card' style='text-align:center'>
            <div style='font-size:2rem;font-weight:bold;color:#9f7aea'>%d</div>
            <div style='color:#718096'>Trajets ouverts</div>
          </div>
        </div>
  
        <div class='card' style='overflow-x:auto'>
          <h2 style='margin-top:0'>Gestion des utilisateurs</h2>
          %s
        </div>
      </div>
      </body></html>
      """.formatted(alertHtml, nbPassagers, nbChauffeurs, nbTrajets, nbOuverts, usersHtml.toString());
  }


    // ----------------------------------------------------------------
// PAGE : Modifier un compte utilisateur (Admin)
// ----------------------------------------------------------------
static String modifierCompte(User user) {
  return """
  <!DOCTYPE html>
  <html lang='fr'>
  <head>
      <meta charset='UTF-8'>
      <meta name='viewport' content='width=device-width,initial-scale=1'>
      <title>Modifier Compte</title>
      """ + css() + """
  </head>
  <body>
      """ + nav(user) + """
      <div class='container'>
          <h1>Modifier le compte utilisateur</h1>
          <div class='card' style='max-width:500px;margin:2rem auto'>
              <form method='POST' action='/admin/modifier'>
                  <input type='hidden' name='userId' value='%d'>
                  
                  <div class='form-group'>
                      <label>ID</label>
                      <input type='text' value='%d' readonly style='width:100%%;padding:0.5rem;background:#f7fafc;border:1px solid #cbd5e0;border-radius:4px'>
                  </div>
                  
                  <div class='form-group'>
                      <label>Nom</label>
                      <input type='text' name='nom' value='%s' required style='width:100%%;padding:0.5rem;border:1px solid #cbd5e0;border-radius:4px'>
                  </div>
                  
                  <div class='form-group'>
                      <label>Email</label>
                      <input type='email' name='email' value='%s' required style='width:100%%;padding:0.5rem;border:1px solid #cbd5e0;border-radius:4px'>
                  </div>
                  
                  <div style='display:flex;gap:1rem;margin-top:1.5rem'>
                      <button type='submit' class='btn btn-success' style='flex:1'>Enregistrer les modifications</button>
                      <a href='/admin' class='btn' style='flex:1;background:#e2e8f0;text-align:center;text-decoration:none;padding:0.5rem;border-radius:4px;color:#2d3748'>Annuler</a>
                  </div>
              </form>
          </div>
      </div>
  </body>
  </html>
  """.formatted(user.getId(), user.getId(), user.getNom(), user.getEmail());
}

}