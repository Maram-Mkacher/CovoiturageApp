package modeles;

import java.util.Date;

public class Evaluation {

    private static int compteur = 1;

    private int id;
    private double note;         // Entre 1.0 et 5.0
    private String commentaire;
    private Date date;
    private Passager auteur;
    private Chauffeur cible;

    public Evaluation(double note, String commentaire, Passager auteur, Chauffeur cible) {
        if (note < 1.0 || note > 5.0)
            throw new IllegalArgumentException("La note doit être entre 1 et 5.");
        this.id = compteur++;
        this.note = note;
        this.commentaire = commentaire;
        this.date = new Date();
        this.auteur = auteur;
        this.cible = cible;
    }

    // ---- Getters ----
    public int getId()            { return id; }
    public double getNote()       { return note; }
    public String getCommentaire(){ return commentaire; }
    public Date getDate()         { return new Date(date.getTime()); }
    public Passager getAuteur()   { return auteur; }
    public Chauffeur getCible()   { return cible; }

    @Override
    public String toString() {
        return "Evaluation{id=" + id + ", note=" + note + ", commentaire='" + commentaire
                + "', auteur=" + auteur.getNom() + ", cible=" + cible.getNom() + "}";
    }
}