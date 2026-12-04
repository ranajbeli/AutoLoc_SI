package tn.esprit.autoloc.io;

import org.springframework.beans.factory.annotation.Qualifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Agence;

@Component("console")
public class RapportConsoleDecorator implements Rapport {
    private static final Logger log = LoggerFactory.getLogger(RapportConsoleDecorator.class);
    private final Rapport rapport;

    public RapportConsoleDecorator(@Qualifier("rapportBase") Rapport rapport) {
        this.rapport = rapport;
    }

    @Override
    public String entete(Agence agence) {
        String entete = rapport.entete(agence);
        log.info(entete);
        return entete;
    }

    @Override
    public double total(double total) {
        return rapport.total(total);
    }
}
