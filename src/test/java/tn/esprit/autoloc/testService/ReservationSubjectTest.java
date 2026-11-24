package tn.esprit.autoloc.testService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.service.factory.NotificationFactory;
import tn.esprit.autoloc.service.observer.EmailNotificationObserver;
import tn.esprit.autoloc.service.observer.IReservationObserver;
import tn.esprit.autoloc.service.observer.ReservationSubject;
import tn.esprit.autoloc.service.observer.SmsNotificationObserver;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ReservationSubjectTest {

    private RecordingEmailObserver emailObserver;
    private RecordingSmsObserver smsObserver;
    private ReservationSubject reservationSubject;

    @BeforeEach
    void setUp() {
        emailObserver = new RecordingEmailObserver();
        smsObserver = new RecordingSmsObserver();
        NotificationFactory factory =
                new NotificationFactory(emailObserver, smsObserver);
        reservationSubject = new ReservationSubject(factory);
    }

    @Test
    void notifieEmailEtSmsLorsDeLaConfirmation() {
        Reservation reservation = new Reservation();

        reservationSubject.notifierConfirmation(reservation);

        assertEquals(1, emailObserver.confirmations);
        assertEquals(1, smsObserver.confirmations);
        assertEquals(0, emailObserver.annulations);
        assertEquals(0, smsObserver.annulations);
    }

    @Test
    void notifieEmailEtSmsLorsDeLAnnulation() {
        Reservation reservation = new Reservation();

        reservationSubject.notifierAnnulation(reservation);

        assertEquals(1, emailObserver.annulations);
        assertEquals(1, smsObserver.annulations);
        assertEquals(0, emailObserver.confirmations);
        assertEquals(0, smsObserver.confirmations);
    }

    private static class RecordingEmailObserver extends EmailNotificationObserver {
        private int confirmations;
        private int annulations;

        @Override
        public void onReservationConfirmee(Reservation reservation) {
            confirmations++;
        }

        @Override
        public void onReservationAnnulee(Reservation reservation) {
            annulations++;
        }
    }

    private static class RecordingSmsObserver extends SmsNotificationObserver {
        private int confirmations;
        private int annulations;

        @Override
        public void onReservationConfirmee(Reservation reservation) {
            confirmations++;
        }

        @Override
        public void onReservationAnnulee(Reservation reservation) {
            annulations++;
        }
    }
}
