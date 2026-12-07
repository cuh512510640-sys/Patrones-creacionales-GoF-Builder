package soporte;

import soporte.director.DirectorOrdenes;
import soporte.excepcion.ConfiguracionInvalidaException;
import soporte.orden.ConstructorOrden;
import soporte.orden.ConstructorOrdenTrabajo;
import soporte.orden.Modalidad;
import soporte.orden.OrdenTrabajo;
import soporte.orden.Prioridad;

import java.time.LocalDate;

/**
 * Punto de entrada (CLIENTE). Demuestra:
 *  1. Configuración válida 1 (remota de software) construida por el Director.
 *  2. Configuración válida 2 (presencial de hardware) construida paso a paso por el cliente.
 *  3. Dos configuraciones inválidas rechazadas con ConfiguracionInvalidaException.
 */
public class Principal {

    public static void main(String[] args) {
        System.out.println("=== Sistema de Gestión de Soporte Técnico - Laboratorios de Informática ===");
        System.out.println("=== Patrón Builder: construcción de Órdenes de Trabajo ===\n");

        ConstructorOrden constructor = new ConstructorOrdenTrabajo();
        DirectorOrdenes director = new DirectorOrdenes(constructor);

        // 1) Configuración válida 1: con el Director
        System.out.println("[1] Configuración válida 1: orden REMOTA de software (usando el Director)");
        OrdenTrabajo ordenRemota = director.construirOrdenRemotaSoftware(
                "SW-0001", "LAB-2", "PC-14", "NetBeans marca error de licencia", "Ing. Laura Méndez");
        System.out.println(ordenRemota.generarFicha());
        System.out.println("  ✔ Orden creada correctamente.\n");

        // 2) Configuración válida 2: paso a paso desde el cliente
        System.out.println("[2] Configuración válida 2: orden PRESENCIAL de hardware (paso a paso)");
        OrdenTrabajo ordenPresencial = constructor
                .conFolio("HW-0007")                          // obligatorio
                .paraEquipo("LAB-1", "PC-07")                 // obligatorio
                .conDescripcionFalla("La computadora no enciende") // obligatorio
                .asignadaATecnico("Téc. Carlos Ruiz")         // obligatorio
                .conModalidad(Modalidad.PRESENCIAL)           // obligatorio
                .conPrioridad(Prioridad.ALTA)                 // opcional
                .agregarRefaccion("Fuente de poder 500 W")    // opcional (0..n)
                .agregarRefaccion("Cable de corriente")
                .conTiempoEstimadoHoras(3)                    // opcional
                .programadaPara(LocalDate.now().plusDays(1))  // opcional
                .notificarA("docente.redes@cuh.edu.mx")      // opcional
                .conObservaciones("Revisar también el regulador de la mesa 2.")
                .construir();
        System.out.println(ordenPresencial.generarFicha());
        System.out.println("  ✔ Orden creada correctamente.\n");

        // 3) Configuración inválida: faltan obligatorios y se rompen reglas de negocio
        System.out.println("[3] Configuración INVÁLIDA: sin técnico ni modalidad, ALTA con 8 h y correo inválido");
        try {
            constructor
                    .conFolio("RED-0003")
                    .paraEquipo("LAB-5", "Switch principal")
                    .conDescripcionFalla("Sin internet en todo el laboratorio")
                    .conPrioridad(Prioridad.ALTA)
                    .conTiempoEstimadoHoras(8)
                    .agregarRefaccion("Switch de 24 puertos")
                    .notificarA("correo-sin-arroba")
                    .construir();
            System.out.println("  ✘ Error: se aceptó una orden inválida.");
        } catch (ConfiguracionInvalidaException e) {
            System.out.println("  ✘ Orden RECHAZADA. Errores encontrados:");
            for (String error : e.obtenerErrores()) {
                System.out.println("     - " + error);
            }
        }

        // 4) Otra inválida: modalidad REMOTA con refacciones
        System.out.println("\n[4] Configuración INVÁLIDA: orden REMOTA que pide refacciones");
        try {
            constructor
                    .conFolio("SW-0002")
                    .paraEquipo("LAB-3", "PC-01")
                    .conDescripcionFalla("Office no abre")
                    .asignadaATecnico("Ing. Laura Méndez")
                    .conModalidad(Modalidad.REMOTA)
                    .agregarRefaccion("Memoria RAM 8 GB")
                    .construir();
        } catch (ConfiguracionInvalidaException e) {
            System.out.println("  ✘ Orden RECHAZADA: " + e.obtenerErrores().get(0));
        }
    }
}
