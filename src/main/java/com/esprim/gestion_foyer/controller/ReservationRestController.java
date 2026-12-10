package com.esprim.gestion_foyer.controller;

import com.esprim.gestion_foyer.entities.Reservation;
import com.esprim.gestion_foyer.service.IReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import com.esprim.gestion_foyer.dto.ReservationResponseDto;
@Tag(name = "Gestion Reservation")
@RestController
@RequestMapping("/reservation")
public class ReservationRestController {
    @Autowired
    private IReservationService reservationService;

   // @Operation(description = "récupérer toutes les réservations de la base de données")
    // http://localhost:8085/foyer/reservation/retrieve-all-reservations
    //@GetMapping("/retrieve-all-reservations")
   // public List<Reservation> getReservations() {
     //   return reservationService.retrieveAllReservations();
    //}

    @Operation(description = "récupérer une réservation par son id")
    // http://localhost:8085/foyer/reservation/retrieve-reservation/2025-2026-B1-101
    @GetMapping("/retrieve-reservation/{reservation-id}")
    public Reservation retrieveReservation(@PathVariable("reservation-id") String reservationId) {
        return reservationService.retrieveReservation(reservationId);
    }

    @Operation(description = "ajouter une réservation")
    // http://localhost:8085/foyer/reservation/add-reservation
    @PostMapping("/add-reservation")
    public Reservation addReservation(@RequestBody Reservation r) {
        return reservationService.addReservation(r);
    }

    @Operation(description = "supprimer une réservation par son id")
    // http://localhost:8085/foyer/reservation/remove-reservation/2025-2026-B1-101
    @DeleteMapping("/remove-reservation/{reservation-id}")
    public void removeReservation(@PathVariable("reservation-id") String reservationId) {
        reservationService.removeReservation(reservationId);
    }

    @Operation(description = "modifier une réservation")
    // http://localhost:8085/foyer/reservation/modify-reservation
    @PutMapping("/modify-reservation")
    public Reservation modifyReservation(@RequestBody Reservation reservation) {
        return reservationService.modifyReservation(reservation);
    }

    @Operation(description = "ajouter une réservation pour un étudiant dans un bloc")
    // http://localhost:8085/foyer/reservation/ajouter-reservation/1/12345678
    @PostMapping("/ajouter-reservation/{idBloc}/{cin}")
    public Reservation ajouterReservation(@PathVariable("idBloc") Long idBloc,
                                          @PathVariable("cin") Long cin) {
        return reservationService.ajouterReservation(idBloc, cin);
    }
    @Operation(description = "récupérer les réservations d'un étudiant par son CIN")
// http://localhost:8085/foyer/reservation/reservations/etudiant/12345678
    @GetMapping("/reservations/etudiant/{cinEtudiant}")
    public List<ReservationResponseDto> getReservationsByCin(@PathVariable("cinEtudiant") Long cinEtudiant) {
        return reservationService.retrieveReservationsByCin(cinEtudiant);
    }
    @Operation(description = "récupérer toutes les réservations de la base de données")
// http://localhost:8085/tpfoyer/reservation/retrieve-all-reservations
    @GetMapping("/retrieve-all-reservations")
    public List<ReservationResponseDto> getReservations() {
        return reservationService.retrieveAllReservations();
    }
    @Operation(description = "annuler la réservation d'un étudiant par son CIN")
    @PutMapping("/annuler-reservation/{cinEtudiant}")
    public Reservation annulerReservation(@PathVariable("cinEtudiant") Long cinEtudiant) {
        return reservationService.annulerReservation(cinEtudiant);
    }

    @Operation(description = "réservations d'une année universitaire pour une université")
// .../reservation/reservations-par-annee?date=2026-10-01&nomUniversite=ESPRIT
    @GetMapping("/reservations-par-annee")
    public List<Reservation> getReservationParAnnee(
            @RequestParam("date") @DateTimeFormat(pattern = "yyyy-MM-dd") Date date,
            @RequestParam("nomUniversite") String nomUniversite) {
        return reservationService.getReservationParAnneeUniversitaireEtNomUniversite(date, nomUniversite);
    }
}