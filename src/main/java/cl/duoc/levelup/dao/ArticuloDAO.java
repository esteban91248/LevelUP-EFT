package cl.duoc.levelup.dao;

import cl.duoc.levelup.model.Articulo;

import java.util.List;

public interface ArticuloDAO {

    List<Articulo> obtenerTodos() throws PersistenciaException;

    void insertar(Articulo articulo) throws PersistenciaException;

    void actualizar(Articulo articulo) throws PersistenciaException;

    void eliminar(String codigo) throws PersistenciaException;
}
