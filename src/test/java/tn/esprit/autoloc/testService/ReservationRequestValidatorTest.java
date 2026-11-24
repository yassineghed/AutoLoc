package tn.esprit.autoloc.testService;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.Errors;

import tn.esprit.autoloc.web.dto.ReservationRequestDTO;
import tn.esprit.autoloc.web.validator.ReservationRequestValidator;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReservationRequestValidatorTest {

    private ReservationRequestValidator validator;

    @BeforeEach
    void setUp() {
        validator = new ReservationRequestValidator();
    }

    @Test
    void rejetteUneDateDeDebutDansLePasse() {
        ReservationRequestDTO request = request(LocalDate.now().minusDays(1), LocalDate.now().plusDays(1));
        Errors errors = errorsFor(request);

        validator.validate(request, errors);

        assertTrue(errors.hasFieldErrors("dateDebut"));
    }

    @Test
    void rejetteUneDateDeFinEgaleAuDebut() {
        LocalDate dateDebut = LocalDate.now().plusDays(1);
        ReservationRequestDTO request = request(dateDebut, dateDebut);
        Errors errors = errorsFor(request);

        validator.validate(request, errors);

        assertTrue(errors.hasFieldErrors("dateFin"));
    }

    @Test
    void rejetteUneDateDeFinAvantLeDebut() {
        LocalDate dateDebut = LocalDate.now().plusDays(2);
        ReservationRequestDTO request = request(dateDebut, dateDebut.minusDays(1));
        Errors errors = errorsFor(request);

        validator.validate(request, errors);

        assertTrue(errors.hasFieldErrors("dateFin"));
    }

    @Test
    void accepteDesDatesValides() {
        ReservationRequestDTO request = request(LocalDate.now(), LocalDate.now().plusDays(1));
        Errors errors = errorsFor(request);

        validator.validate(request, errors);

        assertFalse(errors.hasErrors());
    }

    private ReservationRequestDTO request(LocalDate dateDebut, LocalDate dateFin) {
        return ReservationRequestDTO.builder()
                .clientId(1L)
                .vehiculeId(1L)
                .dateDebut(dateDebut)
                .dateFin(dateFin)
                .build();
    }

    private Errors errorsFor(ReservationRequestDTO request) {
        return new BeanPropertyBindingResult(request, "reservationRequest");
    }
}