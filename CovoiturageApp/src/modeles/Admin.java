package modeles;

public class Admin extends User {

    public Admin(String nom, String email, String password) {
        super(nom, email, password);
    }

    @Override
    public String toString() {
        return "Admin{" + super.toString() + "}";
    }
}
