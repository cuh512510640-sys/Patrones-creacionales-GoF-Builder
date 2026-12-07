package soporte.orden;

import java.time.LocalDate;

/**
 * BUILDER (rol del patrón).
 *
 * Declara los PASOS para construir una {@link OrdenTrabajo}.
 * Cada paso devuelve el mismo constructor para poder encadenarlos.
 *
 * Pasos OBLIGATORIOS: conFolio, paraEquipo, conDescripcionFalla, asignadaATecnico, conModalidad.
 * Pasos OPCIONALES:   conPrioridad, agregarRefaccion, programadaPara, conTiempoEstimadoHoras,
 *                     conObservaciones, notificarA.
 */
public interface ConstructorOrden {

    // ---------- Pasos obligatorios ----------
    ConstructorOrden conFolio(String folio);

    ConstructorOrden paraEquipo(String laboratorio, String equipo);

    ConstructorOrden conDescripcionFalla(String descripcion);

    ConstructorOrden asignadaATecnico(String tecnico);

    ConstructorOrden conModalidad(Modalidad modalidad);

    // ---------- Pasos opcionales ----------
    ConstructorOrden conPrioridad(Prioridad prioridad);

    ConstructorOrden agregarRefaccion(String refaccion);

    ConstructorOrden programadaPara(LocalDate fecha);

    ConstructorOrden conTiempoEstimadoHoras(int horas);

    ConstructorOrden conObservaciones(String observaciones);

    ConstructorOrden notificarA(String correo);

    /** Reinicia el constructor para empezar una orden nueva. */
    void reiniciar();

    /**
     * Valida y entrega el objeto final.
     *
     * @throws soporte.excepcion.ConfiguracionInvalidaException si la configuración no es válida
     */
    OrdenTrabajo construir();
}
