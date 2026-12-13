package com.example.vettrack.dao;

import com.example.vettrack.model.Tutor;
import java.sql.SQLException;
import java.util.List;

public interface TutorDAO {
    List<Tutor> listarTodos() throws SQLException;
    Tutor buscarPorRut(String rut) throws SQLException;
    boolean insertar(Tutor tutor) throws SQLException;
}