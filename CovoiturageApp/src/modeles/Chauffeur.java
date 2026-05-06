package modeles;

import interfaces.IEvaluable;
import java.util.ArrayList;
import java.util.List;

public class Chauffeur extends User implements IEvaluable {

    private double note;           // Moyenne des évaluations reçues
    private Vehicule vehicule;     // Un chauffeur conduit UN seul véhicule
    private List<Trajet> trajets;  // Trajets proposés par ce chauffeur

    public Chauffeur(String nom, String email, String password) {
        super(nom, email, password);
        this.note = 0.0;
        this.vehicule = null;
        this.trajets = new ArrayList<>();
    }

    // ---- IEvaluable ----
    @Override
    public double getNote() {
        return note;
    }

    public void setNote(double note) {
        this.note = note;
    }

    public void setVehicule(Vehicule vehicule) {
        this.vehicule = vehicule;
    }

    public Vehicule getVehicule() {
        return vehicule;
    }

    public void ajouterTrajet(Trajet t) {
        this.trajets.add(t);
    }

    // Copie défensive
    public List<Trajet> getTrajets() {
        return new ArrayList<>(trajets);
    }

    @Override
    public String toString() {
        return "Chauffeur{" + super.toString() + ", note=" + note
                + ", vehicule=" + (vehicule != null ? vehicule.getMarque() : "aucun") + "}";
    }
}