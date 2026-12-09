package com.esprim.gestion_foyer.dto;

import java.util.List;

public record ReservationResponseDto(
        String idReservation,
        String anneeUniversitaire,
        boolean estValide,
        String numeroChambre,
        String typeChambre,
        String nomBloc,
        List<String> etudiants
) {
}
