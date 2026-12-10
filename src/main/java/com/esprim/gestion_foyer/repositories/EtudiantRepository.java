package com.esprim.gestion_foyer.repositories;

import com.esprim.gestion_foyer.entities.Etudiant;
import com.esprim.gestion_foyer.entities.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
@Repository
public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {
   List<Etudiant> findByDateNaissanceBetween(Date startDate, Date endDate);
   List<Etudiant> findByEcole(String ecole);


   Etudiant findByCin(long cin);
   @Query("SELECT r FROM Chambre c JOIN c.reservations r " +
           "WHERE c.bloc.foyer.universite.nomUniversite = :nom AND r.anneeUniversitaire = :annee")
   List<Reservation> reservationsParAnneeEtUniversite(@Param("annee") String annee, @Param("nom") String nom);
}
