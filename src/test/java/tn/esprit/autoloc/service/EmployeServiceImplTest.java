package tn.esprit.autoloc.service;

import org.junit.jupiter.api.Test;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.RoleEmploye;
import tn.esprit.autoloc.repository.IEmployeRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class EmployeServiceImplTest {
    @Test
    void updateCopiesEmployeeFields() {
        IEmployeRepository repository = mock(IEmployeRepository.class);
        Employe existing = Employe.builder().id(1L).nom("Ancien").prenom("Nom").role(RoleEmploye.AGENT).build();
        Employe update = Employe.builder().nom("Nouveau").prenom("Prenom").role(RoleEmploye.MANAGER).build();
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Employe result = new EmployeServiceImpl(repository).update(1L, update);

        assertEquals("Nouveau", result.getNom());
        assertEquals("Prenom", result.getPrenom());
        assertEquals(RoleEmploye.MANAGER, result.getRole());
    }
}
