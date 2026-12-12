package com.example.sistemagimnasio.model;

public abstract class Membresia {

    private String codigo;
    private boolean entrenador;
    private String estado;

    public Membresia(String codigo, boolean entrenador) {
        setCodigo(codigo);
        setEntrenador(entrenador);
        this.estado = "Recientemente suscrito";
    }

    public Membresia(String codigo, boolean entrenador, String estado) {
        setCodigo(codigo);
        setEntrenador(entrenador);
        setEstado(estado);
    }

    public String getCodigo() {
        return codigo;
    }

    private void setCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("El código de la membresía es obligatorio.");
        }

        codigo = codigo.trim().toUpperCase();

        if (codigo.length() != 8 || !codigo.startsWith(getPrefijoCodigo() + "-")) {
            throw new IllegalArgumentException("El código debe tener el formato " + getPrefijoCodigo() + "-0001.");
        }

        try {
            Integer.parseInt(codigo.substring(4));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Los últimos 4 caracteres del código deben ser números.");
        }

        this.codigo = codigo;
    }

    public boolean isEntrenador() {
        return entrenador;
    }

    public void setEntrenador(boolean entrenador) {
        this.entrenador = entrenador;
    }

    public String getEntrenadorTexto() {
        return entrenador ? "Sí" : "No";
    }

    public String getEstado() {
        return estado;
    }

    private void setEstado(String estado) {
        if (!estado.equals("Recientemente suscrito") && !estado.equals("Activo")
                && !estado.equals("A punto de vencer") && !estado.equals("Vencido")) {
            throw new IllegalArgumentException("El estado de la suscripción no es válido.");
        }
        this.estado = estado;
    }

    public String getSiguienteEstado() {
        if (estado.equals("Recientemente suscrito")) {
            return "Activo";
        } else if (estado.equals("Activo")) {
            return "A punto de vencer";
        } else if (estado.equals("A punto de vencer")) {
            return "Vencido";
        }
        return null;
    }

    public void cambiarEstado(String nuevoEstado) {
        if (estaVencida()) {
            throw new IllegalArgumentException("Una membresía vencida no se puede modificar.");
        }

        if (nuevoEstado.equals(estado)) {
            return;
        }

        if (!nuevoEstado.equals(getSiguienteEstado())) {
            throw new IllegalArgumentException("Solo puede avanzar al siguiente estado: " + getSiguienteEstado() + ".");
        }

        this.estado = nuevoEstado;
    }

    public boolean estaVencida() {
        return estado.equals("Vencido");
    }

    public double getPrecio() {
        return calcularPrecio();
    }

    public abstract double calcularPrecio();

    public abstract String getTipo();

    public abstract String getPrefijoCodigo();

    @Override
    public String toString() {
        return codigo + " - " + getTipo() + " (" + estado + ")";
    }
}
