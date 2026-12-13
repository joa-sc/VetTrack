package com.example.vettrack.dao;

import com.example.vettrack.model.Mascota;
import java.sql.SQLException;
import java.util.List;

public interface MascotaDAO {
    List<Mascota> listarTodas() throws SQLException;
    boolean insertar(Mascota mascota) throws SQLException;
    boolean actualizar(Mascota mascota) throws SQLException;
    boolean eliminar(String codigoFicha) throws SQLException;
}