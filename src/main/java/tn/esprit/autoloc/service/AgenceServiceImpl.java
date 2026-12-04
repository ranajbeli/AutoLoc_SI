package tn.esprit.autoloc.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.io.Rapport;
import tn.esprit.autoloc.io.RapportFactory;
import tn.esprit.autoloc.io.RapportType;
import tn.esprit.autoloc.repository.IAgenceRepository;

import java.util.Collections;

@Service
public class AgenceServiceImpl extends GenericServiceImpl<Agence, Long> implements IAgenceService {
    private final IAgenceRepository agenceRepository;
    private final IVehiculeService vehiculeService;
    private final RapportFactory rapportFactory;
    private final IEmployeService employeService;

    public AgenceServiceImpl(IAgenceRepository agenceRepository,
                             IVehiculeService vehiculeService,
                             RapportFactory rapportFactory,
                             IEmployeService employeService) {
        super(agenceRepository);
        this.agenceRepository = agenceRepository;
        this.vehiculeService = vehiculeService;
        this.rapportFactory = rapportFactory;
        this.employeService = employeService;
    }

    @Override protected String entityName() { return "Agence"; }
    @Override protected Long getId(Agence agence) { return agence.getId(); }

    @Override
    protected void copyFields(Agence source, Agence target) {
        target.setNom(source.getNom());
        target.setVille(source.getVille());
        target.setAdresse(source.getAdresse());
        target.setTelephone(source.getTelephone());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasVehicules(Long id) {
        return !findById(id).getVehicules().isEmpty();
    }

    @Override
    @Transactional(readOnly = true)
    public String simuler(Agence agence, int nbJours, VehiculeOffre offre) {
        if (agence == null) {
            throw new IllegalArgumentException("L'agence est obligatoire.");
        }
        if (nbJours <= 0) {
            throw new IllegalArgumentException("Le nombre de jours doit être supérieur à zéro.");
        }
        if (offre == null) {
            throw new IllegalArgumentException("L'offre est obligatoire.");
        }

        if (agence.getVehicules().isEmpty()) {
            throw new UnsupportedOperationException("La simulation nécessite au moins un véhicule affecté à l'agence.");
        }

        Rapport rapport = rapportFactory.create(RapportType.CONSOLE);
        StringBuilder stringBuilder = new StringBuilder(rapport.entete(agence));

        double total = 0;
        for (Vehicule vehicule : agence.getVehicules()) {
            total += vehiculeService.calculTarif(vehicule, nbJours, offre);
        }

        stringBuilder.append("Total de vehicules: ")
                .append(rapport.total(total))
                .append("\n");
        return stringBuilder.toString();
    }

    @Override
    @Transactional
    public Agence ajouterEmployes(Long agenceId, Agence agenceAvecEmployes) {
        if (agenceAvecEmployes == null) {
            throw new IllegalArgumentException("Les données de l'agence sont obligatoires.");
        }

        Agence agence = findById(agenceId);
        copyFields(agenceAvecEmployes, agence);

        for (Employe employe : agenceAvecEmployes.getEmployes() == null
                ? Collections.<Employe>emptySet()
                : agenceAvecEmployes.getEmployes()) {
            if (employe.getId() != null) {
                throw new IllegalArgumentException("Les nouveaux employés ne doivent pas avoir d'identifiant.");
            }
            agence.addEmploye(employe);
            employeService.create(employe);
        }

        agence.setEffectif(agence.getEmployes().size());
        return agenceRepository.save(agence);
    }
}
