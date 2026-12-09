package com.esprim.gestion_foyer.repositories;

import com.esprim.gestion_foyer.entities.Chambre;
import com.esprim.gestion_foyer.entities.TypeChambre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface ChambreRepository extends JpaRepository<Chambre, Long> {
    List<Chambre> findAllByNumeroChambre(Long numeroChambre);
    List<Chambre> findByNumeroChambreIn(List<Long> numChambres);
    long countByTypeC(TypeChambre typeC);


    @Query("SELECT c FROM Chambre c " +
            "WHERE c.bloc.foyer.universite.nomUniversite = :nom")
    List<Chambre> trouverChambreParNomUniversite(@Param("nom") String nom);


    @Query("SELECT c FROM Chambre c WHERE c.bloc.idBloc = :idBloc AND c.typeC = :typeC")
    List<Chambre> getChambreParBlocEtType(@Param("idBloc") Long idBloc, @Param("typeC") TypeChambre typeC);
    Chambre findByReservations_IdReservation(String idReservation);
}

