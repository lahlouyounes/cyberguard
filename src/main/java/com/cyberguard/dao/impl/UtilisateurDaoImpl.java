package com.cyberguard.dao.impl;

import com.cyberguard.dao.UtilisateurDao;
import com.cyberguard.exceptions.DaoException;
import com.cyberguard.models.Role;
import com.cyberguard.models.Utilisateur;
import com.cyberguard.utils.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UtilisateurDaoImpl implements UtilisateurDao {

    @Override
    public Optional<Utilisateur> trouverParEmail(String email) {
        return lister("SELECT * FROM utilisateur WHERE email = ?", email).stream().findFirst();
    }

    @Override
    public Optional<Utilisateur> trouverParId(int id) {
        return lister("SELECT * FROM utilisateur WHERE id = ?", id).stream().findFirst();
    }

    @Override
    public List<Utilisateur> listerParRole(Role role) {
        return lister("SELECT * FROM utilisateur WHERE role = ? ORDER BY nom", role.name());
    }

    private List<Utilisateur> lister(String sql, Object parametre) {
        try (Connection c = DBConnection.ouvrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setObject(1, parametre);
            try (ResultSet rs = ps.executeQuery()) {
                List<Utilisateur> liste = new ArrayList<>();
                while (rs.next()) {
                    liste.add(new Utilisateur(rs.getInt("id"), rs.getString("nom"), rs.getString("email"),
                            rs.getString("mot_de_passe"), Role.valueOf(rs.getString("role"))));
                }
                return liste;
            }
        } catch (SQLException e) {
            throw new DaoException(e);
        }
    }
}
