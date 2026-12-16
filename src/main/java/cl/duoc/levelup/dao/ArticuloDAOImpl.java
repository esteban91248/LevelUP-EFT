package cl.duoc.levelup.dao;

import cl.duoc.levelup.conexion.ConexionBD;
import cl.duoc.levelup.model.Articulo;
import cl.duoc.levelup.model.Cliente;
import cl.duoc.levelup.model.Estado;
import cl.duoc.levelup.model.JuegoMesa;
import cl.duoc.levelup.model.Videojuego;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

import java.util.ArrayList;
import java.util.List;

public class ArticuloDAOImpl implements ArticuloDAO{

    @Override
    public List<Articulo> obtenerTodos() throws PersistenciaException {
        List<Articulo> articulos = new ArrayList<>();
        String sql = "SELECT a.*, c.nombre AS cli_nombre, c.telefono AS cli_telefono "
                + "FROM articulo a JOIN cliente c ON c.rut = a.rut_cliente ORDER BY a.codigo";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Cliente cliente = new Cliente(rs.getString("rut_cliente"),
                        rs.getString("cli_nombre"), rs.getString("cli_telefono"));
                String codigo = rs.getString("codigo");
                String titulo = rs.getString("titulo");
                int anio = rs.getInt("anio");
                int dias = rs.getInt("dias");
                Estado estado = Estado.valueOf(rs.getString("estado"));
                String tipo = rs.getString("tipo");

                if (Videojuego.TIPO.equals(tipo)) {
                    articulos.add(new Videojuego(codigo, titulo, anio,dias, estado, cliente,
                            rs.getString("plataforma"), rs.getString("clasificacion")));
                } else if (JuegoMesa.TIPO.equals(tipo)) {
                    articulos.add(new JuegoMesa(codigo, titulo, anio, dias, estado, cliente,
                            rs.getInt("jugadores"), rs.getInt("duracion")));
                } else {
                    throw new PersistenciaException("Tipo de articulo desconocido en la base de datos: " + tipo);
                }
            }
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("Error al obtener el listado de articulos: " + e.getMessage(), e);
        }
        return articulos;
    }

    @Override
    public void insertar(Articulo a) throws PersistenciaException {
        String sql = "INSERT INTO articulo (codigo, tipo, titulo, anio, dias, estado, rut_cliente, "
                + "plataforma, clasificacion, jugadores, duracion) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, a.getCodigo());
            ps.setString(2, a.getTipo());
            ps.setString(3, a.getTitulo());
            ps.setInt(4, a.getAnio());
            ps.setInt(5, a.getDias());
            ps.setString(6, a.getEstado().name());
            ps.setString(7, a.getCliente().getRut());
            asignarDatosPropios(ps, 8, a);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw  new PersistenciaException("Error al registrar el articulo: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Articulo a) throws PersistenciaException {
        String sql = "UPDATE articulo SET titulo = ?, anio = ?, dias = ?, estado = ?, rut_cliente = ?, "
                + "plataforma = ?, clasificacion = ?, jugadores = ?, duracion = ? WHERE codigo = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, a.getTitulo());
            ps.setInt(2, a.getAnio());
            ps.setInt(3, a.getDias());
            ps.setString(4, a.getEstado().name());
            ps.setString(5, a.getCliente().getRut());
            asignarDatosPropios(ps, 6, a);
            ps.setString(10, a.getCodigo());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el articulo: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM articulo WHERE codigo = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el artículo: " + e.getMessage(), e);
        }
    }

    private void asignarDatosPropios(PreparedStatement ps, int inicio, Articulo a) throws SQLException {
        ps.setNull(inicio, Types.VARCHAR);
        ps.setNull(inicio + 1, Types.VARCHAR);
        ps.setNull(inicio + 2, Types.INTEGER);
        ps.setNull(inicio + 3, Types.INTEGER);
        if (a instanceof Videojuego v) {
            ps.setString(inicio, v.getPlataforma());
            ps.setString(inicio + 1, v.getClasificacion());
        } else if (a instanceof JuegoMesa j) {
            ps.setInt(inicio + 2, j.getJugadores());
            ps.setInt(inicio + 3, j.getDuracion());
        }
    }
}
