package com.esprim.gestion_foyer.mapper;

import com.esprim.gestion_foyer.dto.ReservationResponseDto;
import com.esprim.gestion_foyer.entities.Chambre;
import com.esprim.gestion_foyer.entities.Etudiant;
import com.esprim.gestion_foyer.entities.Reservation;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
@Mapper(componentModel = "spring")

public interface ReservationMapper {

    @Mapping(target = "idReservation", source = "reservation.idReservation")
    @Mapping(target = "anneeUniversitaire", source = "reservation.anneeUniversitaire")
    @Mapping(target = "estValide", source = "reservation.estValide")
    @Mapping(target = "etudiants", source = "reservation.etudiants")
    @Mapping(target = "numeroChambre", source = "chambre.numeroChambre")
    @Mapping(target = "typeChambre", source = "chambre.typeC")
    @Mapping(target = "nomBloc", source = "chambre.bloc.nomBloc")
    ReservationResponseDto toDto(Reservation reservation, Chambre chambre);

    // Etudiant -> "Nom Prénom" (utilisée pour chaque élément de la liste)
    default String etudiantToNomPrenom(Etudiant e) {
        return e == null ? null : e.getNomEt() + " " + e.getPrenomEt();
    }
}
