package com.cyberguard.services.impl;

import com.cyberguard.dao.UtilisateurDao;
import com.cyberguard.dao.impl.UtilisateurDaoImpl;
import com.cyberguard.exceptions.BusinessException;
import com.cyberguard.models.Utilisateur;
import com.cyberguard.services.AuthentificationService;
import com.cyberguard.utils.PasswordUtils;

public class AuthentificationServiceImpl implements AuthentificationService {
    private final UtilisateurDao dao;

    public AuthentificationServiceImpl() { this(new UtilisateurDaoImpl()); }

    public AuthentificationServiceImpl(UtilisateurDao dao) { this.dao = dao; }

    @Override
    public Utilisateur connecter(String email, String motDePasse) {
        if (email == null || email.isBlank() || motDePasse == null || motDePasse.isEmpty()) {
            throw new BusinessException("Saisissez votre email et votre mot de passe.");
        }
        return dao.trouverParEmail(email.trim().toLowerCase())
                .filter(u -> PasswordUtils.verifier(motDePasse, u.motDePasse()))
                .orElseThrow(() -> new BusinessException("Email ou mot de passe incorrect."));
    }
}
