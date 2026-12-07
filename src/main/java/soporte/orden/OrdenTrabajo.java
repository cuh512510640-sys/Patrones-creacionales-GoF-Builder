package soporte.orden;

import java.time.LocalDate;
import java.util.List;

/**
 * PRODUCTO (rol del patrón Builder).
 *
 * Orden de trabajo que recibe un técnico para atender una solicitud de soporte.
 * Es INMUTABLE: solo se crea mediante {@link ConstructorOrdenTrabajo}
 * (su constructor no es público) y ya llega validada.
 */
public final class OrdenTrabajo {

    // Obligatorios
    private final String folio;
    private final String laboratorio;
    private final String equipo;
    private final String descripcionFalla;
    private final String tecnico;
    private final Modalidad modalidad;

    // Opcionales
    private final Prioridad prioridad;
    private final List<String> refacciones;
    private final LocalDate fechaProgramada;
    private final int tiempoEstimadoHoras;
    private final String observaciones;
    private final String correoNotificacion;

    /** Solo el constructor (Builder) del mismo paquete puede crear órdenes. */
    OrdenTrabajo(ConstructorOrdenTrabajo c) {
        this.folio = c.folio.trim();
        this.laboratorio = c.laboratorio.trim();
        this.equipo = c.equipo.trim();
        this.descripcionFalla = c.descripcionFalla.trim();
        this.tecnico = c.tecnico.trim();
        this.modalidad = c.modalidad;
        this.prioridad = c.prioridad;
        this.refacciones = List.copyOf(c.refacciones);
        this.fechaProgramada = c.fechaProgramada;
        this.tiempoEstimadoHoras = c.tiempoEstimadoHoras;
        this.observaciones = c.observaciones;
        this.correoNotificacion = c.correoNotificacion;
    }

    public String obtenerFolio() { return folio; }
    public String obtenerLaboratorio() { return laboratorio; }
    public String obtenerEquipo() { return equipo; }
    public String obtenerDescripcionFalla() { return descripcionFalla; }
    public String obtenerTecnico() { return tecnico; }
    public Modalidad obtenerModalidad() { return modalidad; }
    public Prioridad obtenerPrioridad() { return prioridad; }
    public List<String> obtenerRefacciones() { return refacciones; }
    public LocalDate obtenerFechaProgramada() { return fechaProgramada; }
    public int obtenerTiempoEstimadoHoras() { return tiempoEstimadoHoras; }
    public String obtenerObservaciones() { return observaciones; }
    public String obtenerCorreoNotificacion() { return correoNotificacion; }

    /** Ficha legible de la orden. */
    public String generarFicha() {
        StringBuilder ficha = new StringBuilder();
        ficha.append("  ┌─ ORDEN DE TRABAJO ").append(folio).append('\n');
        ficha.append("  │ Equipo:        ").append(laboratorio).append(" / ").append(equipo).append('\n');
        ficha.append("  │ Falla:         ").append(descripcionFalla).append('\n');
        ficha.append("  │ Técnico:       ").append(tecnico).append('\n');
        ficha.append("  │ Modalidad:     ").append(modalidad).append('\n');
        ficha.append("  │ Prioridad:     ").append(prioridad).append('\n');
        ficha.append("  │ Programada:    ").append(fechaProgramada).append('\n');
        ficha.append("  │ Tiempo est.:   ").append(tiempoEstimadoHoras).append(" h").append('\n');
        ficha.append("  │ Refacciones:   ").append(refacciones.isEmpty() ? "(ninguna)" : String.join(", ", refacciones)).append('\n');
        ficha.append("  │ Notificar a:   ").append(correoNotificacion == null ? "(no)" : correoNotificacion).append('\n');
        ficha.append("  └ Observaciones: ").append(observaciones.isBlank() ? "(ninguna)" : observaciones);
        return ficha.toString();
    }
}
