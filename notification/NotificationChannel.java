package notification;

public interface NotificationChannel {
    void send(model.Customer recipient, String message);
}
