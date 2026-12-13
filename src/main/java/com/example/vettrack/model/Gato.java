package com.example.vettrack.model;

public class Gato extends Mascota {
    private String estiloVida;
    private boolean esterilizado;

    public Gato(String codigoFicha, String nombre, int edadMeses, double pesoKg, String estado,
                Tutor tutor, String estiloVida, boolean esterilizado) throws DatoInvalidoException {
        super(codigoFicha, nombre, edadMeses, pesoKg, estado, tutor);
        setEstiloVida(estiloVida);
        this.esterilizado = esterilizado;
    }

    @Override
    public int calcularCostoAtencion() {
        int total = 18000;
        if ("Outdoor".equals(estiloVida)) total += 4000;
        if (!esterilizado) total += 3000;
        return total;
    }

    @Override
    public String getTipoMascota() {
        return "GATO";
    }

    @Override
    public String generarResumenClinico() {
        return "Estilo: " + estiloVida + " | Esterilizado: " + (esterilizado ? "Sí" : "No");
    }

    @Override
    public boolean requiereAislamiento() {
        return "Outdoor".equals(estiloVida) && !esterilizado;
    }

    public String getEstiloVida() {
        return estiloVida;
    }

    public void setEstiloVida(String estiloVida) throws DatoInvalidoException {
        if (estiloVida == null || estiloVida.isEmpty()) {
            throw new DatoInvalidoException("Seleccione el estilo de vida del gato.");
        }
        this.estiloVida = estiloVida;
    }

    public boolean isEsterilizado() {
        return esterilizado;
    }

    public void setEsterilizado(boolean esterilizado) {
        this.esterilizado = esterilizado;
    }
}