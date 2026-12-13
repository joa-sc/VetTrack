package com.example.vettrack.model;

public class Tutor {
    private String rut;
    private String nombreCompleto;
    private String telefono;

    public Tutor() {
    }

    public Tutor(String rut, String nombreCompleto, String telefono) throws DatoInvalidoException {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) throws DatoInvalidoException {
        if (rut == null || !rut.trim().matches("^\\d{7,8}-[\\dkK]$")) {
            throw new DatoInvalidoException("RUT inválido. Ejemplo válido: 19876543-2");
        }
        this.rut = rut.trim().toUpperCase();
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) throws DatoInvalidoException {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new DatoInvalidoException("El nombre del tutor no puede estar vacío.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) throws DatoInvalidoException {
        if (telefono == null || !telefono.trim().matches("^\\d{9}$")) {
            throw new DatoInvalidoException("El teléfono debe tener 9 dígitos (ej. 987654321).");
        }
        this.telefono = telefono.trim();
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}