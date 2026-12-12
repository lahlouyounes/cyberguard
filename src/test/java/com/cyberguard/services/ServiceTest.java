package com.cyberguard.services;

import static org.junit.jupiter.api.Assertions.*;

import com.cyberguard.models.*;
import com.cyberguard.exceptions.BusinessException;
import com.cyberguard.services.impl.*;
import com.cyberguard.utils.DBConnection;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.Statement;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

/** Les « tests minimums » du cahier des charges, sur une base H2 en mémoire (mode MySQL). */
class ServiceTest {
    private final AuthentificationService auth = new AuthentificationServiceImpl();
    private final IncidentService service = new IncidentServiceImpl();
    private Connection garde;
    private Utilisateur admin, tech, user;

    @BeforeEach
    void preparer() throws Exception {
        System.setProperty("db.url", "jdbc:h2:mem:test;MODE=MySQL");
        System.setProperty("db.user", "sa");
        System.setProperty("db.password", "");
        garde = DBConnection.ouvrir();
        try (Statement s = garde.createStatement()) {
            for (String fichier : new String[] {"database/schema.sql", "database/donnees_demo.sql"}) {
                String sql = Files.readString(Path.of(fichier)).replaceAll("(?m)^(--|USE ).*$", "");
                for (String instruction : sql.split(";")) {
                    if (!instruction.isBlank()) s.execute(instruction);
                }
            }
        }
        admin = auth.connecter("admin@cyberguard.local", "admin123");
        tech = auth.connecter("tech@cyberguard.local", "tech123");
        user = auth.connecter("user@cyberguard.local", "user123");
    }

    @AfterEach
    void nettoyer() throws Exception {
        garde.close();
    }

    private Incident phishing() {
        return service.declarer(user, "Email de phishing", "Lien suspect reçu", Priorite.ELEVEE);
    }

    private Incident relire(int id) {
        return service.lister(admin).stream().filter(i -> i.getId() == id).findFirst().orElseThrow();
    }

    @Test
    void identifiantsInvalidesRefuses() {
        assertThrows(BusinessException.class, () -> auth.connecter("admin@cyberguard.local", "faux"));
        assertThrows(BusinessException.class, () -> auth.connecter("inconnu@x.com", "admin123"));
    }

    @Test
    void titreEtDescriptionObligatoires() {
        assertThrows(BusinessException.class, () -> service.declarer(user, " ", "d", Priorite.FAIBLE));
        assertThrows(BusinessException.class, () -> service.declarer(user, "t", "", Priorite.FAIBLE));
        assertTrue(service.lister(admin).isEmpty());
    }

    @Test
    void scenarioComplet() {
        Incident i = phishing();
        assertEquals(Statut.OUVERT, relire(i.getId()).getStatut());
        assertTrue(service.lister(tech).isEmpty());

        service.assigner(admin, i.getId(), tech.id());
        assertEquals(1, service.lister(tech).size());

        service.prendreEnCharge(tech, i.getId());
        assertThrows(BusinessException.class, () -> service.resoudre(tech, i.getId(), "  "));
        assertEquals(Statut.EN_COURS, relire(i.getId()).getStatut());

        service.resoudre(tech, i.getId(), "Expéditeur bloqué");
        assertEquals(Statut.RESOLU, relire(i.getId()).getStatut());
        assertEquals("Expéditeur bloqué", service.lister(user).get(0).getSolution());
    }

    @Test
    void droitsParRole() {
        Incident i = phishing();
        assertThrows(BusinessException.class, () -> service.supprimer(user, i.getId()));
        assertThrows(BusinessException.class, () -> service.assigner(user, i.getId(), tech.id()));
        assertThrows(BusinessException.class, () -> service.assigner(admin, i.getId(), user.id()));
        assertThrows(BusinessException.class, () -> service.prendreEnCharge(tech, i.getId()));
    }

    @Test
    void modificationEtSuppression() {
        Incident i = phishing();
        service.modifier(admin, i.getId(), "Nouveau titre", "d", Priorite.FAIBLE, Statut.EN_COURS, null);
        assertEquals(Priorite.FAIBLE, relire(i.getId()).getPriorite());
        assertThrows(BusinessException.class, () ->
                service.modifier(admin, i.getId(), "t", "d", Priorite.FAIBLE, Statut.RESOLU, null));
        service.supprimer(admin, i.getId());
        assertTrue(service.lister(admin).isEmpty());
    }

    @Test
    void exportPdf(@TempDir Path dossier) throws Exception {
        phishing();
        Path pdf = dossier.resolve("rapport.pdf");
        new RapportServiceImpl().exporterPdf(service.lister(admin), pdf);
        assertTrue(new String(Files.readAllBytes(pdf), 0, 4).equals("%PDF"));
    }
}
