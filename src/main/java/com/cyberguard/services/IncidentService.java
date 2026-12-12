package com.cyberguard.services;

import com.cyberguard.models.Incident;
import com.cyberguard.models.Priorite;
import com.cyberguard.models.Statut;
import com.cyberguard.models.Utilisateur;
import java.util.List;

/** Cas d'usage liés aux incidents ; chaque méthode vérifie les droits du rôle. */
public interface IncidentService {
    List<Incident> lister(Utilisateur acteur);
    Incident declarer(Utilisateur acteur, String titre, String description, Priorite priorite);
    void modifier(Utilisateur acteur, int id, String titre, String description,
                  Priorite priorite, Statut statut, String solution);
    void supprimer(Utilisateur acteur, int id);
    List<Utilisateur> listerTechniciens();
    void assigner(Utilisateur acteur, int incidentId, int technicienId);
    void prendreEnCharge(Utilisateur acteur, int incidentId);
    void resoudre(Utilisateur acteur, int incidentId, String solution);
}
