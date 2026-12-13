package com.example.vettrack.repository;

import com.example.vettrack.dao.MascotaDAO;
import com.example.vettrack.dao.MascotaDAOImpl;
import com.example.vettrack.dao.TutorDAO;
import com.example.vettrack.dao.TutorDAOImpl;
import com.example.vettrack.model.DatoInvalidoException;
import com.example.vettrack.model.Mascota;
import com.example.vettrack.model.Tutor;

import java.sql.SQLException;
import java.util.List;

public class VetTrackRepository {
    private final MascotaDAO mascotaDAO;
    private final TutorDAO tutorDAO;

    public VetTrackRepository() {
        this.mascotaDAO = new MascotaDAOImpl();
        this.tutorDAO = new TutorDAOImpl();
    }

    public List<Mascota> obtenerTodasLasMascotas() throws SQLException {
        return mascotaDAO.listarTodas();
    }

    public List<Tutor> obtenerTodosLosTutores() throws SQLException {
        return tutorDAO.listarTodos();
    }

    public void registrarTutor(Tutor tutor) throws SQLException, DatoInvalidoException {
        if (tutorDAO.buscarPorRut(tutor.getRut()) != null) {
            throw new DatoInvalidoException("Ya existe un tutor registrado con el RUT " + tutor.getRut());
        }
        tutorDAO.insertar(tutor);
    }

    public void registrarMascota(Mascota mascota) throws SQLException, DatoInvalidoException {
        for (Mascota existente : mascotaDAO.listarTodas()) {
            if (existente.getCodigoFicha().equalsIgnoreCase(mascota.getCodigoFicha())) {
                throw new DatoInvalidoException("El código " + mascota.getCodigoFicha() + " ya está registrado.");
            }
        }
        mascotaDAO.insertar(mascota);
    }

    public void actualizarMascota(Mascota mascota) throws SQLException {
        mascotaDAO.actualizar(mascota);
    }

    public void eliminarMascota(String codigoFicha) throws SQLException {
        mascotaDAO.eliminar(codigoFicha);
    }
}