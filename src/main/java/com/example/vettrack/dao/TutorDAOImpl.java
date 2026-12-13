package com.example.vettrack.dao;

import com.example.vettrack.model.DatoInvalidoException;
import com.example.vettrack.model.Tutor;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TutorDAOImpl implements TutorDAO {

    @Override
    public List<Tutor> listarTodos() throws SQLException {
        List<Tutor> lista = new ArrayList<>();
        String sql = "SELECT rut, nombre_completo, telefono FROM tutores ORDER BY nombre_completo";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                try {
                    lista.add(new Tutor(
                            rs.getString("rut"),
                            rs.getString("nombre_completo"),
                            rs.getString("telefono")
                    ));
                } catch (DatoInvalidoException e) {
                    throw new SQLException("Dato inválido en BD: " + e.getMessage());
                }
            }
        }
        return lista;
    }

    @Override
    public Tutor buscarPorRut(String rut) throws SQLException {
        String sql = "SELECT rut, nombre_completo, telefono FROM tutores WHERE rut = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    try {
                        return new Tutor(
                                rs.getString("rut"),
                                rs.getString("nombre_completo"),
                                rs.getString("telefono")
                        );
                    } catch (DatoInvalidoException e) {
                        throw new SQLException(e.getMessage());
                    }
                }
            }
        }
        return null;
    }

    @Override
    public boolean insertar(Tutor tutor) throws SQLException {
        String sql = "INSERT INTO tutores (rut, nombre_completo, telefono) VALUES (?, ?, ?)";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tutor.getRut());
            ps.setString(2, tutor.getNombreCompleto());
            ps.setString(3, tutor.getTelefono());
            return ps.executeUpdate() > 0;
        }
    }
}