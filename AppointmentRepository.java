package com.vetcare.crm_backend.repository;

import com.vetcare.crm_backend.model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.time.LocalDate;

/**
 * Interfaz AppointmentRepository
 * Descripción: Define el contrato para la persistencia de la entidad Appointment.
 * Al extender JpaRepository, obtiene automáticamente métodos CRUD (Create, Read, Update, Delete).
 * No requiere implementación de métodos básicos.
 */
@Repository // Anotación de Spring que marca esta interfaz como un componente de acceso a datos
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    // --- Métodos Personalizados (Cumpliendo con REQ-V003 y Lógica de Negocio) ---

    /**
     * Descripción: Busca todas las citas programadas para una fecha específica.
     * Spring Data JPA genera automáticamente la consulta SQL a partir del nombre del método.
     * @param date La fecha a buscar.
     * @return Una lista de citas para esa fecha.
     */
    List<Appointment> findByDate(LocalDate date);

    /**
     * Descripción: Busca citas por veterinario en una fecha específica, útil para verificar disponibilidad.
     * @param veterinarian Nombre del veterinario.
     * @param date Fecha de la cita.
     * @return Una lista de citas que coinciden con el veterinario y la fecha.
     */
    List<Appointment> findByVeterinarianAndDate(String veterinarian, LocalDate date);

    // Nota: findByOwnerId() también podría ser útil para ver el historial del cliente (REQ-V002).
}
