package tn.esprit.autoloc.testService.factory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.service.factory.TarificationStrategyFactory;
import tn.esprit.autoloc.service.strategy.ITarificationStrategy;
import tn.esprit.autoloc.service.strategy.TarifLongueDureeStrategy;
import tn.esprit.autoloc.service.strategy.TarifStandardStrategy;
import tn.esprit.autoloc.service.strategy.TarifWeekendStrategy;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class TarificationStrategyFactoryTest {

    private TarificationStrategyFactory factory;

    @BeforeEach
    void setUp() {
        List<ITarificationStrategy> strategies = List.of(
                new TarifStandardStrategy(),
                new TarifWeekendStrategy(),
                new TarifLongueDureeStrategy()
        );

        factory = new TarificationStrategyFactory(strategies);
    }

    @Test
    void retourneLongueDureePourUnSejourDeSeptJours() {
        Reservation reservation = creerReservation(
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2024, 1, 8)
        );

        ITarificationStrategy resultat = factory.resolve(reservation);

        assertInstanceOf(TarifLongueDureeStrategy.class, resultat);
        assertEquals("LONGUE_DUREE", resultat.getCode());
    }

    @Test
    void retourneWeekendPourUnCourtSejourCommençantVendredi() {
        Reservation reservation = creerReservation(
                LocalDate.of(2024, 3, 8),
                LocalDate.of(2024, 3, 10)
        );

        ITarificationStrategy resultat = factory.resolve(reservation);

        assertInstanceOf(TarifWeekendStrategy.class, resultat);
        assertEquals("WEEKEND", resultat.getCode());
    }

    @Test
    void retourneStandardPourUnSejourDeDureeMoyenne() {
        Reservation reservation = creerReservation(
                LocalDate.of(2024, 3, 4),
                LocalDate.of(2024, 3, 8)
        );

        ITarificationStrategy resultat = factory.resolve(reservation);

        assertInstanceOf(TarifStandardStrategy.class, resultat);
        assertEquals("STANDARD", resultat.getCode());
    }

    private Reservation creerReservation(LocalDate debut, LocalDate fin) {
        Reservation reservation = new Reservation();
        reservation.setDateDebut(debut);
        reservation.setDateFin(fin);
        return reservation;
    }
}