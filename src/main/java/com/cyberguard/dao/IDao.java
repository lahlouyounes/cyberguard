package com.cyberguard.dao;

import java.util.List;
import java.util.Optional;


/** Opérations CRUD communes à tous les DAO. */
public interface IDao<T> {
    void ajouter(T entite);
    void modifier(T entite);
    void supprimer(int id);
    Optional<T> trouverParId(int id);
    List<T> listerTous();
}
