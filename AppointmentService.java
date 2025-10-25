package com.vetcare.crm_backend.service;

import com.vetcare.crm_backend.model.Appointment;
import com.vetcare.crm_backend.repository.AppointmentRepository;
import org.springframework.stereotype.Service;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

/**
 * Clase AppointmentService
 * Descripción: Contiene la lógica de negocio para la gestión de citas.
 * Se encarga de validar reglas antes de interactuar con la base de datos (DB).
 * Cumple con la lógica de REQ-V003: Agendamiento de citas.
 */
@Service // Anotación de Spring que marca esta clase como un componente de servicio
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;

    // Horario de atención para la clínica VETCARE
    private static final LocalTime START_TIME = LocalTime.of(8, 0); // 8:00 AM
    private static final LocalTime END_TIME = LocalTime.of(17, 0); // 5:00 PM (17:00)
    private static final int SLOT_MINUTES = 30; // Citas cada 30 minutos

    /**
     * Constructor para la inyección de dependencias.
     * Spring inyecta automáticamente el AppointmentRepository (el repositorio que creaste).
     * @param appointmentRepository El repositorio de citas.
     */
    public AppointmentService(AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }

    /**
     * Descripción: Intenta crear y guardar una nueva cita.
     * Aplica reglas de negocio antes de la persistencia.
     * @param appointment El objeto Cita enviado desde el Frontend/Controller.
     * @return La cita guardada si es válida.
     * @throws IllegalStateException Si la cita no cumple con alguna regla de negocio.
     */
    public Appointment createAppointment(Appointment appointment) {

        // --- 1. VALIDACIÓN DE HORARIO DE CLÍNICA (Regla de Negocio General) ---
        if (appointment.getTime().isBefore(START_TIME) || appointment.getTime().isAfter(END_TIME)) {
            throw new IllegalStateException("Error: La clínica solo atiende entre " + START_TIME + " y " + END_TIME + ".");
        }

        // --- 2. VALIDACIÓN DE FINES DE SEMANA (Ejemplo de Regla de Negocio) ---
        if (appointment.getDate().getDayOfWeek() == DayOfWeek.SATURDAY || appointment.getDate().getDayOfWeek() == DayOfWeek.SUNDAY) {
            throw new IllegalStateException("Error: No se agendan citas los fines de semana.");
        }

        // --- 3. VALIDACIÓN DE DISPONIBILIDAD DEL VETERINARIO (REQ-V003) ---

        // 3.1. Obtener todas las citas existentes para ese veterinario en la misma fecha
        List<Appointment> existingAppointments = appointmentRepository.findByVeterinarianAndDate(
                appointment.getVeterinarian(),
                appointment.getDate()
        );

        // 3.2. Verificar conflicto de tiempo (Bloquear si ya tiene una cita en ese SLOT_MINUTES)
        for (Appointment existing : existingAppointments) {
            // Verifica si la nueva cita cae dentro de un slot de 30 minutos de una cita existente
            if (isTimeSlotConflicting(appointment.getTime(), existing.getTime())) {
                throw new IllegalStateException("Error: El veterinario " + appointment.getVeterinarian() + " ya tiene una cita programada a las " + existing.getTime() + ".");
            }
        }

        // --- 4. PERSISTENCIA ---
        // Si todas las validaciones pasan, se guarda la cita usando el Repositorio.
        return appointmentRepository.save(appointment);
    }

    /**
     * Descripción: Lógica para verificar el conflicto de tiempo (Slot de 30 minutos).
     * @param newTime La hora de la nueva cita.
     * @param existingTime La hora de la cita ya existente.
     * @return true si hay conflicto, false en caso contrario.
     */
    private boolean isTimeSlotConflicting(LocalTime newTime, LocalTime existingTime) {
        // La nueva cita no debe comenzar antes de que termine el slot de la cita existente
        LocalTime existingEndTime = existingTime.plusMinutes(SLOT_MINUTES);

        // Y la cita existente no debe comenzar antes de que termine el slot de la nueva cita
        LocalTime newEndTime = newTime.plusMinutes(SLOT_MINUTES);

        // Comprueba si los intervalos se superponen
        return (newTime.isBefore(existingEndTime) && existingTime.isBefore(newEndTime));
    }

    // --- Otros Métodos CRUD (Ejemplos) ---

    /**
     * Descripción: Recupera una cita por su ID.
     */
    public Appointment getAppointmentById(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cita no encontrada con ID: " + id));
    }

    /**
     * Descripción: Recupera todas las citas.
     */
    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }
}
