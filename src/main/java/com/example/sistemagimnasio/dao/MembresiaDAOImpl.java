
package com.example.sistemagimnasio.dao;

import com.example.sistemagimnasio.model.Membresia;
import com.example.sistemagimnasio.model.MembresiaAnual;
import com.example.sistemagimnasio.model.MembresiaMensual;
import com.example.sistemagimnasio.database.ConexionDB;
import com.example.sistemagimnasio.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


public class MembresiaDAOImpl implements MembresiaDAO {

    @Override
    public void guardar(Membresia membresia) throws SQLException {
        String sql = "INSERT INTO membresias (codigo, tipo, rut_cliente, entrenador, estado, horario, dias_por_semana, cuotas, evaluacion_nutricional, imagen) " + "VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionDB.conectar()) {
            guardarCliente(conexion, membresia.getCliente());


            try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
                sentencia.setString(1, membresia.getCodigo());
                sentencia.setString(2, membresia.getTipo());
                sentencia.setString(3, membresia.getRutCliente());
                sentencia.setInt(4, membresia.isEntrenador() ? 1 : 0);
                sentencia.setString(5, membresia.getEstado());

                sentencia.setObject(6, null);
                sentencia.setObject(7, null);
                sentencia.setObject(8, null);
                sentencia.setObject(9, null);

                if (membresia instanceof MembresiaMensual mensual) {
                    sentencia.setString(6, mensual.getHorario());
                    sentencia.setInt(7, mensual.getDiasPorSemana());
                }

                if (membresia instanceof MembresiaAnual anual) {
                    sentencia.setInt(8, anual.getCuotas());
                    sentencia.setInt(9, anual.isEvaluacionNutricional() ? 1 : 0);
                }

                sentencia.setString(10, membresia.getImagen());
                sentencia.executeUpdate();

            }
        }
    }

    @Override
    public List<Membresia> listarTodos() throws SQLException {
        List<Membresia> membresias = new ArrayList<>();

        String sql = "SELECT m.codigo, m.tipo, m.rut_cliente, m.entrenador, m.estado, m.horario, m.dias_por_semana, m.cuotas, m.evaluacion_nutricional, m.imagen, " + "c.nombre, c.apellido, c.telefono, c.correo " + "FROM membresias m INNER JOIN clientes c ON m.rut_cliente = c.rut";

        try (Connection conexion = ConexionDB.conectar(); PreparedStatement sentencia = conexion.prepareStatement(sql); ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                Cliente cliente = new Cliente(resultado.getString("nombre"), resultado.getString("apellido"), resultado.getString("rut_cliente"), resultado.getString("telefono"), resultado.getString("correo"));

                String codigo = resultado.getString("codigo");
                String tipo = resultado.getString("tipo");
                boolean entrenador = resultado.getInt("entrenador") == 1;
                String estado = resultado.getString("estado");

                if (tipo.equals("Mensual")) {
                    String horario = resultado.getString("horario");
                    int diasPorSemana = resultado.getInt("dias_por_semana");

                    MembresiaMensual mensual = new MembresiaMensual(codigo, cliente, entrenador, estado, horario, diasPorSemana);
                    mensual.setImagen(resultado.getString("imagen"));
                    membresias.add(mensual);
                } else if (tipo.equals("Anual")) {
                    int cuotas = resultado.getInt("cuotas");
                    boolean evaluacionNutricional = resultado.getInt("evaluacion_nutricional") == 1;

                    MembresiaAnual anual = new MembresiaAnual(codigo, cliente, entrenador, estado, cuotas, evaluacionNutricional);
                    anual.setImagen(resultado.getString("imagen"));
                    membresias.add(anual);
                }
            }
        }
        return membresias;
    }

    @Override
    public boolean actualizar(Membresia membresia) throws SQLException {
        String sql = "UPDATE membresias SET " + "tipo = ?, " + "rut_cliente = ?, " + "entrenador = ?," + "estado = ?," + "horario = ?," + "dias_por_semana = ?," + "cuotas = ?, " + "evaluacion_nutricional = ?, " + "imagen = ? " + " WHERE codigo = ?";

        try (Connection conexion = ConexionDB.conectar()) {
            guardarCliente(conexion, membresia.getCliente());


            try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
                sentencia.setString(1, membresia.getTipo());
                sentencia.setString(2, membresia.getRutCliente());
                sentencia.setInt(3, membresia.isEntrenador() ? 1 : 0);
                sentencia.setString(4, membresia.getEstado());

                sentencia.setObject(5, null);
                sentencia.setObject(6, null);
                sentencia.setObject(7, null);
                sentencia.setObject(8, null);

                if (membresia instanceof MembresiaMensual mensual) {
                    sentencia.setString(5, mensual.getHorario());
                    sentencia.setInt(6, mensual.getDiasPorSemana());
                }

                if (membresia instanceof MembresiaAnual anual) {
                    sentencia.setInt(7, anual.getCuotas());
                    sentencia.setInt(8, anual.isEvaluacionNutricional() ? 1 : 0);
                }

                sentencia.setString(9, membresia.getImagen());
                sentencia.setString(10, membresia.getCodigo());

                int filas = sentencia.executeUpdate();
                return filas > 0;
            }
        }
    }

    @Override
    public  boolean eliminar (String codigo) throws SQLException {
        String sql = "DELETE FROM membresias WHERE codigo = ?";

        try (Connection conexion = ConexionDB.conectar(); PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, codigo);

            int filas = sentencia.executeUpdate();
            return filas > 0;
        }
    }


    private void guardarCliente (Connection conexion, Cliente cliente) throws SQLException {
        String sqlBuscar = "SELECT rut FROM clientes WHERE rut = ?";
        String sqlInsertar = "INSERT INTO clientes (rut, nombre, apellido, telefono, correo) VALUES (?, ?, ?, ?, ?)";
        String sqlActualizar = "UPDATE clientes SET nombre = ?, apellido = ?, telefono = ?, correo = ? WHERE rut = ?";

        boolean existe;
        try (PreparedStatement buscar = conexion.prepareStatement(sqlBuscar)) {
            buscar.setString(1, cliente.getRut());
            try (ResultSet resultado = buscar.executeQuery()) {
                existe = resultado.next();
            }
        }

        if (existe) {
            try (PreparedStatement actualizar = conexion.prepareStatement(sqlActualizar)) {
                actualizar.setString(1, cliente.getNombre());
                actualizar.setString(2, cliente.getApellido());
                actualizar.setString(3, cliente.getTelefono());
                actualizar.setString(4, cliente.getCorreo());
                actualizar.setString(5, cliente.getRut());
                actualizar.executeUpdate();
            }
        } else {
            try (PreparedStatement insertar = conexion.prepareStatement(sqlInsertar)) {
                insertar.setString(1, cliente.getRut());
                insertar.setString(2, cliente.getNombre());
                insertar.setString(3, cliente.getApellido());
                insertar.setString(4, cliente.getTelefono());
                insertar.setString(5, cliente.getCorreo());
                insertar.executeUpdate();
            }
        }
    }


}

