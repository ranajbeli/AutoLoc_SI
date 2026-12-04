package tn.esprit.autoloc.calcul;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

class OffreStrategyFactoryTest {
    @Test
    void selectsStrategyByOfferName() {
        OffreTarificationStrategy strategy = mock(OffreTarificationStrategy.class);
        OffreStrategyFactory factory = new OffreStrategyFactory(Map.of("standard", strategy));

        assertSame(strategy, factory.forOffer(VehiculeOffre.STANDARD));
    }

    @Test
    void rejectsMissingStrategy() {
        OffreStrategyFactory factory = new OffreStrategyFactory(Map.of());

        assertThrows(IllegalArgumentException.class, () -> factory.forOffer(VehiculeOffre.STANDARD));
    }
}
