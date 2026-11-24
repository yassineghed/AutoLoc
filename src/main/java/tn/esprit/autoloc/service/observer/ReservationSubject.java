package tn.esprit.autoloc.service.observer;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.service.factory.NotificationFactory;

import java.util.List;

@Component
public class ReservationSubject {
    private final List<IReservationObserver> observers;

    public ReservationSubject(NotificationFactory notificationFactory) {
        this.observers = List.of(
                notificationFactory.creerObservateur("EMAIL"),
                notificationFactory.creerObservateur("SMS")
        );
    }

    public void notifierConfirmation(Reservation reservation) {
        observers.forEach(observer -> observer.onReservationConfirmee(reservation));
    }

    public void notifierAnnulation(Reservation reservation) {
        observers.forEach(observer -> observer.onReservationAnnulee(reservation));
    }
}
