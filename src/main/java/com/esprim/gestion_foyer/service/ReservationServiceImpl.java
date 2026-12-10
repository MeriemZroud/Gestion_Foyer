package com.esprim.gestion_foyer.service;

import com.esprim.gestion_foyer.entities.*;
import com.esprim.gestion_foyer.mapper.EtudiantMapper;
import com.esprim.gestion_foyer.repositories.BlocRepository;
import com.esprim.gestion_foyer.repositories.EtudiantRepository;
import com.esprim.gestion_foyer.repositories.ReservationRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static com.esprim.gestion_foyer.entities.TypeChambre.SIMPLE;
import static com.esprim.gestion_foyer.entities.TypeChambre.TRIPLE;
import com.esprim.gestion_foyer.dto.ReservationResponseDto;
import com.esprim.gestion_foyer.mapper.ReservationMapper;
import com.esprim.gestion_foyer.repositories.ChambreRepository;
@Service
public class ReservationServiceImpl implements IReservationService {
    @Autowired
    private ReservationRepository reservationRepository;
    @Autowired
    private BlocRepository blocRepository;
    @Autowired
    private EtudiantRepository etudiantRepository;
    @Autowired
    private ChambreRepository chambreRepository;
    @Autowired
    private ReservationMapper reservationMapper;

    //@Override
    //public List<Reservation> retrieveAllReservations() {
      //  return reservationRepository.findAll();
    //}

    @Override
    public Reservation retrieveReservation(String reservationId) {
        return reservationRepository.findById(reservationId).get();
    }

    @Override
    public Reservation addReservation(Reservation r) {
        return reservationRepository.save(r);
    }

    @Override
    public void removeReservation(String reservationId) {
        reservationRepository.deleteById(reservationId);
    }

    @Override
    public Reservation modifyReservation(Reservation reservation) {
        return reservationRepository.save(reservation);
    }


    //@Override
    //@Transactional
    //public Reservation ajouterReservation(Long idBloc, Long cinEtudiant) {
        //Bloc bloc = blocRepository.findById(idBloc)
          //      .orElseThrow(() -> new IllegalArgumentException("Bloc introuvable : " + idBloc));
        //Etudiant etudiant = etudiantRepository.findByCin(cinEtudiant);
        //if (etudiant == null) {
          //  throw new IllegalStateException("Etudiant introuvable : " + cinEtudiant);
        //}
        //String annee = calculerAnneeUniversitaire(LocalDate.now());

        //for (Chambre c : bloc.getChambres()) {
            //for (Reservation r : c.getReservations()) {
                //if (r.getAnneeUniversitaire().equals(annee) && r.getEtudiants().contains(etudiant)) {
              //      throw new IllegalStateException("L'etudiant a deja une reservation dans ce bloc cette annee");
            //    }
          //  }
        //}

       // Chambre chambre = bloc.getChambres().stream()
              //  .filter(c -> nombreEtudiants(c, annee) < capacite(c.getTypeC()))
            //    .findFirst()
          //      .orElseThrow(() -> new IllegalStateException("Aucune chambre disponible dans ce bloc"));

        // une reservation par chambre et par annee
        //String idReservation = annee + "-" + bloc.getNomBloc() + "-" + chambre.getNumeroChambre();
        //Reservation reservation = reservationRepository.findById(idReservation).orElse(null);

        //if (reservation == null) {
           // reservation = new Reservation(idReservation, annee, true, new ArrayList<>());
           // reservation = reservationRepository.save(reservation);
          //  chambre.getReservations().add(reservation);
        //}
       // reservation.getEtudiants().add(etudiant);
     //   return reservation;
   // }

    private long nombreEtudiants(Chambre chambre, String annee) {
        return chambre.getReservations().stream()
                .filter(r -> r.getAnneeUniversitaire().equals(annee))
                .mapToLong(r -> r.getEtudiants().size())
                .sum();
    }

    private int capacite(TypeChambre type) {
        return switch (type) {
            case SIMPLE -> 1;
            case DOUBLE -> 2;
            case TRIPLE -> 3;
        };
    }

    // annee universitaire : du 1er septembre au 31 aout
    private String calculerAnneeUniversitaire(LocalDate date) {
        int debut = date.getMonthValue() >= 9 ? date.getYear() : date.getYear() - 1;
        return debut + "-" + (debut + 1);
    }
    @Override
    @Transactional
    public List<ReservationResponseDto> retrieveAllReservations() {
        return reservationRepository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional
    public List<ReservationResponseDto> retrieveReservationsByCin(Long cinEtudiant) {
        return reservationRepository.findByEtudiantsCin(cinEtudiant).stream()
                .map(this::toDto)
                .toList();
    }

    private ReservationResponseDto toDto(Reservation r) {
        Chambre chambre = chambreRepository.findByReservations_IdReservation(r.getIdReservation());
        return reservationMapper.toDto(r, chambre);
    }
    @Override
    @Transactional
    public Reservation ajouterReservation(Long idBloc, Long cinEtudiant) {
        Bloc bloc = blocRepository.findById(idBloc)
                .orElseThrow(() -> new IllegalArgumentException("Bloc introuvable : " + idBloc));
        Etudiant etudiant = etudiantRepository.findByCin(cinEtudiant);
        if (etudiant == null) {
            throw new IllegalStateException("Etudiant introuvable : " + cinEtudiant);
        }
        String annee = calculerAnneeUniversitaire(LocalDate.now());

        for (Chambre c : bloc.getChambres()) {
            for (Reservation r : c.getReservations()) {
                if (r.getAnneeUniversitaire().equals(annee) && r.getEtudiants().contains(etudiant)) {
                    throw new IllegalStateException("L'etudiant a deja une reservation dans ce bloc cette annee");
                }
            }
        }

        Chambre chambre = bloc.getChambres().stream()
                .filter(c -> nombreEtudiants(c, annee) < capacite(c.getTypeC()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Aucune chambre disponible dans ce bloc"));

        // numReservation : numChambre-nomBloc-anneeUniversitaire
        String idReservation = chambre.getNumeroChambre() + "-" + bloc.getNomBloc() + "-" + annee;
        Reservation reservation = reservationRepository.findById(idReservation).orElse(null);

        if (reservation == null) {
            reservation = new Reservation(idReservation, annee, true, new ArrayList<>());
            reservation = reservationRepository.save(reservation);
            chambre.getReservations().add(reservation);
        } else if (!reservation.isEstValide()) {
            // réservation annulée auparavant : on la réactive
            reservation.setEstValide(true);
            chambre.getReservations().add(reservation);
        }
        reservation.getEtudiants().add(etudiant);
        return reservation;
    }
    @Override
    public List<Reservation> getReservationParAnneeUniversitaireEtNomUniversite(Date anneeUniversite, String nomUniversite) {
        String annee = calculerAnneeUniversitaire(new java.sql.Date(anneeUniversite.getTime()).toLocalDate());
        return reservationRepository.reservationsParAnneeEtUniversite(annee, nomUniversite);
    }
    @Override
    @Transactional
    public Reservation annulerReservation(Long cinEtudiant) {
        String annee = calculerAnneeUniversitaire(LocalDate.now());
        Reservation reservation = reservationRepository.findByEtudiantsCin(cinEtudiant).stream()
                .filter(r -> r.isEstValide() && annee.equals(r.getAnneeUniversitaire()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Aucune réservation valide pour le CIN " + cinEtudiant));

        // désaffecter l'étudiant
        reservation.getEtudiants().removeIf(e -> cinEtudiant.equals(e.getCin()));

        // plus personne dans la chambre : réservation annulée et chambre libérée
        if (reservation.getEtudiants().isEmpty()) {
            reservation.setEstValide(false);
            Chambre chambre = chambreRepository.findByReservations_IdReservation(reservation.getIdReservation());
            if (chambre != null) {
                chambre.getReservations().remove(reservation);
            }
        }
        return reservation;
    }
}
