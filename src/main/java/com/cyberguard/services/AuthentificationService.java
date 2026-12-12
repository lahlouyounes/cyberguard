package com.cyberguard.services;

import com.cyberguard.models.Utilisateur;

public interface AuthentificationService {
    Utilisateur connecter(String email, String motDePasse);
}
