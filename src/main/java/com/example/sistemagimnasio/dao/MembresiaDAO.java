package com.example.sistemagimnasio.dao;

import com.example.sistemagimnasio.model.Membresia;

import java.sql.SQLException;
import java.util.List;

public interface MembresiaDAO {

    void guardar(Membresia membresia) throws SQLException;

    List<Membresia> listarTodos() throws SQLException;

    boolean actualizar(Membresia membresia) throws SQLException;

    boolean eliminar(String codigo) throws SQLException;
}
