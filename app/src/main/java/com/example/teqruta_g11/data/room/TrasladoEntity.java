package com.example.teqruta_g11.data.room;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

/**
 * Entidad de persistencia relacional SQLite mapeada mediante Room (@Entity).
 * Representa la tabla "traslados" en la base de datos local "teqruta_database".
 * Integra odómetros, evidencia fotográfica y coordenadas del sensor nativo GPS.
 */
@Entity(tableName = "traslados")
public class TrasladoEntity {

    @PrimaryKey
    @NonNull
    public String id;

    public String tecnicoNombre;
    public String vehiculoPatente;
    public String destinoId;
    public String destinoNombre;
    public String destinoCiudad;
    public String destinoUbicacion;
    public double destinoDistanciaOficialKm;
    public double destinoCostoPeaje;
    public String horaInicio;
    public String horaFin;
    public double kmDeclarado;
    public double tarifaCombustibleLitro;
    public double costoTotalCalculado;
    public double desviacionKm;
    public String estadoValidacion;
    public boolean validadoPorJefe;
    public boolean sincronizado;

    @Nullable
    public String evidenciaUri;

    @Nullable
    public Double odometroInicial;

    @Nullable
    public Double odometroFinal;

    @Nullable
    public String coordenadasGps;

    public TrasladoEntity() {
        this.id = "";
    }

    @Ignore
    public TrasladoEntity(@NonNull String id, String tecnicoNombre, String vehiculoPatente,
                          String destinoId, String destinoNombre, String destinoCiudad,
                          String destinoUbicacion, double destinoDistanciaOficialKm, double destinoCostoPeaje,
                          String horaInicio, String horaFin, double kmDeclarado,
                          double tarifaCombustibleLitro, double costoTotalCalculado,
                          double desviacionKm, String estadoValidacion, boolean validadoPorJefe,
                          boolean sincronizado, @Nullable String evidenciaUri,
                          @Nullable Double odometroInicial, @Nullable Double odometroFinal,
                          @Nullable String coordenadasGps) {
        this.id = id;
        this.tecnicoNombre = tecnicoNombre;
        this.vehiculoPatente = vehiculoPatente;
        this.destinoId = destinoId;
        this.destinoNombre = destinoNombre;
        this.destinoCiudad = destinoCiudad;
        this.destinoUbicacion = destinoUbicacion;
        this.destinoDistanciaOficialKm = destinoDistanciaOficialKm;
        this.destinoCostoPeaje = destinoCostoPeaje;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.kmDeclarado = kmDeclarado;
        this.tarifaCombustibleLitro = tarifaCombustibleLitro;
        this.costoTotalCalculado = costoTotalCalculado;
        this.desviacionKm = desviacionKm;
        this.estadoValidacion = estadoValidacion;
        this.validadoPorJefe = validadoPorJefe;
        this.sincronizado = sincronizado;
        this.evidenciaUri = evidenciaUri;
        this.odometroInicial = odometroInicial;
        this.odometroFinal = odometroFinal;
        this.coordenadasGps = coordenadasGps;
    }
}
