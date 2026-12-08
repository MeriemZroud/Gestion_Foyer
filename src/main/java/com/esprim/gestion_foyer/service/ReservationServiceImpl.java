package com.esprim.gestion_foyer.service;

import com.esprim.gestion_foyer.entities.Bloc;
import com.esprim.gestion_foyer.entities.Chambre;
import com.esprim.gestion_foyer.entities.Etudiant;
import com.esprim.gestion_foyer.entities.Reservation;
import com.esprim.gestion_foyer.repositories.BlocRepository;
import com.esprim.gestion_foyer.repositories.EtudiantRepository;
import com.esprim.gestion_foyer.repositories.ReservationRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static com.esprim.gestion_foyer.entities.TypeChambre.SIMPLE;

@Service
public class ReservationServiceImpl implements IReservationService {
    @Autowired
    private ReservationRepository reservationRepository;
    @Autowired
    private BlocRepository blocRepository;
    @Autowired
    private EtudiantRepository etudiantRepository;
    @Override
    public List<Reservation> retrieveAllReservations() {
        return reservationRepository.findAll();
    }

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


    @Override
    @Transactional
    public Reservation ajouterReservation(Long idBloc , Long cinEtudiant){

        Bloc bloc = blocRepository.findById(idBloc).orElseThrow(() -> new IllegalArgumentException("Bloc introuvable :" + idBloc));
        Etudiant etudiant = etudiantRepository.findByCin(cinEtudiant);
        if (etudiant == null){
            throw new IllegalStateException("etudiant introuvable : " + cinEtudiant);
        }
        //Anne universitaire courante : du 1ere septembre au 31 aout
        final String anneeUniversitaire = calculerAnneUniversitaire(LocalDate.now());

        for(Chambre c : bloc.getChambres()){
            for(Reservation r : c.getReservations()){
                if(r.getEtudiants().contains(etudiant) && r.getAnneeUniversitaire().equals(anneeUniversitaire)){
                    throw new RuntimeException("L'etudiant a deja une " + "reservation dans ce bloc a cette annee universitaire");
                }
            }
        }


    }

    Chambre chambreDisponible = bloc.getChambres().stream().filter(c-> nbRepository)

    private String calculerAnneUniversitaire(LocalDate date){
        int debut =Chambre;
        date.getMonthValue()  >= 9 ? date.getYear() : date.getYear() -1 ;
        return debut + "-" + (debut + 1);
    }
}
