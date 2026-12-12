package com.cyberguard.models;

public enum Priorite {
    FAIBLE("Faible"), MOYENNE("Moyenne"), ELEVEE("Élevée");

    private final String libelle;

    Priorite(String libelle) { this.libelle = libelle; }

    public static Priorite depuis(String libelle) {
        for (Priorite p : values()) if (p.libelle.equals(libelle)) return p;
        throw new IllegalArgumentException("Priorité inconnue : " + libelle);
    }

    @Override
    public String toString() { return libelle; }
}
