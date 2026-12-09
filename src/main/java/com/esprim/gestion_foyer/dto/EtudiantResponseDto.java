package com.esprim.gestion_foyer.dto;

public record EtudiantResponseDto(
        Long idEtudiant,
        String nomEt,
        String prenomEt,
        String ecole
) {
}
