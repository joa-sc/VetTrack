package com.example.vettrack.model;

public class AveExotica extends Mascota {
    private String especieAve;
    private boolean jaulaPropia;

    public AveExotica(String codigoFicha, String nombre, int edadMeses, double pesoKg, String estado,
                      Tutor tutor, String especieAve, boolean jaulaPropia) throws DatoInvalidoException {
        super(codigoFicha, nombre, edadMeses, pesoKg, estado, tutor);
        setEspecieAve(especieAve);
        this.jaulaPropia = jaulaPropia;
    }

    @Override
    public int calcularCostoAtencion() {
        int total = 22000;
        if (!jaulaPropia) total += 6000;
        return total;
    }

    @Override
    public String getTipoMascota() {
        return "AVE_EXOTICA";
    }

    @Override
    public String generarResumenClinico() {
        return "Especie: " + especieAve + " | Jaula propia: " + (jaulaPropia ? "Sí" : "No");
    }

    @Override
    public boolean requiereAislamiento() {
        return true;
    }

    public String getEspecieAve() {
        return especieAve;
    }

    public void setEspecieAve(String especieAve) throws DatoInvalidoException {
        if (especieAve == null || especieAve.isEmpty()) {
            throw new DatoInvalidoException("Seleccione la especie del ave.");
        }
        this.especieAve = especieAve;
    }

    public boolean isJaulaPropia() {
        return jaulaPropia;
    }

    public void setJaulaPropia(boolean jaulaPropia) {
        this.jaulaPropia = jaulaPropia;
    }
}