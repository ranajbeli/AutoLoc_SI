package tn.esprit.autoloc.service;

import org.junit.jupiter.api.Test;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.repository.IPaiementRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class PaiementServiceImplTest {
    @Test
    void delegatesPaymentQueriesToRepository() {
        IPaiementRepository repository = mock(IPaiementRepository.class);
        Paiement paiement = new Paiement();
        when(repository.findAll()).thenReturn(List.of(paiement));
        when(repository.findById(2L)).thenReturn(Optional.of(paiement));
        when(repository.findByContratId(3L)).thenReturn(List.of(paiement));
        PaiementServiceImpl service = new PaiementServiceImpl(repository);

        assertEquals(1, service.findAll().size());
        assertEquals(paiement, service.findById(2L));
        assertEquals(1, service.findByContratId(3L).size());
        verify(repository).findByContratId(3L);
    }

    @Test
    void findByIdThrowsWhenPaymentDoesNotExist() {
        IPaiementRepository repository = mock(IPaiementRepository.class);
        when(repository.findById(99L)).thenReturn(Optional.empty());
        PaiementServiceImpl service = new PaiementServiceImpl(repository);

        assertThrows(RuntimeException.class, () -> service.findById(99L));
    }
}
