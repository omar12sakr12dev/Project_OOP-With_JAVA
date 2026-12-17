package src.notification;

public interface NotificationChannel {
    void send(src.model.Customer recipient, String message);
}
