package tn.esprit.autoloc.testService.factory;

import org.junit.jupiter.api.Test;
import tn.esprit.autoloc.service.factory.NotificationFactory;
import tn.esprit.autoloc.service.observer.EmailNotificationObserver;
import tn.esprit.autoloc.service.observer.SmsNotificationObserver;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NotificationFactoryTest {

    private final EmailNotificationObserver emailObserver =
            new EmailNotificationObserver();
    private final SmsNotificationObserver smsObserver =
            new SmsNotificationObserver();
    private final NotificationFactory factory =
            new NotificationFactory(emailObserver, smsObserver);

    @Test
    void retourneObservateurEmail() {
        assertInstanceOf(EmailNotificationObserver.class,
                factory.creerObservateur("EMAIL"));
    }

    @Test
    void retourneObservateurSms() {
        assertInstanceOf(SmsNotificationObserver.class,
                factory.creerObservateur("SMS"));
    }

    @Test
    void accepteUnCanalSansTenirCompteDeLaCasse() {
        assertInstanceOf(EmailNotificationObserver.class,
                factory.creerObservateur("email"));
    }

    @Test
    void refuseUnCanalInconnu() {
        assertThrows(IllegalArgumentException.class,
                () -> factory.creerObservateur("PUSH"));
    }

    @Test
    void refuseUnCanalNull() {
        assertThrows(IllegalArgumentException.class,
                () -> factory.creerObservateur(null));
    }
}
