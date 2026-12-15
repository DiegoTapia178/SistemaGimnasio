package com.example.sistemagimnasio.repository;

import com.example.sistemagimnasio.dao.MembresiaDAO;
import com.example.sistemagimnasio.model.Membresia;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class GimnasioRepository {

    private static final int CUPOS_MENSUALES = 50;
    private static final int CUPOS_ANUALES = 30;

    private final MembresiaDAO membresiaDAO;

    private final List<Membresia> membresias = new ArrayList<>();

    public GimnasioRepository(MembresiaDAO membresiaDAO) throws SQLException {
        this.membresiaDAO = membresiaDAO;
        membresias.addAll(membresiaDAO.listarTodos());
    }

    public List<Membresia> listarTodos() {
        return membresias;
    }

    public void registrar(Membresia membresia) throws SQLException {
        if (buscarPorCodigo(membresia.getCodigo()) != null) {
            throw new IllegalArgumentException("Ya existe una membresia con el codigo que ingresaste " + membresia.getCodigo() + ".");
        }

        if (tieneMembresiaVigente(membresia.getRutCliente())) {
            throw new IllegalArgumentException("El cliente " + membresia.getRutCliente() + " ya tiene una membresia vigente");
        }

        if (contarVigentes(membresia.getTipo()) >= getCupoMaximo(membresia.getTipo())){
            throw new IllegalArgumentException("No quedan cupos para las membresias del tipo " + membresia.getTipo() + ".");
        }

        membresiaDAO.guardar(membresia);
        membresias.add(membresia);
    }

    public boolean actualizar(Membresia membresiaActualizada) throws SQLException {
        Membresia original = buscarPorCodigo(membresiaActualizada.getCodigo());

        if (original == null) {
            throw new IllegalArgumentException("No se encontro la membresia " + membresiaActualizada.getCodigo() + ".");
        }

        if (original.estaVencida()){
            throw new IllegalArgumentException("Una membresia vencida no se puede editar");
        }

        if (!membresiaActualizada.getRutCliente().equals(original.getRutCliente())){
            throw new IllegalArgumentException("El rut del cliente no se puede editar");
        }

        if (!membresiaActualizada.getEstado().equals(original.getEstado()) && !membresiaActualizada.getEstado().equals(original.getSiguienteEstado())){
            throw new IllegalArgumentException("El estado solo puede avanzar a: " + original.getSiguienteEstado() + ".");

        }

        boolean actualizado = membresiaDAO.actualizar(membresiaActualizada);

        if (actualizado){
            int indice = membresias.indexOf(original);
            membresias.set(indice, membresiaActualizada);
        }

        return actualizado;


    }

    public boolean eliminar(Membresia membresia) throws SQLException{
        if (membresia.estaVencida()){
            throw new IllegalArgumentException("Una membresia vencida no se puede eliminar");
        }

        boolean eliminado = membresiaDAO.eliminar(membresia.getCodigo());

        if (eliminado){
            membresias.remove(membresia);
        }

        return eliminado;
    }

    public Membresia buscarPorCodigo(String codigo){
        for (Membresia membresia : membresias){
            if (membresia.getCodigo().equalsIgnoreCase(codigo.trim())){
                return membresia;
            }
        }
        return null;
    }

    public boolean tieneMembresiaVigente(String rut){
        for (Membresia membresia : membresias){
            if (membresia.getRutCliente().equals(rut) && !membresia.estaVencida()){
                return true;
            }
        }
        return false;
    }

    public int contarVigentes(){
        int total = 0;
        for (Membresia membresia : membresias){
            if (!membresia.estaVencida()){
                total++;
            }
        }
        return total;
    }

    public int contarVigentes(String tipo){
        int total = 0;
        for (Membresia membresia : membresias){
            if (!membresia.estaVencida() && membresia.getTipo().equals(tipo)){
                total++;
            }
        }
        return total;

    }

    public int getCupoMaximo(String tipo){
        if (tipo.equals("Mensual")){
            return CUPOS_MENSUALES;
        }
        return CUPOS_ANUALES;
    }

}
