package soporte.orden;

import soporte.excepcion.ConfiguracionInvalidaException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * BUILDER CONCRETO.
 *
 * Guarda los datos de cada paso, aplica valores por defecto a los campos
 * opcionales y, en {@link #construir()}, valida todo antes de crear la orden.
 */
public class ConstructorOrdenTrabajo implements ConstructorOrden {

    // Valores por defecto de los campos opcionales
    static final Prioridad PRIORIDAD_POR_DEFECTO = Prioridad.MEDIA;
    static final int HORAS_POR_DEFECTO = 2;

    // Obligatorios
    String folio;
    String laboratorio;
    String equipo;
    String descripcionFalla;
    String tecnico;
    Modalidad modalidad;

    // Opcionales
    Prioridad prioridad;
    List<String> refacciones;
    LocalDate fechaProgramada;
    int tiempoEstimadoHoras;
    String observaciones;
    String correoNotificacion;

    public ConstructorOrdenTrabajo() {
        reiniciar();
    }

    @Override
    public void reiniciar() {
        folio = null;
        laboratorio = null;
        equipo = null;
        descripcionFalla = null;
        tecnico = null;
        modalidad = null;
        prioridad = PRIORIDAD_POR_DEFECTO;
        refacciones = new ArrayList<>();
        fechaProgramada = LocalDate.now();
        tiempoEstimadoHoras = HORAS_POR_DEFECTO;
        observaciones = "";
        correoNotificacion = null;
    }

    @Override
    public ConstructorOrden conFolio(String folio) {
        this.folio = folio;
        return this;
    }

    @Override
    public ConstructorOrden paraEquipo(String laboratorio, String equipo) {
        this.laboratorio = laboratorio;
        this.equipo = equipo;
        return this;
    }

    @Override
    public ConstructorOrden conDescripcionFalla(String descripcion) {
        this.descripcionFalla = descripcion;
        return this;
    }

    @Override
    public ConstructorOrden asignadaATecnico(String tecnico) {
        this.tecnico = tecnico;
        return this;
    }

    @Override
    public ConstructorOrden conModalidad(Modalidad modalidad) {
        this.modalidad = modalidad;
        return this;
    }

    @Override
    public ConstructorOrden conPrioridad(Prioridad prioridad) {
        this.prioridad = prioridad;
        return this;
    }

    @Override
    public ConstructorOrden agregarRefaccion(String refaccion) {
        this.refacciones.add(refaccion);
        return this;
    }

    @Override
    public ConstructorOrden programadaPara(LocalDate fecha) {
        this.fechaProgramada = fecha;
        return this;
    }

    @Override
    public ConstructorOrden conTiempoEstimadoHoras(int horas) {
        this.tiempoEstimadoHoras = horas;
        return this;
    }

    @Override
    public ConstructorOrden conObservaciones(String observaciones) {
        this.observaciones = observaciones;
        return this;
    }

    @Override
    public ConstructorOrden notificarA(String correo) {
        this.correoNotificacion = correo;
        return this;
    }

    @Override
    public OrdenTrabajo construir() {
        List<String> errores = validar();
        if (!errores.isEmpty()) {
            reiniciar();
            throw new ConfiguracionInvalidaException(errores);
        }
        OrdenTrabajo orden = new OrdenTrabajo(this);
        reiniciar();
        return orden;
    }

    /** Revisa campos obligatorios y reglas de negocio; devuelve todos los errores encontrados. */
    private List<String> validar() {
        List<String> errores = new ArrayList<>();

        // Campos obligatorios
        if (estaVacio(folio)) errores.add("Falta el folio de la solicitud");
        if (estaVacio(laboratorio) || estaVacio(equipo)) errores.add("Falta el laboratorio o el equipo");
        if (estaVacio(descripcionFalla)) errores.add("Falta la descripción de la falla");
        if (estaVacio(tecnico)) errores.add("Falta el técnico asignado");
        if (modalidad == null) errores.add("Falta la modalidad de atención (REMOTA o PRESENCIAL)");

        // Reglas de negocio
        if (prioridad == null) errores.add("La prioridad no puede ser nula");
        if (modalidad == Modalidad.REMOTA && !refacciones.isEmpty())
            errores.add("Una orden REMOTA no puede llevar refacciones (requiere atención PRESENCIAL)");
        if (tiempoEstimadoHoras < 1 || tiempoEstimadoHoras > 40)
            errores.add("El tiempo estimado debe estar entre 1 y 40 horas");
        if (prioridad == Prioridad.ALTA && tiempoEstimadoHoras > 4)
            errores.add("Una orden de prioridad ALTA debe resolverse en máximo 4 horas");
        if (fechaProgramada == null || fechaProgramada.isBefore(LocalDate.now()))
            errores.add("La fecha programada no puede ser anterior a hoy");
        if (correoNotificacion != null && !correoNotificacion.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+"))
            errores.add("El correo de notificación no es válido");

        return errores;
    }

    private static boolean estaVacio(String texto) {
        return texto == null || texto.isBlank();
    }
}
