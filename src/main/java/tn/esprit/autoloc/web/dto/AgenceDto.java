package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.NotBlank;


public record AgenceDto(

        Long id,
        @NotBlank(message = "Le nom de l'agence est obligatoire") String nom,
        @NotBlank(message = "La ville de l'agence est obligatoire") String ville,
        String adresse,
        String telephone,
        Integer effectif
) {
}
