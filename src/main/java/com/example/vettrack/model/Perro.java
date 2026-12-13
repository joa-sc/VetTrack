package com.example.vettrack.model;

public class Perro extends Mascota {
    private String razaTamano;
    private boolean vacunaAntirrabica;

    public Perro(String codigoFicha, String nombre, int edadMeses, double pesoKg, String estado,
                 Tutor tutor, String razaTamano, boolean vacunaAntirrabica) throws DatoInvalidoException {
        super(codigoFicha, nombre, edadMeses, pesoKg, estado, tutor);
        setRazaTamano(razaTamano);
        this.vacunaAntirrabica = vacunaAntirrabica;
    }

    @Override
    public int calcularCostoAtencion() {
        int total = 20000;
        if ("Grande".equals(razaTamano)) total += 5000;
        if (!vacunaAntirrabica) total += 8000;
        return total;
    }

    @Override
    public String getTipoMascota() {
        return "PERRO";
    }

    @Override
    public String generarResumenClinico() {
        return "Tamaño: " + razaTamano + " | Vacuna: " + (vacunaAntirrabica ? "Sí" : "No");
    }

    @Override
    public boolean requiereAislamiento() {
        return !vacunaAntirrabica;
    }

    public String getRazaTamano() {
        return razaTamano;
    }

    public void setRazaTamano(String razaTamano) throws DatoInvalidoException {
        if (razaTamano == null || razaTamano.isEmpty()) {
            throw new DatoInvalidoException("Seleccione el tamaño del perro.");
        }
        this.razaTamano = razaTamano;
    }

    public boolean isVacunaAntirrabica() {
        return vacunaAntirrabica;
    }

    public void setVacunaAntirrabica(boolean vacunaAntirrabica) {
        this.vacunaAntirrabica = vacunaAntirrabica;
    }
}