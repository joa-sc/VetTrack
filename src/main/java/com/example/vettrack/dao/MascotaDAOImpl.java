package com.example.vettrack.dao;

import com.example.vettrack.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MascotaDAOImpl implements MascotaDAO {

    @Override
    public List<Mascota> listarTodas() throws SQLException {
        List<Mascota> lista = new ArrayList<>();
        String sql = "SELECT m.*, t.nombre_completo, t.telefono " +
                "FROM mascotas m INNER JOIN tutores t ON m.tutor_rut = t.rut " +
                "ORDER BY m.codigo_ficha";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                try {
                    Tutor tutor = new Tutor(
                            rs.getString("tutor_rut"),
                            rs.getString("nombre_completo"),
                            rs.getString("telefono")
                    );

                    String codigo = rs.getString("codigo_ficha");
                    String tipo = rs.getString("tipo_mascota");
                    String nombre = rs.getString("nombre");
                    int edad = rs.getInt("edad_meses");
                    double peso = rs.getDouble("peso_kg");
                    String estado = rs.getString("estado");

                    Mascota m = switch (tipo) {
                        case "PERRO" -> new Perro(codigo, nombre, edad, peso, estado, tutor,
                                rs.getString("raza_tamano"), rs.getBoolean("vacuna_antirrabica"));
                        case "GATO" -> new Gato(codigo, nombre, edad, peso, estado, tutor,
                                rs.getString("estilo_vida"), rs.getBoolean("esterilizado"));
                        case "AVE_EXOTICA" -> new AveExotica(codigo, nombre, edad, peso, estado, tutor,
                                rs.getString("especie_ave"), rs.getBoolean("jaula_propia"));
                        default -> throw new SQLException("Tipo desconocido: " + tipo);
                    };
                    lista.add(m);
                } catch (DatoInvalidoException e) {
                    throw new SQLException("Error al leer mascota de BD: " + e.getMessage());
                }
            }
        }
        return lista;
    }

    @Override
    public boolean insertar(Mascota m) throws SQLException {
        String sql = "INSERT INTO mascotas (codigo_ficha, tipo_mascota, nombre, edad_meses, peso_kg, estado, " +
                "costo_atencion, tutor_rut, raza_tamano, vacuna_antirrabica, estilo_vida, esterilizado, " +
                "especie_ave, jaula_propia) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            cargarParametrosComunes(ps, m);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean actualizar(Mascota m) throws SQLException {
        String sql = "UPDATE mascotas SET tipo_mascota=?, nombre=?, edad_meses=?, peso_kg=?, estado=?, " +
                "costo_atencion=?, tutor_rut=?, raza_tamano=?, vacuna_antirrabica=?, estilo_vida=?, " +
                "esterilizado=?, especie_ave=?, jaula_propia=? WHERE codigo_ficha=?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, m.getTipoMascota());
            ps.setString(2, m.getNombre());
            ps.setInt(3, m.getEdadMeses());
            ps.setDouble(4, m.getPesoKg());
            ps.setString(5, m.getEstado());
            ps.setInt(6, m.calcularCostoAtencion());
            ps.setString(7, m.getTutor().getRut());
            cargarCamposEspecificos(ps, m, 8);
            ps.setString(14, m.getCodigoFicha());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean eliminar(String codigoFicha) throws SQLException {
        String sql = "DELETE FROM mascotas WHERE codigo_ficha = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigoFicha);
            return ps.executeUpdate() > 0;
        }
    }

    private void cargarParametrosComunes(PreparedStatement ps, Mascota m) throws SQLException {
        ps.setString(1, m.getCodigoFicha());
        ps.setString(2, m.getTipoMascota());
        ps.setString(3, m.getNombre());
        ps.setInt(4, m.getEdadMeses());
        ps.setDouble(5, m.getPesoKg());
        ps.setString(6, m.getEstado());
        ps.setInt(7, m.calcularCostoAtencion());
        ps.setString(8, m.getTutor().getRut());
        cargarCamposEspecificos(ps, m, 9);
    }

    private void cargarCamposEspecificos(PreparedStatement ps, Mascota m, int inicio) throws SQLException {
        ps.setNull(inicio, Types.VARCHAR);
        ps.setNull(inicio + 1, Types.BOOLEAN);
        ps.setNull(inicio + 2, Types.VARCHAR);
        ps.setNull(inicio + 3, Types.BOOLEAN);
        ps.setNull(inicio + 4, Types.VARCHAR);
        ps.setNull(inicio + 5, Types.BOOLEAN);

        if (m instanceof Perro p) {
            ps.setString(inicio, p.getRazaTamano());
            ps.setBoolean(inicio + 1, p.isVacunaAntirrabica());
        } else if (m instanceof Gato g) {
            ps.setString(inicio + 2, g.getEstiloVida());
            ps.setBoolean(inicio + 3, g.isEsterilizado());
        } else if (m instanceof AveExotica a) {
            ps.setString(inicio + 4, a.getEspecieAve());
            ps.setBoolean(inicio + 5, a.isJaulaPropia());
        }
    }
}