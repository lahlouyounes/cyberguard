package com.cyberguard.models;

public enum Statut {
    OUVERT("Ouvert"), EN_COURS("En cours"), RESOLU("Résolu");

    private final String libelle;

    Statut(String libelle) { this.libelle = libelle; }

    public static Statut depuis(String libelle) {
        for (Statut s : values()) if (s.libelle.equals(libelle)) return s;
        throw new IllegalArgumentException("Statut inconnu : " + libelle);
    }

    @Override
    public String toString() { return libelle; }
}
