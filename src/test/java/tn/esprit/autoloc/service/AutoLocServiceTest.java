package tn.esprit.autoloc.service;

import org.junit.jupiter.api.Test;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.BadRequestException;
import tn.esprit.autoloc.repository.*;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class AutoLocServiceTest {
    @Test
    void rejectsReservationWithoutExistingRelations() {
        AutoLocService service = new AutoLocService(mock(IVehiculeRepository.class), mock(IEquipementRepository.class),
                mock(IClientRepository.class), mock(IEmployeRepository.class), mock(IReservationRepository.class),
                mock(IContratRepository.class), mock(IMaintenanceRepository.class), mock(IAgenceRepository.class));
        Reservation reservation = Reservation.builder()
                .dateDebut(LocalDate.now().plusDays(1))
                .dateFin(LocalDate.now().plusDays(2))
                .build();

        assertThrows(BadRequestException.class, () -> service.create(reservation));
    }

    @Test
    void createsReservationWithExistingRelations() {
        IClientRepository clients = mock(IClientRepository.class);
        IVehiculeRepository vehicles = mock(IVehiculeRepository.class);
        IReservationRepository reservations = mock(IReservationRepository.class);
        Client client = Client.builder().id(1L).build();
        Vehicule vehicle = Vehicule.builder().id(2L).build();
        when(clients.getReferenceById(1L)).thenReturn(client);
        when(vehicles.getReferenceById(2L)).thenReturn(vehicle);
        when(reservations.save(any(Reservation.class))).thenAnswer(invocation -> invocation.getArgument(0));
        AutoLocService service = new AutoLocService(vehicles, mock(IEquipementRepository.class), clients,
                mock(IEmployeRepository.class), reservations, mock(IContratRepository.class),
                mock(IMaintenanceRepository.class), mock(IAgenceRepository.class));
        Reservation reservation = Reservation.builder().dateDebut(java.time.LocalDate.now().plusDays(1))
                .dateFin(java.time.LocalDate.now().plusDays(2)).client(client).vehicule(vehicle).build();

        Reservation result = service.create(reservation);

        assertEquals(client, result.getClient());
        assertEquals(vehicle, result.getVehicule());
        verify(reservations).save(reservation);
    }
}
