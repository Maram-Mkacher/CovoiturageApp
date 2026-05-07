package modeles;

import java.util.Date;

public class Reservation {

    private static int compteur = 1;

    private int id;
    private Date dateReservation;
    private String statut;        // "EN_ATTENTE", "CONFIRMEE", "ANNULEE", "REMBOURSEE"
    private Passager passager;
    private Trajet trajet;
    private MoyenPaiement moyenPaiement;

    public Reservation(Passager passager, Trajet trajet, MoyenPaiement moyenPaiement) {
        this.id = compteur++;
        this.dateReservation = new Date();
        this.statut = "EN_ATTENTE";
        this.passager = passager;
        this.trajet = trajet;
        this.moyenPaiement = moyenPaiement;
    }

    // ---- Getters ----
    public int getId()                        { return id; }
    public Date getDateReservation()          { return new Date(dateReservation.getTime()); }
    public String getStatut()                 { return statut; }
    public Passager getPassager()             { return passager; }
    public Trajet getTrajet()                 { return trajet; }
    public MoyenPaiement getMoyenPaiement()   { return moyenPaiement; }

    // ---- Setters ----
    public void setId(int id)                          { this.id = id; }
    public void setStatut(String statut)               { this.statut = statut; }
    public void setMoyenPaiement(MoyenPaiement mp)     { this.moyenPaiement = mp; }

    // ---- toString / equals / hashCode ----
    @Override
    public String toString() {
        return "Reservation{id=" + id + ", passager=" + passager.getNom()
                + ", trajet=" + trajet.getDepart() + "->" + trajet.getDestination()
                + ", statut='" + statut + "', date=" + dateReservation + "}";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Reservation)) return false;
        return this.id == ((Reservation) obj).id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}