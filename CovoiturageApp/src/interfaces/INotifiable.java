package interfaces;

public interface INotifiable {
    void notifierSMS(String message);
    void notifierEmail(String sujet, String message);
}