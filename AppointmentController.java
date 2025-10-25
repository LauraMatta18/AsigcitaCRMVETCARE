package com.vetcare.crm_backend.controller;

import com.vetcare.crm_backend.model.Appointment;
import com.vetcare.crm_backend.service.AppointmentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * Clase AppointmentController
 * Descripción: Maneja las peticiones HTTP (RESTful API) relacionadas con la gestión de citas.
 * Es el punto de entrada para la comunicación entre el frontend (agenda_citas.html) y el backend.
 * Cumple con el REQ-V003: Agendamiento y gestión de citas.
 */
@RestController // Marca la clase como un controlador que retorna datos (no vistas)
@RequestMapping("/api/v1/citas") // Define la URL base para todos los endpoints de este controlador
public class AppointmentController {

    private final AppointmentService appointmentService;

    /**
     * Constructor para la inyección de dependencias.
     * Spring inyecta automáticamente el AppointmentService.
     */
    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    // ----------------------------------------------------------------------------------
    // ENDPOINT PARA CREAR UNA CITA (Recibe la petición POST del Frontend)
    // ----------------------------------------------------------------------------------

    /**
     * Maneja la solicitud POST para crear una nueva cita.
     * Este endpoint es el que recibirá la data del formulario de 'agenda_citas.html'.
     *
     * @param appointment El objeto Cita (en formato JSON) enviado en el cuerpo de la solicitud.
     * @return ResponseEntity con la cita creada y el estado 201 (Created), o un error 400.
     */
    @PostMapping // Mapea las solicitudes POST a /api/v1/citas
    public ResponseEntity<?> createAppointment(@RequestBody Appointment appointment) {
        try {
            // Llama al servicio para ejecutar la lógica de negocio (validaciones)
            Appointment createdAppointment = appointmentService.createAppointment(appointment);

            // Si tiene éxito, retorna 201 Created y la cita guardada
            return new ResponseEntity<>(createdAppointment, HttpStatus.CREATED);
        } catch (IllegalStateException e) {
            // Captura errores de lógica de negocio (ej: conflicto de horario, fuera de horario de clínica)
            // Retorna 400 Bad Request con el mensaje de error para que el frontend lo muestre.
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            // Captura otros errores inesperados
            return new ResponseEntity<>("Error interno al procesar la cita.", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // ----------------------------------------------------------------------------------
    // ENDPOINT PARA OBTENER CITAS (Útil para llenar el calendario del Frontend)
    // ----------------------------------------------------------------------------------

    /**
     * Maneja la solicitud GET para obtener todas las citas.
     * @return Lista de todas las citas y estado 200 (OK).
     */
    @GetMapping
    public ResponseEntity<List<Appointment>> getAllAppointments() {
        List<Appointment> appointments = appointmentService.getAllAppointments();
        return new ResponseEntity<>(appointments, HttpStatus.OK);
    }
}
