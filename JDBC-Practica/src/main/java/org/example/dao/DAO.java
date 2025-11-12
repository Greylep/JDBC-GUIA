package org.example.dao;

import java.util.List;
import java.util.Optional;

public interface DAO<T> {


    Optional<T> save(T t);

    /**
     * Actualiza una entidad (T) existente en la base de datos.
     * Devuelve un Optional con la entidad actualizada.
     */
    Optional<T> update(T t);

    /**
     * Elimina una entidad (T) de la base de datos.
     * Devuelve un Optional con la entidad que se eliminó.
     */
    Optional<T> delete(T t);

    /**
     * Devuelve una Lista con todas las entidades (T) de la tabla.
     */
    List<T> findAll();

    /**
     * Busca una entidad (T) por su Clave Primaria (ID).
     * Devuelve un Optional, que estará vacío (Optional.empty()) si no se encuentra.
     */
    Optional<T> findById(Integer id);
}