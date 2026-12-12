package com.cyberguard.dao;

import static org.junit.jupiter.api.Assertions.*;

import com.cyberguard.dao.impl.IncidentDaoImpl;
import com.cyberguard.dao.impl.UtilisateurDaoImpl;
import com.cyberguard.models.*;
import com.cyberguard.utils.DBConnection;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.Statement;
import org.junit.jupiter.api.*;

/** Étape 1.5 : test des DAO sans interface graphique (H2 en mode MySQL). */
class DaoTest {
    private final IncidentDao incidents = new IncidentDaoImpl();
    private final UtilisateurDao utilisateurs = new UtilisateurDaoImpl();
    private Connection garde;

    @BeforeEach
    void preparer() throws Exception {
        System.setProperty("db.url", "jdbc:h2:mem:daotest;MODE=MySQL");
        System.setProperty("db.user", "sa");
        System.setProperty("db.password", "");
        garde = DBConnection.ouvrir();
        try (Statement s = garde.createStatement()) {
            for (String f : new String[] {"database/schema.sql", "database/donnees_demo.sql"}) {
                for (String q : Files.readString(Path.of(f)).replaceAll("(?m)^(--|USE ).*$", "").split(";")) {
                    if (!q.isBlank()) s.execute(q);
                }
            }
        }
    }

    @AfterEach
    void nettoyer() throws Exception {
        garde.close();
    }

    private Incident exemple(int declarantId) {
        Incident i = new Incident();
        i.setTitre("Panne");
        i.setDescription("Réseau coupé");
        i.setPriorite(Priorite.MOYENNE);
        i.setUtilisateurId(declarantId);
        return i;
    }

    @Test
    void utilisateurs() {
        Utilisateur u = utilisateurs.trouverParEmail("tech@cyberguard.local").orElseThrow();
        assertEquals(Role.TECHNICIEN, u.role());
        assertEquals(1, utilisateurs.listerParRole(Role.TECHNICIEN).size());
        assertTrue(utilisateurs.trouverParEmail("absent@x.com").isEmpty());
    }

    @Test
    void crudIncident() {
        int user = utilisateurs.trouverParEmail("user@cyberguard.local").orElseThrow().id();
        Incident i = exemple(user);
        incidents.ajouter(i);
        assertTrue(i.getId() > 0);
        assertEquals("Sara Utilisatrice", incidents.trouverParId(i.getId()).orElseThrow().getDeclarant());

        i.setStatut(Statut.EN_COURS);
        incidents.modifier(i);
        assertEquals(Statut.EN_COURS, incidents.trouverParId(i.getId()).orElseThrow().getStatut());
        assertEquals(1, incidents.listerParDeclarant(user).size());
        assertEquals(0, incidents.listerParTechnicien(user).size());

        incidents.supprimer(i.getId());
        assertTrue(incidents.listerTous().isEmpty());
    }
}
