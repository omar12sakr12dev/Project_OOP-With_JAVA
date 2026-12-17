package notification;

import model.Customer;

public class EmailNotification implements NotificationChannel {
    @Override
    public void send(Customer recipient, String message) {
        System.out.println("[EMAIL] " + recipient.getEmail() + " | " + message);
    }
}
