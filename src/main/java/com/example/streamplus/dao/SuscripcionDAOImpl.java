package com.example.streamplus.dao;

import com.example.streamplus.bbdd.ConexionBD;
import com.example.streamplus.bbdd.ErroresBD;
import com.example.streamplus.bbdd.PersistenciaException;
import com.example.streamplus.model.*;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SuscripcionDAOImpl implements SuscripcionDAO {

    // Valores de la tabla tipo_suscripcion
    private static final int TIPO_YOUTUBE = 1;
    private static final int TIPO_NETFLIX = 2;

    @Override
    public List<Suscripcion> obtenerTodos() throws PersistenciaException {
        List<Suscripcion> suscripciones = new ArrayList<>();
        String sql = "SELECT s.id, s.codigo, s.id_tipo, s.id_estado, s.nombre_usuario, s.correo, "
                + "s.fecha_contratacion, s.fecha_vencimiento, s.plan_contratado, s.cantidad_usuarios, "
                + "s.acceso_music, s.pantallas, s.calidad, "
                + "c.id AS id_cliente, c.rut, c.nombre_completo, c.correo AS correo_cliente, c.telefono "
                + "FROM suscripcion s INNER JOIN cliente c ON c.id = s.id_cliente ORDER BY s.id";
        try (
                Connection connection = ConexionBD.obtenerConexion();
                PreparedStatement ps = connection.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
        ) {
            while (rs.next()) {
                Cliente cliente = new Cliente(rs.getString("rut"), rs.getString("nombre_completo"),
                        rs.getString("correo_cliente"), rs.getString("telefono"));
                cliente.setId(rs.getInt("id_cliente"));
                LocalDate contratacion = rs.getDate("fecha_contratacion").toLocalDate();

                Suscripcion suscripcion;
                // Según id_tipo se crea el objeto de la clase que corresponde (herencia / polimorfismo)
                if (rs.getInt("id_tipo") == TIPO_YOUTUBE) {
                    suscripcion = new YouTubeSuscripcion(rs.getString("codigo"), cliente,
                            rs.getString("nombre_usuario"), rs.getString("correo"), contratacion,
                            PlanYouTube.valueOf(rs.getString("plan_contratado")),
                            rs.getInt("cantidad_usuarios"), rs.getBoolean("acceso_music"));
                } else {
                    suscripcion = new NetflixSuscripcion(rs.getString("codigo"), cliente,
                            rs.getString("nombre_usuario"), rs.getString("correo"), contratacion,
                            PlanNetflix.valueOf(rs.getString("plan_contratado")),
                            rs.getInt("pantallas"), CalidadImagen.desdeEtiqueta(rs.getString("calidad")));
                }
                suscripcion.setId(rs.getInt("id"));
                suscripcion.setEstado(EstadoSuscripcion.desdeId(rs.getInt("id_estado")));
                suscripcion.setFechaVencimiento(rs.getDate("fecha_vencimiento").toLocalDate());
                suscripciones.add(suscripcion);
            }
        } catch (SQLException e) {
            throw ErroresBD.traducir(e, "listar las suscripciones", null);
        }
        return suscripciones;
    }

    @Override
    public int contarVigentesPorCliente(int idCliente) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM suscripcion WHERE id_cliente = ? AND id_estado <> ?";
        try (
                Connection connection = ConexionBD.obtenerConexion();
                PreparedStatement ps = connection.prepareStatement(sql)
        ) {
            ps.setInt(1, idCliente);
            ps.setInt(2, EstadoSuscripcion.CANCELADA.getId());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw ErroresBD.traducir(e, "contar las suscripciones del cliente", null);
        }
    }

    @Override
    public boolean existeCodigo(String codigo) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM suscripcion WHERE codigo = ?";
        try (
                Connection connection = ConexionBD.obtenerConexion();
                PreparedStatement ps = connection.prepareStatement(sql)
        ) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw ErroresBD.traducir(e, "verificar el código de la suscripción", null);
        }
    }

    @Override
    public void insertar(Suscripcion suscripcion) throws PersistenciaException {
        String sql = "INSERT INTO suscripcion (id_cliente, id_tipo, id_estado, codigo, nombre_usuario, correo, "
                + "fecha_contratacion, fecha_vencimiento, plan_contratado, cantidad_usuarios, acceso_music, "
                + "pantallas, calidad) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (
                Connection connection = ConexionBD.obtenerConexion();
                PreparedStatement ps = connection.prepareStatement(sql)
        ) {
            ps.setInt(1, suscripcion.getCliente().getId());
            ps.setInt(2, suscripcion instanceof YouTubeSuscripcion ? TIPO_YOUTUBE : TIPO_NETFLIX);
            ps.setInt(3, suscripcion.getEstado().getId());
            ps.setString(4, suscripcion.getCodigo());
            ps.setString(5, suscripcion.getNombreUsuario());
            ps.setString(6, suscripcion.getCorreo());
            ps.setDate(7, Date.valueOf(suscripcion.getFechaContratacion()));
            ps.setDate(8, Date.valueOf(suscripcion.getFechaVencimiento()));
            asignarDatosDelPlan(ps, suscripcion, 9); // parámetros 9 al 13
            ps.executeUpdate();
        } catch (SQLException e) {
            throw ErroresBD.traducir(e, "registrar la suscripción",
                    "Ya existe una suscripción con el código " + suscripcion.getCodigo() + ".");
        }
    }

    @Override
    public void actualizar(Suscripcion suscripcion) throws PersistenciaException {
        String sql = "UPDATE suscripcion SET id_estado = ?, nombre_usuario = ?, correo = ?, fecha_vencimiento = ?, "
                + "plan_contratado = ?, cantidad_usuarios = ?, acceso_music = ?, pantallas = ?, calidad = ? "
                + "WHERE id = ?";
        try (
                Connection connection = ConexionBD.obtenerConexion();
                PreparedStatement ps = connection.prepareStatement(sql)
        ) {
            ps.setInt(1, suscripcion.getEstado().getId());
            ps.setString(2, suscripcion.getNombreUsuario());
            ps.setString(3, suscripcion.getCorreo());
            ps.setDate(4, Date.valueOf(suscripcion.getFechaVencimiento()));
            asignarDatosDelPlan(ps, suscripcion, 5); // parámetros 5 al 9
            ps.setInt(10, suscripcion.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw ErroresBD.traducir(e, "actualizar la suscripción", null);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM suscripcion WHERE id = ?";
        try (
                Connection connection = ConexionBD.obtenerConexion();
                PreparedStatement ps = connection.prepareStatement(sql)
        ) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw ErroresBD.traducir(e, "eliminar la suscripción", null);
        }
    }

    // Asigna 5 parámetros seguidos (plan, usuarios, music, pantallas, calidad).
    // Lo que no corresponde al tipo de la suscripción queda en NULL.
    private void asignarDatosDelPlan(PreparedStatement ps, Suscripcion suscripcion, int inicio) throws SQLException {
        if (suscripcion instanceof YouTubeSuscripcion youtube) {
            ps.setString(inicio, youtube.getPlan().name());
            ps.setInt(inicio + 1, youtube.getCantidadUsuarios());
            ps.setBoolean(inicio + 2, youtube.isAccesoYouTubeMusic());
            ps.setNull(inicio + 3, Types.INTEGER);
            ps.setNull(inicio + 4, Types.VARCHAR);
        } else if (suscripcion instanceof NetflixSuscripcion netflix) {
            ps.setString(inicio, netflix.getPlan().name());
            ps.setNull(inicio + 1, Types.INTEGER);
            ps.setNull(inicio + 2, Types.BOOLEAN);
            ps.setInt(inicio + 3, netflix.getPantallasSimultaneas());
            ps.setString(inicio + 4, netflix.getCalidad().getEtiqueta());
        }
    }
}
