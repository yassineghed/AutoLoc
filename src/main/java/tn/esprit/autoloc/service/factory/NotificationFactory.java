package tn.esprit.autoloc.service.factory;

import org.springframework.stereotype.Component;

import tn.esprit.autoloc.service.observer
        .EmailNotificationObserver;
import tn.esprit.autoloc.service.observer.SmsNotificationObserver;
import tn.esprit.autoloc.service.observer.IReservationObserver;

@Component
public class NotificationFactory {

    private final EmailNotificationObserver emailNotificationObserver;
    private final SmsNotificationObserver smsNotificationObserver;

    public NotificationFactory(
            EmailNotificationObserver emailNotificationObserver,
            SmsNotificationObserver smsNotificationObserver) {

        this.emailNotificationObserver = emailNotificationObserver;
        this.smsNotificationObserver = smsNotificationObserver;
    }

    public IReservationObserver creerObservateur(String canal) {
        return switch (canal) {
            case "SMS" -> smsNotificationObserver;
            case "EMAIL" -> emailNotificationObserver;
            default -> throw new IllegalArgumentException(
                    "Le canal de notification ne peut pas être null");
        };
        }
    }
