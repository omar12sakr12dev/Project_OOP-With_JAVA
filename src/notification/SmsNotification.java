package src.notification;

import src.model.Customer;

public class SmsNotification implements NotificationChannel {
    @Override
    public void send(Customer recipient, String message) {
        System.out.println("[SMS] " + recipient.getPhone() + " | " + message);
    }
}
