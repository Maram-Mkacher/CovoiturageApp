package modeles;

import java.util.ArrayList;
import java.util.List;

public class Passager extends User {

    // Liste privée — copie défensive à la lecture
    private List<Reservation> historique;

    public Passager(String nom, String email, String password) {
        super(nom, email, password);
        this.historique = new ArrayList<>();
    }

    public void ajouterReservation(Reservation r) {
        this.historique.add(r);
    }

    // Copie défensive obligatoire (énoncé)
    public List<Reservation> getHistorique() {
        return new ArrayList<>(historique);
    }

    @Override
    public String toString() {
        return "Passager{" + super.toString() + ", nbReservations=" + historique.size() + "}";
    }
}