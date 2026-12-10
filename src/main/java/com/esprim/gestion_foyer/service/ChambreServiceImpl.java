package com.esprim.gestion_foyer.service;

import com.esprim.gestion_foyer.entities.*;
import com.esprim.gestion_foyer.repositories.BlocRepository;
import com.esprim.gestion_foyer.repositories.ChambreRepository;

import com.esprim.gestion_foyer.repositories.UniversiteRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import java.time.LocalDate;
@Service
@Slf4j
public class ChambreServiceImpl implements IChambreService {
    @Autowired
    private ChambreRepository chambreRepository;
    @Autowired
    private BlocRepository blocRepository;
    @Autowired
    private UniversiteRepository universiteRepository;
    @Override
    public List<Chambre> retrieveAllChambres() {
        return chambreRepository.findAll();
    }

    @Override
    public Chambre retrieveChambre(Long chambreId) {
        return chambreRepository.findById(chambreId).get();
    }

    @Override
    public Chambre addChambre(Chambre c) {
        return chambreRepository.save(c);
    }

    @Override
    public void removeChambre(Long chambreId) {
        chambreRepository.deleteById(chambreId);
    }

    @Override
    public Chambre modifyChambre(Chambre chambre) {
        return chambreRepository.save(chambre);
    }

    @Override
    public List<Chambre> findByNumeroChambreIn(List<Long> numChambre) {
        return chambreRepository.findByNumeroChambreIn(numChambre);
    }

    @Override
    public List<Chambre> getChambresParNomUniversite(String nomUniversite) {
        return chambreRepository.trouverChambreParNomUniversite(nomUniversite);
    }


    // Service 01 : toutes les minutes
    @Override
    @Transactional
    @Scheduled(cron = "0 * * * * *")
    public void listeChambresParBloc() {
        for (Bloc bloc : blocRepository.findAll()) {
            log.info("Bloc => {} ayant une capacité {}", bloc.getNomBloc(), bloc.getCapaciteBloc());
            if (bloc.getChambres() == null || bloc.getChambres().isEmpty()) {
                log.info("Pas de chambre disponible dans ce bloc");
            } else {
                log.info("La liste des chambres pour ce bloc:");
                for (Chambre c : bloc.getChambres()) {
                    log.info("NumChambre: {} type: {}", c.getNumeroChambre(), c.getTypeC());
                }
            }
            log.info("********************");
        }
    }

    // Service 02 : toutes les 5 minutes
    @Override
    @Scheduled(cron = "0 */5 * * * *")
    public void pourcentageChambreParTypeChambre() {
        long total = chambreRepository.count();
        log.info("Nombre total des chambre: {}", total);
        for (TypeChambre type : TypeChambre.values()) {
            double pourcentage = total == 0 ? 0.0 : chambreRepository.countByTypeC(type) * 100.0 / total;
            log.info("Le pourcentage des chambres pour le type {} est égale à {}", type, pourcentage);
        }
    }

    // Service 03 : toutes les 5 minutes
    @Override
    @Transactional
    @Scheduled(cron = "0 */5 * * * *")
    public void nbPlacesDisponibleParChambreAnneeEnCours() {
        String annee = anneeUniversitaireCourante();
        for (Chambre c : chambreRepository.findAll()) {
            long occupees = c.getReservations().stream()
                    .filter((Reservation r) -> annee.equals(r.getAnneeUniversitaire()))
                    .mapToLong(r -> r.getEtudiants().size())
                    .sum();
            long libres = capacite(c.getTypeC()) - occupees;
            if (libres <= 0) {
                log.info("La chambre {} {} est complete", c.getTypeC(), c.getNumeroChambre());
            } else {
                log.info("Le nombre de place disponible pour la chambre {} {} est {}",
                        c.getTypeC(), c.getNumeroChambre(), libres);
            }
        }
    }

    private int capacite(TypeChambre type) {
        return switch (type) {
            case SIMPLE -> 1;
            case DOUBLE -> 2;
            case TRIPLE -> 3;
        };
    }

    // annee universitaire : du 1er septembre au 31 aout
    private String anneeUniversitaireCourante() {
        LocalDate d = LocalDate.now();
        int debut = d.getMonthValue() >= 9 ? d.getYear() : d.getYear() - 1;
        return debut + "-" + (debut + 1);
    }

    @Override
    public List<Chambre> getChambresParBlocEtType(long idBloc, TypeChambre typeC) {
        return chambreRepository.getChambreParBlocEtType(idBloc, typeC);          // JPQL
    }

    @Override
    public List<Chambre> getChambresParBlocEtTypeKeywords(long idBloc, TypeChambre typeC) {
        return chambreRepository.findByBlocIdBlocAndTypeC(idBloc, typeC);         // Keywords
    }

    @Override
    public List<Chambre> getChambresNonReserveParNomUniversiteEtTypeChambre(String nomUniversite, TypeChambre type) {
        return chambreRepository.chambresNonReservees(nomUniversite, type, anneeUniversitaireCourante());
    }

    // Partie 6 : Scheduler, toutes les 5 minutes
    @Override
    @Transactional
    @Scheduled(cron = "0 */5 * * * *")
    public void afficherChambresNonReserveesToutesUniversites() {
        String annee = anneeUniversitaireCourante();
        for (Universite u : universiteRepository.findAll()) {
            List<Chambre> libres = chambreRepository.chambresNonReserveesParUniversite(u.getNomUniversite(), annee);
            log.info("Universite {} : {} chambre(s) non reservee(s) pour {}", u.getNomUniversite(), libres.size(), annee);
            libres.forEach(c -> log.info("   Chambre {} ({})", c.getNumeroChambre(), c.getTypeC()));
        }
    }
}
