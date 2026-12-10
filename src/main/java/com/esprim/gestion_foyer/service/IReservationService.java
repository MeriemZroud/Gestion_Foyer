package com.esprim.gestion_foyer.service;

import com.esprim.gestion_foyer.dto.ReservationResponseDto;
import com.esprim.gestion_foyer.entities.Reservation;

import java.util.Date;
import java.util.List;

public interface IReservationService {
   // public List<Reservation> retrieveAllReservations();
    public Reservation retrieveReservation(String reservationId);
    public Reservation addReservation(Reservation r);
    public void removeReservation(String reservationId);
    public Reservation modifyReservation(Reservation reservation);
     Reservation ajouterReservation(Long idBloc , Long cinEtudiant);
    public List<ReservationResponseDto> retrieveAllReservations();
    List<ReservationResponseDto> retrieveReservationsByCin(Long cinEtudiant);
 Reservation annulerReservation(Long cinEtudiant);
 List<Reservation> getReservationParAnneeUniversitaireEtNomUniversite(Date anneeUniversite, String nomUniversite);
}
