package tn.esprit.autoloc.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.web.dto.VehiculeDTO;
import tn.esprit.autoloc.web.mapper.VehiculeMapper;
import java.time.LocalDate;
import java.util.List;

import tn.esprit.autoloc.domain.enums.CategorieVehicule;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VehiculeServiceImplTest {

    @Mock
    private IVehiculeRepository vehiculeRepository;

    @Mock
    private IAgenceRepository agenceRepository;

    @Mock
    private VehiculeMapper vehiculeMapper;

    @InjectMocks
    private VehiculeServiceImpl vehiculeService;

    @Test
    void findById_vehiculeExiste_retourneDto() {

        Vehicule vehicule = mock(Vehicule.class);
        VehiculeDTO dto = mock(VehiculeDTO.class);

        when(vehiculeRepository.findById(1L))
                .thenReturn(Optional.of(vehicule));

        when(vehiculeMapper.toDto(vehicule))
                .thenReturn(dto);

        VehiculeDTO resultat = vehiculeService.findById(1L);

        assertSame(dto, resultat);

        verify(vehiculeRepository).findById(1L);
        verify(vehiculeMapper).toDto(vehicule);
    }
    @Test
    void rechercherVehiculesDisponibles_datesValides() {

        LocalDate debut = LocalDate.of(2027, 1, 10);
        LocalDate fin = LocalDate.of(2027, 1, 15);

        Vehicule vehicule = mock(Vehicule.class);
        VehiculeDTO dto = mock(VehiculeDTO.class);

        when(vehiculeRepository.rechercherVehiculesDisponibles(
                "Tunis", CategorieVehicule.BERLINE, debut, fin))
                .thenReturn(List.of(vehicule));

        when(vehiculeMapper.toDto(vehicule))
                .thenReturn(dto);

        List<VehiculeDTO> resultat =
                vehiculeService.rechercherVehiculesDisponibles(
                        "Tunis", CategorieVehicule.BERLINE, debut, fin);

        assertEquals(List.of(dto), resultat);
    }

    @Test
    void findById_vehiculeAbsent_declencheException() {

        when(vehiculeRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> vehiculeService.findById(99L)
        );

        verify(vehiculeRepository).findById(99L);
        verifyNoInteractions(vehiculeMapper);
    }

    @Test
    void rechercherVehiculesDisponibles_datesInvalides() {

        LocalDate debut = LocalDate.of(2027, 1, 15);
        LocalDate fin = LocalDate.of(2027, 1, 10);

        assertThrows(
                IllegalArgumentException.class,
                () -> vehiculeService.rechercherVehiculesDisponibles(
                        "Tunis", CategorieVehicule.BERLINE, debut, fin)
        );

        verifyNoInteractions(vehiculeRepository, vehiculeMapper);
    }
}