package com.example.sistemagimnasio.model;

public class MembresiaAnual extends Membresia implements ConEntrenador {

    private static final double PRECIO_BASE = 240000;
    private static final double RECARGO_NUTRICIONAL = 30000;
    private static final double RECARGO_ENTRENADOR = 150000;

    private int cuotas;
    private boolean evaluacionNutricional;

    public MembresiaAnual(String codigo, Cliente cliente, boolean entrenador, int cuotas, boolean evaluacionNutricional) {
        super(codigo, cliente, entrenador);
        setCuotas(cuotas);
        setEvaluacionNutricional(evaluacionNutricional);
    }

    public MembresiaAnual(String codigo, Cliente cliente, boolean entrenador, String estado, int cuotas, boolean evaluacionNutricional) {
        super(codigo, cliente, entrenador, estado);
        setCuotas(cuotas);
        setEvaluacionNutricional(evaluacionNutricional);
    }

    public int getCuotas() {
        return cuotas;
    }

    public void setCuotas(int cuotas) {
        if (cuotas < 1 || cuotas > 12) {
            throw new IllegalArgumentException("La cantidad de cuotas debe estar entre 1 y 12.");
        }
        this.cuotas = cuotas;
    }

    public boolean isEvaluacionNutricional() {
        return evaluacionNutricional;
    }

    public void setEvaluacionNutricional(boolean evaluacionNutricional) {
        this.evaluacionNutricional = evaluacionNutricional;
    }

    @Override
    public boolean tieneEntrenador() {
        return isEntrenador();
    }

    @Override
    public double calcularRecargoEntrenador() {
        if (tieneEntrenador()) {
            return RECARGO_ENTRENADOR;
        }
        return 0;
    }

    @Override
    public double calcularPrecio() {
        double precio = PRECIO_BASE;
        if (evaluacionNutricional) {
            precio = precio + RECARGO_NUTRICIONAL;
        }
        return precio + calcularRecargoEntrenador();
    }

    @Override
    public String getTipo() {
        return "Anual";
    }

    @Override
    public String getPrefijoCodigo() {
        return "ANU";
    }
}
