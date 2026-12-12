package com.cyberguard.models;

import java.time.LocalDate;

public class Incident {
    private int id;
    private String titre;
    private String description;
    private Priorite priorite;
    private Statut statut = Statut.OUVERT;
    private LocalDate dateCreation = LocalDate.now();
    private int utilisateurId;
    private Integer technicienId;
    private String solution;
    // Renseignés par la jointure SQL, pour l'affichage
    private String declarant;
    private String technicien;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Priorite getPriorite() { return priorite; }
    public void setPriorite(Priorite priorite) { this.priorite = priorite; }
    public Statut getStatut() { return statut; }
    public void setStatut(Statut statut) { this.statut = statut; }
    public LocalDate getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDate dateCreation) { this.dateCreation = dateCreation; }
    public int getUtilisateurId() { return utilisateurId; }
    public void setUtilisateurId(int utilisateurId) { this.utilisateurId = utilisateurId; }
    public Integer getTechnicienId() { return technicienId; }
    public void setTechnicienId(Integer technicienId) { this.technicienId = technicienId; }
    public String getSolution() { return solution; }
    public void setSolution(String solution) { this.solution = solution; }
    public String getDeclarant() { return declarant; }
    public void setDeclarant(String declarant) { this.declarant = declarant; }
    public String getTechnicien() { return technicien; }
    public void setTechnicien(String technicien) { this.technicien = technicien; }
}
