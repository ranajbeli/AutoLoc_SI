package tn.esprit.autoloc.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.RoleEmploye;
import tn.esprit.autoloc.io.RapportFactory;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.calcul.VehiculeOffre;

import java.util.LinkedHashSet;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AgenceServiceImplTest {
    @Mock IAgenceRepository agenceRepository;
    @Mock IVehiculeService vehiculeService;
    @Mock RapportFactory rapportFactory;
    @Mock IEmployeService employeService;

    @Test
    void ajouterEmployesPersistsEmployeesAndUpdatesEffectif() {
        Agence agence = Agence.builder().id(7L).nom("Centre").ville("Tunis").build();
        Agence request = Agence.builder().nom("Centre").ville("Tunis")
                .employes(new LinkedHashSet<>(java.util.List.of(
                        Employe.builder().nom("A").prenom("One").role(RoleEmploye.AGENT).build(),
                        Employe.builder().nom("B").prenom("Two").role(RoleEmploye.MANAGER).build())))
                .build();
        when(agenceRepository.findById(7L)).thenReturn(Optional.of(agence));
        when(agenceRepository.save(any(Agence.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Agence result = new AgenceServiceImpl(agenceRepository, vehiculeService, rapportFactory, employeService)
                .ajouterEmployes(7L, request);

        assertEquals(2, result.getEffectif());
        assertEquals(2, result.getEmployes().size());
        verify(employeService, times(2)).create(any(Employe.class));
        verify(agenceRepository).save(agence);
    }

    @Test
    void ajouterEmployesRejectsExistingEmployeeId() {
        Agence agence = Agence.builder().id(7L).nom("Centre").ville("Tunis").build();
        Agence request = Agence.builder().nom("Centre").ville("Tunis")
                .employes(new LinkedHashSet<>(java.util.List.of(
                        Employe.builder().id(10L).nom("A").prenom("One").role(RoleEmploye.AGENT).build())))
                .build();
        when(agenceRepository.findById(7L)).thenReturn(Optional.of(agence));
        AgenceServiceImpl service = new AgenceServiceImpl(agenceRepository, vehiculeService, rapportFactory, employeService);

        assertThrows(IllegalArgumentException.class, () -> service.ajouterEmployes(7L, request));
        verify(employeService, never()).create(any());
    }

    @Test
    void hasVehiculesReturnsRepositoryState() {
        Agence agence = Agence.builder().id(7L).nom("Centre").ville("Tunis").build();
        when(agenceRepository.findById(7L)).thenReturn(Optional.of(agence));

        assertFalse(new AgenceServiceImpl(agenceRepository, vehiculeService, rapportFactory, employeService)
                .hasVehicules(7L));
    }

    @Test
    void simulerRejectsAgencyWithoutVehicles() {
        Agence agence = Agence.builder().id(7L).nom("Centre").ville("Tunis").build();
        AgenceServiceImpl service = new AgenceServiceImpl(agenceRepository, vehiculeService, rapportFactory, employeService);

        assertThrows(UnsupportedOperationException.class,
                () -> service.simuler(agence, 2, VehiculeOffre.STANDARD));
    }
}
