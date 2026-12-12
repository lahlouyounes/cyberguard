package com.cyberguard.dao;

import com.cyberguard.models.Incident;
import java.util.List;

public interface IncidentDao extends IDao<Incident> {
    List<Incident> listerParDeclarant(int utilisateurId);
    List<Incident> listerParTechnicien(int technicienId);
}
