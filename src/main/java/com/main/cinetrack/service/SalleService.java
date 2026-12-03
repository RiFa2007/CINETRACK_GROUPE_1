package com.main.cinetrack.service;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.main.cinetrack.exception.CapaciteNegativeException;
import com.main.cinetrack.exception.IdInvalideException;
import com.main.cinetrack.exception.NomInvalideException;
import com.main.cinetrack.exception.SalleIntrouvableException;
import com.main.cinetrack.model.Salle;
import com.main.cinetrack.model.Seance;
import com.main.cinetrack.repository.ISalleRepository;
import com.main.cinetrack.repository.ISeanceRepository;

public class SalleService {

    private final ISalleRepository salleRepository;
    private final ISeanceRepository seanceRepository;

    public SalleService(ISalleRepository salleRepository, ISeanceRepository seanceRepository) {
        this.salleRepository = salleRepository;
        this.seanceRepository = seanceRepository;
    }

    public void supprimerSalle(int id) throws SalleIntrouvableException {
        recupereSalle(id);
        salleRepository.supprimer(id);
    }

    public void modifierSalle(Salle s) throws NomInvalideException,
            CapaciteNegativeException,
            IdInvalideException {
        if (s == null) {
            throw new NomInvalideException("La salle ne doit pas être null");
        }
        if (s.getIdSalle() <= 0) {
            throw new IdInvalideException("L'id de la salle est invalide");
        }
        valideSalle(s);
        recupereSalle(s.getIdSalle());
        s.setNom(s.getNom().trim());
        salleRepository.modifier(s);
    }

    public void ajouterSalle(Salle s) throws NomInvalideException, CapaciteNegativeException {
        valideSalle(s);
        s.setNom(s.getNom().trim());
        salleRepository.ajouter(s);
    }

    public Salle recupereSalle(int id) throws SalleIntrouvableException {
        if (id <= 0) {
            throw new SalleIntrouvableException("L'id de la salle est invalide");
        }
        Salle salle = salleRepository.findById(id);
        if (salle == null) {
            throw new SalleIntrouvableException("Aucune salle trouvée avec l'id " + id);
        }
        return salle;
    }

    private void valideSalle(Salle s) throws NomInvalideException, CapaciteNegativeException {
        if (s == null) {
            throw new NomInvalideException("La salle ne doit pas être null");
        }
        if (s.getNom() == null || s.getNom().trim().isEmpty()) {
            throw new NomInvalideException("Le nom de la salle ne doit pas être vide");
        }
        if (s.getCapacite() <= 0) {
            throw new CapaciteNegativeException("La capacité de la salle doit être strictement positive");
        }
    }

    /** Une salle est disponible si aucune séance n'y est prévue à cette date. */
    public boolean disponibiliteSalle(int idSalle, Date date) {
        if (idSalle <= 0 || date == null || seanceRepository == null) {
            return false;
        }
        String dateRecherche = new SimpleDateFormat("yyyy-MM-dd").format(date);
        List<Seance> seances = seanceRepository.findAll();
        if (seances == null) {
            return true;
        }
        for (Seance seance : seances) {
            int seanceIdSalle = (seance.getSalle() != null) ? seance.getSalle().getIdSalle() : 0;
            String seanceDate = (seance.getDateSeance() != null) ? seance.getDateSeance().toString() : null;
            if (seanceIdSalle == idSalle && dateRecherche.equals(seanceDate)) {
                return false;
            }
        }
        return true;
    }

    public List<Salle> listerSalle() {
        List<Salle> salles = salleRepository.findAll();
        return salles != null ? salles : new ArrayList<>();
    }
}
