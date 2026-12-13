package com.example.vettrack.model;

import java.util.List;

public abstract class Mascota implements Atendible {
    public static final List<String> ESTADOS = List.of("Ingresado", "En Consulta", "Listo para Alta", "Entregado");

    private String codigoFicha;
    private String nombre;
    private int edadMeses;
    private double pesoKg;
    private String estado;
    private Tutor tutor;

    public Mascota() {
        this.estado = "Ingresado";
    }

    public Mascota(String codigoFicha, String nombre, int edadMeses, double pesoKg, String estado, Tutor tutor)
            throws DatoInvalidoException {
        setCodigoFicha(codigoFicha);
        setNombre(nombre);
        setEdadMeses(edadMeses);
        setPesoKg(pesoKg);
        setEstado(estado);
        setTutor(tutor);
    }

    public abstract int calcularCostoAtencion();

    // Sobrecarga de método (calcula costo con descuento)
    public int calcularCostoAtencion(int descuentoPesos) {
        return Math.max(0, calcularCostoAtencion() - descuentoPesos);
    }

    public abstract String getTipoMascota();

    public String getCodigoFicha() {
        return codigoFicha;
    }

    public void setCodigoFicha(String codigoFicha) throws DatoInvalidoException {
        if (codigoFicha == null || !codigoFicha.trim().toUpperCase().matches("^VET-\\d{4}$")) {
            throw new DatoInvalidoException("El código debe ser VET-0000 (ej. VET-1001).");
        }
        this.codigoFicha = codigoFicha.trim().toUpperCase();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) throws DatoInvalidoException {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new DatoInvalidoException("El nombre de la mascota es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public int getEdadMeses() {
        return edadMeses;
    }

    public void setEdadMeses(int edadMeses) throws DatoInvalidoException {
        if (edadMeses < 1 || edadMeses > 300) {
            throw new DatoInvalidoException("La edad debe estar entre 1 y 300 meses.");
        }
        this.edadMeses = edadMeses;
    }

    public double getPesoKg() {
        return pesoKg;
    }

    public void setPesoKg(double pesoKg) throws DatoInvalidoException {
        if (pesoKg <= 0 || pesoKg > 90) {
            throw new DatoInvalidoException("El peso debe ser mayor a 0 y máximo 90 kg.");
        }
        this.pesoKg = pesoKg;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) throws DatoInvalidoException {
        if (estado == null || !ESTADOS.contains(estado)) {
            throw new DatoInvalidoException("Estado no válido.");
        }
        this.estado = estado;
    }

    public Tutor getTutor() {
        return tutor;
    }

    public void setTutor(Tutor tutor) throws DatoInvalidoException {
        if (tutor == null) {
            throw new DatoInvalidoException("Debe seleccionar o registrar un tutor.");
        }
        this.tutor = tutor;
    }

    // Getters simples para que TableView los lea directo (como en la Guía 02)
    public String getTutorNombre() {
        return tutor != null ? tutor.getNombreCompleto() + " (" + tutor.getRut() + ")" : "";
    }

    public int getCostoCalculado() {
        return calcularCostoAtencion();
    }
}