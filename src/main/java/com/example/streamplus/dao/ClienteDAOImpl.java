package com.example.streamplus.dao;

import com.example.streamplus.bbdd.ConexionBD;
import com.example.streamplus.bbdd.ErroresBD;
import com.example.streamplus.bbdd.PersistenciaException;
import com.example.streamplus.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAOImpl implements ClienteDAO{

    @Override
    public List<Cliente> obtenerTodos() throws PersistenciaException {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT id, rut, nombre_completo, correo, telefono FROM cliente ORDER BY id";
        try (
                Connection connection = ConexionBD.obtenerConexion();
                PreparedStatement ps = connection.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
        ) {
            while (rs.next()) {
                Cliente cliente = new Cliente(rs.getString("rut"), rs.getString("nombre_completo"),
                        rs.getString("correo"), rs.getString("telefono"));
                cliente.setId(rs.getInt("id"));
                clientes.add(cliente);
            }
        } catch (SQLException e) {
            throw ErroresBD.traducir(e, "listar los clientes", null);
        }
        return clientes;
    }

    @Override
    public void insertar(Cliente cliente) throws PersistenciaException {
        String sql = "INSERT INTO cliente (rut, nombre_completo, correo, telefono) VALUES (?, ?, ?, ?)";
        try (
                Connection connection = ConexionBD.obtenerConexion();
                PreparedStatement ps = connection.prepareStatement(sql)
        ) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getCorreo());
            ps.setString(4, cliente.getTelefono());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw ErroresBD.traducir(e, "registrar el cliente",
                    "Ya existe un cliente con el RUT " + cliente.getRut() + ".");
        }
    }

    @Override
    public void actualizar(Cliente cliente) throws PersistenciaException {
        String sql = "UPDATE cliente SET rut = ?, nombre_completo = ?, correo = ?, telefono = ? WHERE id = ?";
        try (
                Connection connection = ConexionBD.obtenerConexion();
                PreparedStatement ps = connection.prepareStatement(sql)
        ) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getCorreo());
            ps.setString(4, cliente.getTelefono());
            ps.setInt(5, cliente.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw ErroresBD.traducir(e, "actualizar el cliente",
                    "Ya existe un cliente con el RUT " + cliente.getRut() + ".");
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM cliente WHERE id = ?";
        try (
                Connection connection = ConexionBD.obtenerConexion();
                PreparedStatement ps = connection.prepareStatement(sql)
        ) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            // Si el cliente tiene suscripciones, la clave foránea lo impide
            throw ErroresBD.traducir(e, "eliminar el cliente (primero elimine sus suscripciones)", null);
        }
    }
}
