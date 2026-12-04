package tn.esprit.autoloc.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.calcul.OffreStrategyFactory;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.util.List;

@Service
@Transactional
public class VehiculeServiceImpl extends GenericServiceImpl<Vehicule, Long> implements IVehiculeService {
    private final IVehiculeRepository vehiculeRepository;
    private final OffreStrategyFactory offreStrategyFactory;
    private final IAgenceRepository agenceRepository;
    private final IEquipementRepository equipementRepository;

    public VehiculeServiceImpl(IVehiculeRepository vehiculeRepository,
                               OffreStrategyFactory offreStrategyFactory,
                               IAgenceRepository agenceRepository,
                               IEquipementRepository equipementRepository) {
        super(vehiculeRepository);
        this.vehiculeRepository = vehiculeRepository;
        this.offreStrategyFactory = offreStrategyFactory;
        this.agenceRepository = agenceRepository;
        this.equipementRepository = equipementRepository;
    }

    @Override protected String entityName() { return "Véhicule"; }
    @Override protected Long getId(Vehicule vehicule) { return vehicule.getId(); }

    @Override
    public Vehicule create(Vehicule vehicule) {
        if (vehicule.getAgence() != null && vehicule.getAgence().getId() != null) {
            vehicule.setAgence(agenceRepository.getReferenceById(vehicule.getAgence().getId()));
        }
        return super.create(vehicule);
    }

    @Override
    protected void copyFields(Vehicule source, Vehicule target) {
        target.setImmatriculation(source.getImmatriculation());
        target.setMarque(source.getMarque());
        target.setModele(source.getModele());
        target.setCategorie(source.getCategorie());
        target.setTarifJournalier(source.getTarifJournalier());
        target.setStatut(source.getStatut());
        if (source.getAgence() != null && source.getAgence().getId() != null) {
            target.setAgence(agenceRepository.getReferenceById(source.getAgence().getId()));
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Vehicule> findPaged(Pageable pageable) { return vehiculeRepository.findAll(pageable); }

    @Override
    @Transactional(readOnly = true)
    public List<Vehicule> findAvailable(String ville, CategorieVehicule categorie) {
        return vehiculeRepository.findByAgenceVilleIgnoreCaseAndCategorieAndStatut(
                ville, categorie, StatutVehicule.DISPONIBLE);
    }

    @Override
    public double calculTarif(
            Vehicule vehicule,
            int nbJours,
            VehiculeOffre offre
    ) {
        double tarifJournalier = vehicule.getTarifJournalier().doubleValue();
        return offreStrategyFactory.forOffer(offre)
                .calculer(tarifJournalier, nbJours);
    }

    @Override
    public Vehicule desaffecte(Long vehiculeId) {
        Vehicule vehicule = findById(vehiculeId);
        if (vehicule.getAgence() != null) {
            vehicule.getAgence().removeVehicule(vehicule);
        }
        vehicule.setAgence(null);
        return vehiculeRepository.save(vehicule);
    }

    @Override

    public Vehicule affecterAgence(Long vehiculeId, Long agenceId) {
        Vehicule vehicule = findById(vehiculeId);
        Agence agence = agenceRepository.findById(agenceId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Agence introuvable avec l'identifiant " + agenceId));

        if (vehicule.getAgence() != null && vehicule.getAgence() != agence) {
            vehicule.getAgence().removeVehicule(vehicule);
        }
        agence.addVehicule(vehicule);
        return vehiculeRepository.save(vehicule);
    }

    @Override
    public Vehicule affecterEquipement(Long vehiculeId, Long equipementId) {
        Vehicule vehicule = findById(vehiculeId);
        Equipement equipement = equipementRepository.findById(equipementId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Equipement introuvable avec l'identifiant " + equipementId));

        vehicule.getEquipements().add(equipement);
        equipement.getVehicules().add(vehicule);
        return vehiculeRepository.save(vehicule);
    }
}
