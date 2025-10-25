package com.vetcare.crm_backend.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Clase Appointment (Cita)
 * Descripción: Representa la entidad de una cita médica en el sistema VETCARE.
 * Esta clase se mapea a una tabla en la base de datos utilizando JPA.
 * Cumple con el REQ-V003: Agendamiento y gestión de citas.
 */
@Entity // Anotación de JPA que marca esta clase como una tabla de DB
@Data // Anotación de Lombok: Genera automáticamente Getters, Setters, toString, equals y hashCode.
@Table(name = "citas") // Define el nombre de la tabla en la DB
public class Appointment {

    // --- Atributos de la Entidad ---

    @Id // Marca el campo como la clave primaria de la tabla
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Indica que la DB se encarga de generar el ID automáticamente
    private Long id;

    @Column(nullable = false)
    private String ownerId; // ID del Propietario (REQ-V002). En un proyecto completo, sería una relación @ManyToOne.

    @Column(nullable = false)
    private LocalDate date; // Fecha de la cita (Usamos LocalDate para la fecha)

    @Column(nullable = false)
    private LocalTime time; // Hora de la cita (Usamos LocalTime para la hora)

    @Column(nullable = false)
    private String veterinarian; // Nombre del Veterinario asignado

    @Column(nullable = false, length = 500)
    private String reason; // Motivo detallado de la cita (coincide con el campo 'reason' del HTML)

    @Column(nullable = false)
    private String status = "PENDIENTE"; // Estado inicial: PENDIENTE, CONFIRMADA, CANCELADA, COMPLETADA

    // Nota: Aunque no se incluye aquí para simplificar, se requerirían atributos para
    // la Mascota (Pet) y una relación @ManyToOne con el Propietario (Owner) y Veterinario.
}