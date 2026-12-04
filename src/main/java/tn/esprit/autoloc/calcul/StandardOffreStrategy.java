package tn.esprit.autoloc.calcul;

import org.springframework.stereotype.Component;

@Component("standard")
public class StandardOffreStrategy implements OffreTarificationStrategy {
    @Override
    public double calculer(double tarifJournalier, int nombreJours) {
        return tarifJournalier * nombreJours;
    }
}
