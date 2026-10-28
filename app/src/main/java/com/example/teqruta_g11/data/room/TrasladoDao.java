package com.example.teqruta_g11.data.room;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

/**
 * Data Access Object (DAO) para la entidad TrasladoEntity.
 * Define las operaciones SQL sobre SQLite mediante Room (@Dao).
 */
@Dao
public interface TrasladoDao {

    @Query("SELECT * FROM traslados ORDER BY id DESC")
    List<TrasladoEntity> obtenerTodos();

    @Query("SELECT * FROM traslados WHERE id = :id LIMIT 1")
    TrasladoEntity buscarPorId(String id);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertar(TrasladoEntity traslado);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertarTodos(List<TrasladoEntity> traslados);

    @Update
    void actualizar(TrasladoEntity traslado);

    @Query("UPDATE traslados SET estadoValidacion = :estado, validadoPorJefe = :aprobado WHERE id = :id")
    void actualizarValidacion(String id, String estado, boolean aprobado);

    @Query("UPDATE traslados SET sincronizado = 1 WHERE sincronizado = 0")
    void sincronizarPendientes();

    @Query("DELETE FROM traslados WHERE id = :id")
    void eliminarPorId(String id);

    @Query("DELETE FROM traslados")
    void eliminarTodos();
}

