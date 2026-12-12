package com.cyberguard.dao.impl;

import com.cyberguard.dao.IncidentDao;
import com.cyberguard.exceptions.DaoException;
import com.cyberguard.models.Incident;
import com.cyberguard.models.Priorite;
import com.cyberguard.models.Statut;
import com.cyberguard.utils.DBConnection;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class IncidentDaoImpl implements IncidentDao {
    private static final String SELECTION = """
            SELECT i.*, u.nom AS declarant, t.nom AS technicien
            FROM incident i
            JOIN utilisateur u ON u.id = i.utilisateur_id
            LEFT JOIN utilisateur t ON t.id = i.technicien_id
            """;
    private static final String TRI = " ORDER BY i.date_creation DESC, i.id DESC";

    @Override
    public void ajouter(Incident i) {
        String sql = "INSERT INTO incident (titre, description, priorite, statut, date_creation, "
                + "utilisateur_id, technicien_id, solution) VALUES (?,?,?,?,?,?,?,?)";
        try (Connection c = DBConnection.ouvrir();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            remplir(ps, i);
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) i.setId(cles.getInt(1));
            }
        } catch (SQLException e) {
            throw new DaoException(e);
        }
    }

    @Override
    public void modifier(Incident i) {
        String sql = "UPDATE incident SET titre=?, description=?, priorite=?, statut=?, date_creation=?, "
                + "utilisateur_id=?, technicien_id=?, solution=? WHERE id=?";
        try (Connection c = DBConnection.ouvrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            remplir(ps, i);
            ps.setInt(9, i.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException(e);
        }
    }

    @Override
    public void supprimer(int id) {
        try (Connection c = DBConnection.ouvrir();
             PreparedStatement ps = c.prepareStatement("DELETE FROM incident WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException(e);
        }
    }

    @Override
    public Optional<Incident> trouverParId(int id) {
        return lister(SELECTION + " WHERE i.id = ?", id).stream().findFirst();
    }

    @Override
    public List<Incident> listerTous() {
        return lister(SELECTION + TRI);
    }

    @Override
    public List<Incident> listerParDeclarant(int utilisateurId) {
        return lister(SELECTION + " WHERE i.utilisateur_id = ?" + TRI, utilisateurId);
    }

    @Override
    public List<Incident> listerParTechnicien(int technicienId) {
        return lister(SELECTION + " WHERE i.technicien_id = ?" + TRI, technicienId);
    }

    private void remplir(PreparedStatement ps, Incident i) throws SQLException {
        ps.setString(1, i.getTitre());
        ps.setString(2, i.getDescription());
        ps.setString(3, i.getPriorite().toString());
        ps.setString(4, i.getStatut().toString());
        ps.setDate(5, Date.valueOf(i.getDateCreation()));
        ps.setInt(6, i.getUtilisateurId());
        ps.setObject(7, i.getTechnicienId(), Types.INTEGER);
        ps.setString(8, i.getSolution());
    }

    private List<Incident> lister(String sql, Object... parametres) {
        try (Connection c = DBConnection.ouvrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int n = 0; n < parametres.length; n++) ps.setObject(n + 1, parametres[n]);
            try (ResultSet rs = ps.executeQuery()) {
                List<Incident> liste = new ArrayList<>();
                while (rs.next()) {
                    Incident i = new Incident();
                    i.setId(rs.getInt("id"));
                    i.setTitre(rs.getString("titre"));
                    i.setDescription(rs.getString("description"));
                    i.setPriorite(Priorite.depuis(rs.getString("priorite")));
                    i.setStatut(Statut.depuis(rs.getString("statut")));
                    i.setDateCreation(rs.getDate("date_creation").toLocalDate());
                    i.setUtilisateurId(rs.getInt("utilisateur_id"));
                    i.setTechnicienId(rs.getObject("technicien_id", Integer.class));
                    i.setSolution(rs.getString("solution"));
                    i.setDeclarant(rs.getString("declarant"));
                    i.setTechnicien(rs.getString("technicien"));
                    liste.add(i);
                }
                return liste;
            }
        } catch (SQLException e) {
            throw new DaoException(e);
        }
    }
}
