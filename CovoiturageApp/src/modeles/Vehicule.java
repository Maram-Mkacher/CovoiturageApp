package modeles;

public class Vehicule {

    private static int compteur = 1;

    private int id;
    private String marque;
    private String modele;
    private String immatriculation;

    public Vehicule(String marque, String modele, String immatriculation) {
        this.id = compteur++;
        this.marque = marque;
        this.modele = modele;
        this.immatriculation = immatriculation;
    }

    // ---- Getters ----
    public int getId()                 { return id; }
    public String getMarque()          { return marque; }
    public String getModele()          { return modele; }
    public String getImmatriculation() { return immatriculation; }

    // ---- Setters ----
    public void setMarque(String marque)               { this.marque = marque; }
    public void setModele(String modele)               { this.modele = modele; }
    public void setImmatriculation(String immat)       { this.immatriculation = immat; }

    @Override
    public String toString() {
        return "Vehicule{id=" + id + ", marque='" + marque + "', modele='" + modele
                + "', immat='" + immatriculation + "'}";
    }
}