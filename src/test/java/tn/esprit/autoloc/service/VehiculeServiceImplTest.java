package tn.esprit.autoloc.service;

import org.junit.jupiter.api.Test;
import tn.esprit.autoloc.calcul.OffreStrategyFactory;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class VehiculeServiceImplTest {
    @Test
    void calculatesTarifUsingSelectedStrategy() {
        IVehiculeRepository vehicleRepository = mock(IVehiculeRepository.class);
        OffreStrategyFactory factory = mock(OffreStrategyFactory.class);
        IAgenceRepository agencyRepository = mock(IAgenceRepository.class);
        IEquipementRepository equipmentRepository = mock(IEquipementRepository.class);
        when(factory.forOffer(VehiculeOffre.STANDARD)).thenReturn((tarif, jours) -> tarif * jours);
        Vehicule vehicle = Vehicule.builder().tarifJournalier(BigDecimal.valueOf(120)).build();

        double total = new VehiculeServiceImpl(vehicleRepository, factory, agencyRepository, equipmentRepository)
                .calculTarif(vehicle, 3, VehiculeOffre.STANDARD);

        assertEquals(360.0, total);
    }

    @Test
    void desaffecteVehicleFromAgency() {
        IVehiculeRepository vehicleRepository = mock(IVehiculeRepository.class);
        Agence agency = Agence.builder().id(1L).nom("Centre").ville("Tunis").build();
        Vehicule vehicle = Vehicule.builder().id(2L).immatriculation("T-2").agence(agency).build();
        when(vehicleRepository.findById(2L)).thenReturn(Optional.of(vehicle));
        when(vehicleRepository.save(vehicle)).thenReturn(vehicle);

        Vehicule result = new VehiculeServiceImpl(vehicleRepository, mock(OffreStrategyFactory.class),
                mock(IAgenceRepository.class), mock(IEquipementRepository.class)).desaffecte(2L);

        assertEquals(null, result.getAgence());
        verify(vehicleRepository).save(vehicle);
    }

    @Test
    void affecterAgenceUpdatesVehicleRelation() {
        IVehiculeRepository vehicleRepository = mock(IVehiculeRepository.class);
        IAgenceRepository agencyRepository = mock(IAgenceRepository.class);
        Vehicule vehicle = Vehicule.builder().id(2L).immatriculation("T-2").build();
        Agence agency = Agence.builder().id(1L).nom("Centre").ville("Tunis").build();
        when(vehicleRepository.findById(2L)).thenReturn(Optional.of(vehicle));
        when(agencyRepository.findById(1L)).thenReturn(Optional.of(agency));
        when(vehicleRepository.save(vehicle)).thenReturn(vehicle);

        Vehicule result = new VehiculeServiceImpl(vehicleRepository, mock(OffreStrategyFactory.class),
                agencyRepository, mock(IEquipementRepository.class)).affecterAgence(2L, 1L);

        assertEquals(agency, result.getAgence());
        assertEquals(1, agency.getVehicules().size());
    }

    @Test
    void affecterEquipementUpdatesBothSides() {
        IVehiculeRepository vehicleRepository = mock(IVehiculeRepository.class);
        IEquipementRepository equipmentRepository = mock(IEquipementRepository.class);
        Vehicule vehicle = Vehicule.builder().id(2L).immatriculation("T-2").build();
        Equipement equipment = Equipement.builder().id(3L).libelle("GPS").build();
        when(vehicleRepository.findById(2L)).thenReturn(Optional.of(vehicle));
        when(equipmentRepository.findById(3L)).thenReturn(Optional.of(equipment));
        when(vehicleRepository.save(vehicle)).thenReturn(vehicle);

        Vehicule result = new VehiculeServiceImpl(vehicleRepository, mock(OffreStrategyFactory.class),
                mock(IAgenceRepository.class), equipmentRepository).affecterEquipement(2L, 3L);

        assertEquals(1, result.getEquipements().size());
        assertEquals(1, equipment.getVehicules().size());
    }
}
