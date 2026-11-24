package tn.esprit.autoloc.web.validator;

import java.time.LocalDate;

import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

import tn.esprit.autoloc.web.dto.ReservationRequestDTO;

@Component
public class ReservationRequestValidator implements Validator {

    @Override
    public boolean supports(Class<?> clazz) {
        return ReservationRequestDTO.class.equals(clazz);
    }

    @Override
    public void validate(Object target, Errors errors) {
        ReservationRequestDTO request = (ReservationRequestDTO) target;
        LocalDate today = LocalDate.now();

        if (request.getDateDebut() != null && request.getDateDebut().isBefore(today)) {
            errors.rejectValue("dateDebut", "reservation.dateDebut.passee",
                    "La date de début ne peut pas être passée");
        }

        if (request.getDateDebut() != null && request.getDateFin() != null
                && !request.getDateFin().isAfter(request.getDateDebut())) {
            errors.rejectValue("dateFin", "reservation.dateFin.invalide",
                    "La date de fin doit être strictement après la date de début");
        }
    }


}