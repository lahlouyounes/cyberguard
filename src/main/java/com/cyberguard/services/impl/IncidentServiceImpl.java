package com.cyberguard.services.impl;

import com.cyberguard.dao.IncidentDao;
import com.cyberguard.dao.UtilisateurDao;
import com.cyberguard.dao.impl.IncidentDaoImpl;
import com.cyberguard.dao.impl.UtilisateurDaoImpl;
import com.cyberguard.exceptions.BusinessException;
import com.cyberguard.models.Incident;
import com.cyberguard.models.Priorite;
import com.cyberguard.models.Role;
import com.cyberguard.models.Statut;
import com.cyberguard.models.Utilisateur;
import com.cyberguard.services.IncidentService;
import java.util.List;
import java.util.Objects;

/** Validation, droits par rôle et règles métier des incidents. */
public class IncidentServiceImpl implements IncidentService {
    private final IncidentDao incidents;
    private final UtilisateurDao utilisateurs;

    public IncidentServiceImpl() {
        this(new IncidentDaoImpl(), new UtilisateurDaoImpl());
    }

    /** Le service reçoit ses DAO par leurs interfaces (testable avec des DAO factices). */
    public IncidentServiceImpl(IncidentDao incidents, UtilisateurDao utilisateurs) {
        this.incidents = incidents;
        this.utilisateurs = utilisateurs;
    }

    /** Chaque rôle ne voit que les incidents qui le concernent. */
    @Override
    public List<Incident> lister(Utilisateur acteur) {
        return switch (acteur.role()) {
            case ADMIN -> incidents.listerTous();
            case TECHNICIEN -> incidents.listerParTechnicien(acteur.id());
            case USER -> incidents.listerParDeclarant(acteur.id());
        };
    }

    @Override
    public Incident declarer(Utilisateur acteur, String titre, String description, Priorite priorite) {
        if (acteur.role() == Role.TECHNICIEN) {
            throw new BusinessException("Un technicien ne déclare pas d'incident.");
        }
        Incident i = new Incident();
        i.setTitre(titre);
        i.setDescription(description);
        i.setPriorite(priorite);
        i.setUtilisateurId(acteur.id());
        valider(i);
        incidents.ajouter(i);
        return i;
    }

    @Override
    public void modifier(Utilisateur acteur, int id, String titre, String description,
                         Priorite priorite, Statut statut, String solution) {
        exigerAdmin(acteur);
        Incident i = charger(id);
        i.setTitre(titre);
        i.setDescription(description);
        i.setPriorite(priorite);
        i.setStatut(statut);
        i.setSolution(nettoyer(solution));
        valider(i);
        incidents.modifier(i);
    }

    @Override
    public void supprimer(Utilisateur acteur, int id) {
        exigerAdmin(acteur);
        incidents.supprimer(id);
    }

    @Override
    public List<Utilisateur> listerTechniciens() {
        return utilisateurs.listerParRole(Role.TECHNICIEN);
    }

    @Override
    public void assigner(Utilisateur acteur, int incidentId, int technicienId) {
        exigerAdmin(acteur);
        utilisateurs.trouverParId(technicienId)
                .filter(u -> u.role() == Role.TECHNICIEN)
                .orElseThrow(() -> new BusinessException("Un incident ne peut être assigné qu'à un technicien."));
        Incident i = charger(incidentId);
        if (i.getStatut() == Statut.RESOLU) {
            throw new BusinessException("Cet incident est déjà résolu.");
        }
        i.setTechnicienId(technicienId);
        incidents.modifier(i);
    }

    @Override
    public void prendreEnCharge(Utilisateur acteur, int incidentId) {
        Incident i = chargerAssigne(acteur, incidentId);
        if (i.getStatut() != Statut.OUVERT) {
            throw new BusinessException("Seul un incident ouvert peut être pris en charge.");
        }
        i.setStatut(Statut.EN_COURS);
        incidents.modifier(i);
    }

    @Override
    public void resoudre(Utilisateur acteur, int incidentId, String solution) {
        Incident i = chargerAssigne(acteur, incidentId);
        if (i.getStatut() != Statut.EN_COURS) {
            throw new BusinessException("Prenez d'abord l'incident en charge.");
        }
        i.setSolution(nettoyer(solution));
        i.setStatut(Statut.RESOLU);
        valider(i);
        incidents.modifier(i);
    }

    private Incident charger(int id) {
        return incidents.trouverParId(id).orElseThrow(() -> new BusinessException("Incident introuvable."));
    }

    private Incident chargerAssigne(Utilisateur acteur, int id) {
        Incident i = charger(id);
        if (acteur.role() != Role.TECHNICIEN || !Objects.equals(i.getTechnicienId(), acteur.id())) {
            throw new BusinessException("Cet incident ne vous est pas assigné.");
        }
        return i;
    }

    private void exigerAdmin(Utilisateur acteur) {
        if (acteur.role() != Role.ADMIN) {
            throw new BusinessException("Action réservée à l'administrateur.");
        }
    }

    private void valider(Incident i) {
        i.setTitre(nettoyer(i.getTitre()));
        i.setDescription(nettoyer(i.getDescription()));
        if (i.getTitre() == null) throw new BusinessException("Le titre est obligatoire.");
        if (i.getTitre().length() > 150) throw new BusinessException("Le titre est limité à 150 caractères.");
        if (i.getDescription() == null) throw new BusinessException("La description est obligatoire.");
        if (i.getPriorite() == null) throw new BusinessException("Choisissez une priorité.");
        if (i.getStatut() == null) throw new BusinessException("Choisissez un statut.");
        if (i.getStatut() == Statut.RESOLU && i.getSolution() == null) {
            throw new BusinessException("Saisissez la solution avant de passer à « Résolu ».");
        }
    }

    private static String nettoyer(String texte) {
        return texte == null || texte.isBlank() ? null : texte.strip();
    }
}
