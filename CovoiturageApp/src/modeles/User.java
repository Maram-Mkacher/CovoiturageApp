package modeles;

import interfaces.INotifiable;

public abstract class User implements INotifiable {

    private static int compteur = 1;

    private int id;
    private String nom;
    private String email;
    private String password;
    private String statut; // "ACTIF", "SUSPENDU", "BLOQUE"

    public User(String nom, String email, String password) {
        this.id = compteur++;
        this.nom = nom;
        this.email = email;
        this.password = password;
        this.statut = "ACTIF";
    }

    // ---- INotifiable ----
    @Override
    public void notifierSMS(String message) {
        System.out.println("[SMS -> " + nom + "] : " + message);
    }

    @Override
    public void notifierEmail(String sujet, String message) {
        System.out.println("[EMAIL -> " + email + "] Sujet: " + sujet + " | " + message);
    }

    // ---- Getters ----
    public int getId()           { return id; }
    public String getNom()       { return nom; }
    public String getEmail()     { return email; }
    public String getPassword()  { return password; }
    public String getStatut()    { return statut; }

    // ---- Setters ----
    public void setId(int id)                { this.id = id; }
    public void setNom(String nom)           { this.nom = nom; }
    public void setEmail(String email)       { this.email = email; }
    public void setPassword(String password) { this.password = password; }
    public void setStatut(String statut)     { this.statut = statut; }

    // ---- toString / equals / hashCode ----
    @Override
    public String toString() {
        return "User{id=" + id + ", nom='" + nom + "', email='" + email + "', statut='" + statut + "'}";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof User)) return false;
        User other = (User) obj;
        return this.id == other.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}