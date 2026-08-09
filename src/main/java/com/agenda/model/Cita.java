package com.agenda.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Cita {
    private int id;
    private int userId;
    private String nombre;
    private LocalDate fecha;
    private LocalTime hora;
    private String comentarios;

    public Cita() {
    }

    public Cita(int id, int userId, String nombre, LocalDate fecha, LocalTime hora, String comentarios) {
        this.id = id;
        this.userId = userId;
        this.nombre = nombre;
        this.fecha = fecha;
        this.hora = hora;
        this.comentarios = comentarios;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public LocalTime getHora() {
        return hora;
    }

    public void setHora(LocalTime hora) {
        this.hora = hora;
    }

    public String getComentarios() {
        return comentarios;
    }

    public void setComentarios(String comentarios) {
        this.comentarios = comentarios;
    }
}
