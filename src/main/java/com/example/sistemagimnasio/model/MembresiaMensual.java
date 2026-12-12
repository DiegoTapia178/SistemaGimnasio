package com.example.sistemagimnasio.model;

public class MembresiaMensual extends Membresia implements ConEntrenador {

    private static final double PRECIO_BASE = 25000;
    private static final double RECARGO_HORARIO_COMPLETO = 5000;
    private static final double RECARGO_ENTRENADOR = 15000;

    private String horario;
    private int diasPorSemana;

    public MembresiaMensual(String codigo,Cliente cliente, boolean entrenador, String horario, int diasPorSemana) {
        super(codigo, cliente, entrenador);
        setHorario(horario);
        setDiasPorSemana(diasPorSemana);
    }

    public MembresiaMensual(String codigo, Cliente cliente, boolean entrenador, String estado, String horario, int diasPorSemana) {
        super(codigo, cliente, entrenador, estado);
        setHorario(horario);
        setDiasPorSemana(diasPorSemana);
    }

    public String getHorario() {
        return horario;
    }

    public void setHorario(String horario) {
        if (horario == null || (!horario.equals("Mañana") && !horario.equals("Tarde") && !horario.equals("Completo"))) {
            throw new IllegalArgumentException("Seleccione un horario: Mañana, Tarde o Completo.");
        }
        this.horario = horario;
    }

    public int getDiasPorSemana() {
        return diasPorSemana;
    }

    public void setDiasPorSemana(int diasPorSemana) {
        if (diasPorSemana < 1 || diasPorSemana > 7) {
            throw new IllegalArgumentException("Los días por semana deben estar entre 1 y 7.");
        }
        this.diasPorSemana = diasPorSemana;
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
        if (horario.equals("Completo")) {
            precio = precio + RECARGO_HORARIO_COMPLETO;
        }
        return precio + calcularRecargoEntrenador();
    }

    @Override
    public String getTipo() {
        return "Mensual";
    }

    @Override
    public String getPrefijoCodigo() {
        return "MEN";
    }
}
