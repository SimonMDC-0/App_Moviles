package com.example.teqruta_g11.data.room;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

/**
 * Base de datos principal de Room (SQLite) para el sistema TeqRuta (@Database).
 * Centraliza la persistencia relacional local de traslados en terreno.
 */
@Database(
    entities = {TrasladoEntity.class},
    version = 1,
    exportSchema = false
)
public abstract class TeqRutaDatabase extends RoomDatabase {

    public abstract TrasladoDao trasladoDao();

    private static volatile TeqRutaDatabase INSTANCE;

    public static TeqRutaDatabase obtenerBaseDatos(final Context context) {
        if (INSTANCE == null) {
            synchronized (TeqRutaDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                        context.getApplicationContext(),
                        TeqRutaDatabase.class,
                        "teqruta_database"
                    )
                    .fallbackToDestructiveMigration()
                    .build();
                }
            }
        }
        return INSTANCE;
    }
}

