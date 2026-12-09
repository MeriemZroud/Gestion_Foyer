package com.esprim.gestion_foyer.service;

import com.esprim.gestion_foyer.entities.Chambre;

import java.util.List;

public interface IChambreService {
    public List<Chambre> retrieveAllChambres();
    public Chambre retrieveChambre(Long chambreId);
    public Chambre addChambre(Chambre c);
    public void removeChambre(Long chambreId);
    public Chambre modifyChambre(Chambre chambre);
    void listeChambresParBloc();
    void pourcentageChambreParTypeChambre();
    void nbPlacesDisponibleParChambreAnneeEnCours();
    List<Chambre> findByNumeroChambreIn(List<Long> numChambre);
    List<Chambre> getChambresParNomUniversite(String nomUniversite);

}
