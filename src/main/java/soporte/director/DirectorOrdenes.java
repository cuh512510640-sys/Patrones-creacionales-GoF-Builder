package soporte.director;

import soporte.orden.ConstructorOrden;
import soporte.orden.Modalidad;
import soporte.orden.OrdenTrabajo;
import soporte.orden.Prioridad;

/**
 * DIRECTOR (rol del patrón Builder).
 *
 * Conoce el ORDEN de los pasos para fabricar configuraciones frecuentes
 * de órdenes de trabajo. Trabaja con la interfaz {@link ConstructorOrden}.
 */
public class DirectorOrdenes {

    private final ConstructorOrden constructor;

    public DirectorOrdenes(ConstructorOrden constructor) {
        this.constructor = constructor;
    }

    /**
     * CONFIGURACIÓN 1: atención REMOTA de software.
     * Solo obligatorios + prioridad BAJA y observación estándar.
     */
    public OrdenTrabajo construirOrdenRemotaSoftware(String folio, String laboratorio, String equipo,
                                                     String falla, String tecnico) {
        return constructor
                .conFolio(folio)
                .paraEquipo(laboratorio, equipo)
                .conDescripcionFalla(falla)
                .asignadaATecnico(tecnico)
                .conModalidad(Modalidad.REMOTA)
                .conPrioridad(Prioridad.BAJA)
                .conTiempoEstimadoHoras(1)
                .conObservaciones("Atender por conexión remota fuera del horario de clase.")
                .construir();
    }

    /**
     * CONFIGURACIÓN 2: atención PRESENCIAL de hardware urgente.
     * Prioridad ALTA, con refacciones y aviso al usuario.
     */
    public OrdenTrabajo construirOrdenPresencialHardware(String folio, String laboratorio, String equipo,
                                                         String falla, String tecnico,
                                                         String correoUsuario, String... refacciones) {
        constructor
                .conFolio(folio)
                .paraEquipo(laboratorio, equipo)
                .conDescripcionFalla(falla)
                .asignadaATecnico(tecnico)
                .conModalidad(Modalidad.PRESENCIAL)
                .conPrioridad(Prioridad.ALTA)
                .conTiempoEstimadoHoras(3)
                .notificarA(correoUsuario);
        for (String refaccion : refacciones) {
            constructor.agregarRefaccion(refaccion);
        }
        return constructor.construir();
    }
}
