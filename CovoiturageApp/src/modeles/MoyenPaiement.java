package modeles;

public class MoyenPaiement {

    private static int compteur = 1;

    private int id;
    private String type;        // "CARTE", "PAYPAL", "VIREMENT"
    private String details;     // ex: "****1234" pour une carte
    private Passager proprietaire;

    public MoyenPaiement(String type, String details, Passager proprietaire) {
        this.id = compteur++;
        this.type = type;
        this.details = details;
        this.proprietaire = proprietaire;
    }

    // ---- Getters ----
    public int getId()                    { return id; }
    public String getType()               { return type; }
    public String getDetails()            { return details; }
    public Passager getProprietaire()     { return proprietaire; }

    // ---- Setters ----
    public void setType(String type)      { this.type = type; }
    public void setDetails(String details){ this.details = details; }

    @Override
    public String toString() {
        return "MoyenPaiement{id=" + id + ", type='" + type + "', details='" + details + "'}";
    }
}