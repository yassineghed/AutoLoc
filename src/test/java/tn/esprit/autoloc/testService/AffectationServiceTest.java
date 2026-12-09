package tn.esprit.autoloc.testService;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.domain.enums.RoleEmploye;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEmployeRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.service.impl.EmployeServiceImpl;
import tn.esprit.autoloc.service.impl.VehiculeServiceImpl;
import tn.esprit.autoloc.web.mapper.VehiculeMapper;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import tn.esprit.autoloc.web.mapper.EmployeMapper;

class AffectationServiceTest {

    private IVehiculeRepository vehiculeRepository;
    private IEmployeRepository employeRepository;
    private IAgenceRepository agenceRepository;
    private VehiculeServiceImpl vehiculeService;
    private EmployeServiceImpl employeService;

    @BeforeEach
    void setUp() {
        vehiculeRepository = mock(IVehiculeRepository.class);
        employeRepository = mock(IEmployeRepository.class);
        agenceRepository = mock(IAgenceRepository.class);
        vehiculeService = new VehiculeServiceImpl(
                vehiculeRepository, agenceRepository, mock(VehiculeMapper.class));
        employeService = new EmployeServiceImpl(
                employeRepository,
                agenceRepository,
                mock(EmployeMapper.class)
        );    }

    @Test
    void affecteOuTransfereUnVehiculeVersUneAgence() {
        Vehicule vehicule = new Vehicule();
        Agence nouvelleAgence = new Agence();
        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(vehicule));
        when(agenceRepository.findById(2L)).thenReturn(Optional.of(nouvelleAgence));

        vehiculeService.affecterVehiculeAAgence(1L, 2L);

        assertSame(nouvelleAgence, vehicule.getAgence());
        verify(vehiculeRepository).save(vehicule);
    }

    @Test
    void desaffecteUnVehiculeDeSonAgence() {
        Vehicule vehicule = new Vehicule();
        vehicule.setAgence(new Agence());
        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(vehicule));

        vehiculeService.desaffecterVehiculeDeAgence(1L);

        assertNull(vehicule.getAgence());
        verify(vehiculeRepository).save(vehicule);
    }

    @Test
    void affecteOuTransfereUnEmployeVersUneAgence() {
        Employe employe = new Employe();
        employe.setAgence(new Agence());
        employe.setRole(RoleEmploye.AGENT);
        Agence nouvelleAgence = new Agence();
        when(employeRepository.findById(1L)).thenReturn(Optional.of(employe));
        when(agenceRepository.findById(2L)).thenReturn(Optional.of(nouvelleAgence));

        employeService.affecterEmployeAAgence(1L, 2L);

        assertSame(nouvelleAgence, employe.getAgence());
        verify(employeRepository).save(employe);
    }

    @Test
    void desaffecteUnEmployeDeSonAgence() {
        Employe employe = new Employe();
        employe.setAgence(new Agence());
        when(employeRepository.findById(1L)).thenReturn(Optional.of(employe));

        employeService.desaffecterEmployeDeAgence(1L);

        assertNull(employe.getAgence());
        verify(employeRepository).save(employe);
    }

    @Test
    void refuseAffectationSiLeVehiculeEstIntrouvable() {
        when(vehiculeRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> vehiculeService.affecterVehiculeAAgence(1L, 2L));
    }

    @Test
    void refuseAffectationSiLEmployeEstIntrouvable() {
        when(employeRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> employeService.affecterEmployeAAgence(1L, 2L));
    }
}