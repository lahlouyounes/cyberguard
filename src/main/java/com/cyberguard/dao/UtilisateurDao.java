package com.cyberguard.dao;

import com.cyberguard.models.Role;
import com.cyberguard.models.Utilisateur;
import java.util.List;
import java.util.Optional;


/** Les comptes sont créés en base : ce DAO est en lecture seule. */
public interface UtilisateurDao {
    Optional<Utilisateur> trouverParEmail(String email);
    Optional<Utilisateur> trouverParId(int id);
    List<Utilisateur> listerParRole(Role role);
}
