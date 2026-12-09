package com.esprim.gestion_foyer.mapper;

import com.esprim.gestion_foyer.dto.EtudiantRequestDto;
import com.esprim.gestion_foyer.dto.EtudiantResponseDto;
import com.esprim.gestion_foyer.entities.Etudiant;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.time.LocalDate;
@Mapper(componentModel = "spring")
public interface EtudiantMapper {
    // RequestDto -> entité : l'id et les réservations ne viennent pas duclient
    @Mapping(target = "idEtudiant", ignore = true)
    @Mapping(target = "reservations", ignore = true)
    Etudiant toEntity(EtudiantRequestDto dto);
    // entité -> ResponseDto : MapStruct copie les champs de même nom
    EtudiantResponseDto toResponseDto(Etudiant etudiant);
    // Utilisée automatiquement pour dateNaissance (LocalDate ->java.sql.Date de l'entité)
    default java.sql.Date toSqlDate(LocalDate date) {
        return date == null ? null : java.sql.Date.valueOf(date);
    }
}
