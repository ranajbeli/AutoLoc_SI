package tn.esprit.autoloc.web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.GlobalExceptionHandler;
import tn.esprit.autoloc.web.mapper.VehiculeMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.hamcrest.Matchers.containsString;

@WebMvcTest(VehiculeController.class)
@Import(GlobalExceptionHandler.class)
class VehiculeControllerValidationTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IVehiculeService service;

    @MockitoBean
    private VehiculeMapper vehiculeMapper;

    @Test
    void createRejectsInvalidVehicleWithMessages() throws Exception {
        mockMvc.perform(post("/vehicules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "immatriculation": "",
                                  "marque": "",
                                  "modele": "",
                                  "categorie": null,
                                  "tarifJournalier": -1,
                                  "statut": null
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("immatriculation")))
                .andExpect(jsonPath("$.message", containsString("marque")));
    }

    @Test
    void updateRejectsMissingVehicleFieldsWithMessages() throws Exception {
        mockMvc.perform(put("/vehicules/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "immatriculation": "AA",
                                  "marque": "Toyota",
                                  "modele": "Yaris",
                                  "categorie": "CITADINE",
                                  "tarifJournalier": null,
                                  "statut": "DISPONIBLE"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("tarif journalier")));
    }
}
