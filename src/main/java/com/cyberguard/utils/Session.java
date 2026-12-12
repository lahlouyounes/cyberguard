package com.cyberguard.utils;

import com.cyberguard.models.Utilisateur;

/** Utilisateur connecté. */
public final class Session {
    private static Utilisateur utilisateur;

    private Session() { }

    public static Utilisateur get() { return utilisateur; }
    public static void ouvrir(Utilisateur u) { utilisateur = u; }
    public static void fermer() { utilisateur = null; }
}
