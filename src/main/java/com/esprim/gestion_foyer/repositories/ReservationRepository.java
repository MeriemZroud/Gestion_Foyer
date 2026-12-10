package com.esprim.gestion_foyer.repositories;

import com.esprim.gestion_foyer.entities.Chambre;
import com.esprim.gestion_foyer.entities.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, String> {
    List<Reservation> findByEstValideTrue();
    List<Reservation> findByEtudiantsCin(long cin);

    @Query("SELECT r FROM Chambre c JOIN c.reservations r " +
            "WHERE c.bloc.foyer.universite.nomUniversite = :nom AND r.anneeUniversitaire = :annee")
    List<Reservation> reservationsParAnneeEtUniversite(@Param("annee") String annee, @Param("nom") String nom);


}
