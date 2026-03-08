package com.triumbarber;

import java.io.Serializable;

/**
 * Modelo de datos que representa una Cita en el sistema.
 */
public class Cita implements Serializable {
    private String id;
    private String barbero;
    private String fecha;
    private String hora;
    private String clienteId;
    private String clienteEmail;
    private String clienteTelefono;
    private String clienteNombre;
    private String clienteApellidos;
    private String estado;

    /**
     * Constructor vacío requerido para Firestore.
     */
    public Cita() {}

    /**
     * Obtiene el identificador de la cita.
     */
    public String getId() { return id; }

    /**
     * Establece el identificador de la cita.
     */
    public void setId(String id) { this.id = id; }

    /**
     * Obtiene el nombre del barbero asignado.
     */
    public String getBarbero() { return barbero; }

    /**
     * Establece el nombre del barbero asignado.
     */
    public void setBarbero(String barbero) { this.barbero = barbero; }

    /**
     * Obtiene la fecha de la cita.
     */
    public String getFecha() { return fecha; }

    /**
     * Establece la fecha de la cita.
     */
    public void setFecha(String fecha) { this.fecha = fecha; }

    /**
     * Obtiene la hora de la cita.
     */
    public String getHora() { return hora; }

    /**
     * Establece la hora de la cita.
     */
    public void setHora(String hora) { this.hora = hora; }

    /**
     * Obtiene el ID del cliente que realizó la reserva.
     */
    public String getClienteId() { return clienteId; }

    /**
     * Establece el ID del cliente.
     */
    public void setClienteId(String clienteId) { this.clienteId = clienteId; }

    /**
     * Obtiene el email del cliente.
     */
    public String getClienteEmail() { return clienteEmail; }

    /**
     * Establece el email del cliente.
     */
    public void setClienteEmail(String clienteEmail) { this.clienteEmail = clienteEmail; }

    /**
     * Obtiene el teléfono del cliente.
     */
    public String getClienteTelefono() { return clienteTelefono; }

    /**
     * Establece el teléfono del cliente.
     */
    public void setClienteTelefono(String clienteTelefono) { this.clienteTelefono = clienteTelefono; }

    /**
     * Obtiene el nombre del cliente.
     */
    public String getClienteNombre() { return clienteNombre; }

    /**
     * Establece el nombre del cliente.
     */
    public void setClienteNombre(String clienteNombre) { this.clienteNombre = clienteNombre; }

    /**
     * Obtiene los apellidos del cliente.
     */
    public String getClienteApellidos() { return clienteApellidos; }

    /**
     * Establece los apellidos del cliente.
     */
    public void setClienteApellidos(String clienteApellidos) { this.clienteApellidos = clienteApellidos; }

    /**
     * Obtiene el estado de la cita (Pendiente, Terminado, etc.).
     */
    public String getEstado() { return estado; }

    /**
     * Establece el estado de la cita.
     */
    public void setEstado(String estado) { this.estado = estado; }
}