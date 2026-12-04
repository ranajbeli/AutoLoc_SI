
# Impact faible

* Résolu : renommage du paramètre générique `ID` en `K` (`java:S119`).
* Résolu : suppression de l'import inutilisé `BadRequestException` (`java:S1128`).
* Résolu : séparation des instructions conditionnelles dans `AutoLocService` (`java:S2681`).

# Impact moyen

* Résolu : ajout d'accolades aux `if` condensés (`java:S3972`).
* Résolu : noms de beans explicites en camelCase (`java:S6830`).
* Résolu : remplacement de `System.out` par un logger (`java:S106`).
* Résolu : utilisation d'une `Clock` explicite pour les dates (`java:S8688`).

# Impact important

* Résolu : le lambda du test ne contient plus qu'un seul appel susceptible de lever une exception (`java:S5778`).
* Résolu pour les agences et les véhicules : les contrôleurs utilisent désormais des DTO MapStruct au lieu d'exposer directement les entités.
* À traiter pour les autres contrôleurs historiques qui exposent encore leurs entités directement (`java:S4684`).
