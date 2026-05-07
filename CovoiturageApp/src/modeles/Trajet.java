package modeles;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Trajet {

    private static int compteur = 1;

    private int id;
    private String depart;
    private String destination;
    private Date date;
    private int nbPlaces;
    private int nbPlacesDisponibles; // Décrémenté à chaque réservation → COMPLET auto
    private double prix;
    private String statut;           // "OUVERT", "COMPLET", "CLOS", "ANNULE"
    private Chauffeur chauffeur;
    private List<Reservation> reservations;

    public Trajet(String depart, String destination, Date date,
                  int nbPlaces, double prix, Chauffeur chauffeur) {
        this.id = compteur++;
        this.depart = depart;
        this.destination = destination;
        this.date = date;
        this.nbPlaces = nbPlaces;
        this.nbPlacesDisponibles = nbPlaces;
        this.prix = prix;
        this.statut = "OUVERT";
        this.chauffeur = chauffeur;
        this.reservations = new ArrayList<>();
    }

    // Appelé par TrajetService.ajouterPassager()
    public void ajouterReservation(Reservation r) {
        this.reservations.add(r);
        this.nbPlacesDisponibles--;
        // Règle métier : passage automatique à COMPLET
        if (this.nbPlacesDisponibles == 0) {
            this.statut = "COMPLET";
        }
    }

    public void retirerReservation(Reservation r) {
        if (this.reservations.remove(r)) {
            this.nbPlacesDisponibles++;
            if ("COMPLET".equals(this.statut)) {
                this.statut = "OUVERT";
            }
        }
    }

    public boolean hasDisponibilite() {
        return nbPlacesDisponibles > 0;
    }

    // ---- Getters ----
    public int getId()                    { return id; }
    public String getDepart()             { return depart; }
    public String getDestination()        { return destination; }
    public Date getDate()                 { return new Date(date.getTime()); } // copie défensive
    public int getNbPlaces()              { return nbPlaces; }
    public int getNbPlacesDisponibles()   { return nbPlacesDisponibles; }
    public double getPrix()               { return prix; }
    public String getStatut()             { return statut; }
    public Chauffeur getChauffeur()       { return chauffeur; }

    // Copie défensive
    public List<Reservation> getReservations() {
        return new ArrayList<>(reservations);
    }

    // ---- Setters ----
    public void setStatut(String statut) { this.statut = statut; }
    public void setPrix(double prix)     { this.prix = prix; }
    public void setId(int id)            { this.id = id; }

    // ---- toString / equals / hashCode ----
    @Override
    public String toString() {
        return "Trajet{id=" + id + ", depart='" + depart + "', destination='" + destination
                + "', date=" + date + ", placesDispos=" + nbPlacesDisponibles
                + "/" + nbPlaces + ", prix=" + prix + ", statut='" + statut + "'}";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Trajet)) return false;
        return this.id == ((Trajet) obj).id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}