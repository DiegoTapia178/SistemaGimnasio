package com.example.sistemagimnasio.model;

public class Cliente {

    private String nombre;
    private String apellido;
    private String rut;
    private String telefono;
    private String correo;

    public Cliente(String nombre, String apellido, String rut, String telefono, String correo){
        setNombre(nombre);
        setApellido(apellido);
        setRut(rut);
        setTelefono(telefono);
        setCorreo(correo);
    }

    public String getNombre(){
        return nombre;
    }

    public void setNombre(String nombre){
        if (nombre == null || nombre.trim().isEmpty()){
            throw new IllegalArgumentException("Rellenar el nombre es obligatorio");
        }
        if (!soloLetras(nombre.trim())){
            throw new IllegalArgumentException("El nombre solo debe contener letras");
        }
        this.nombre = nombre.trim();
    }

    public String getApellido(){
        return apellido;
    }

    public void setApellido(String apellido){
        if (apellido == null || apellido.trim().isEmpty()){
            throw new IllegalArgumentException("Rellenar el apellido es obligatorio");
        }
        if (!soloLetras(apellido.trim())){
            throw new IllegalArgumentException("El apellido solo debe contener letras");
        }
        this.apellido = apellido.trim();
    }

    public String getRut(){
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || rut.trim().isEmpty()) {
            throw new IllegalArgumentException("El rut es obligatorio");
        }
        rut = rut.trim().toUpperCase().replace(".", "");

        int posicionGuion = rut.indexOf("-");
        if (posicionGuion == -1 || posicionGuion == rut.length() - 1) {
            throw new IllegalArgumentException("El rut debe tener un guion y digito verificador");
        }

        String cuerpo = rut.substring(0, posicionGuion);
        String digito = rut.substring(posicionGuion + 1);

        int numero;
        try {
            numero = Integer.parseInt(cuerpo);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Antes del guion el rut solo debe contener numeros");
        }

        if (numero < 1000000){
            throw new IllegalArgumentException("El rut ingresado no es valido");
        }

        if (!digito.equals(calcularDigitoVerificador(numero))){
            throw new IllegalArgumentException("El digito verificador del rut no es correcto");
        }
        this.rut = numero + "-" + digito;
    }

    public String getTelefono(){
        return telefono;
    }

    public void setTelefono(String telefono){
        if (telefono == null || telefono.trim().isEmpty()){
            throw new IllegalArgumentException("El telefono es obligatorio");
        }
        telefono = telefono.trim();

        if (telefono.length() != 9){
            throw new IllegalArgumentException("El telefono debe tener 9 digitos");
        }

        if (!soloNumero(telefono)){
            throw new IllegalArgumentException("El telefono solo debe contener numeros");
        }
        this.telefono = telefono;
    }

    public String getCorreo(){
        return correo;
    }

    public void setCorreo(String correo){
        if (correo == null || correo.trim().isEmpty()){
            throw new IllegalArgumentException("El correo es obligatorio");
        }

        correo = correo.trim().toLowerCase();

        if (correo.contains(" ")){
            throw new IllegalArgumentException("El correo no debe contener espacios");
        }

        int posicionArroba = correo.indexOf("@");
        if (posicionArroba <= 0){
            throw new IllegalArgumentException("El correo debe tener un arroba despues del texto");
        }

        String dominio = correo.substring(posicionArroba + 1);
        int posicionPunto = dominio.indexOf(".");
        if (posicionPunto <= 0 || posicionPunto == dominio.length() - 1){
            throw new IllegalArgumentException("El correo debe tener un dominio valido");
        }

        this.correo = correo;
    }

    private boolean soloLetras(String texto){
        for (int i = 0; i < texto.length(); i++){
            char letra = texto.charAt(i);
            if (!Character.isLetter(letra) && letra != ' '){
                return false;
            }
        }
        return true;
    }

    private String calcularDigitoVerificador(int numero){
        int suma = 0;
        int multiplicador = 2;

        while (numero > 0){
            int ultimoDigito = numero % 10;
            suma = suma + ultimoDigito * multiplicador;
            numero = numero / 10;
            multiplicador++;
            if (multiplicador > 7){
                multiplicador = 2;
            }
        }
        int resultado = 11 - (suma % 11);

        if (resultado == 11){
            return "0";
        } else if (resultado == 10) {
            return "K";
        }
        return String.valueOf(resultado);
    }

    private boolean soloNumero(String texto){
        for (int i = 0; i < texto.length(); i++){
            if (!Character.isDigit(texto.charAt(i))){
                return false;
            }
        }
        return true;
    }

    @Override
    public String toString(){
        return nombre + " " + apellido + " (" + rut + ")";
    }



}
