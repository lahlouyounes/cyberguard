package com.cyberguard.models;

public record Utilisateur(int id, String nom, String email, String motDePasse, Role role) {
    @Override
    public String toString() {
        return nom;
    }
}
