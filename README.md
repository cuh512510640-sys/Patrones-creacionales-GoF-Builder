# Builder — Sistema de Gestión de Soporte Técnico

Implementación en Java del patrón de diseño creacional **Builder (GoF)** aplicado a un caso de uso del proyecto personal de la materia de Ingeniería de Software: el **Sistema de Gestión de Solicitudes de Soporte Técnico para los Laboratorios de Informática** de un centro universitario.

---

## 1. Problema

Cuando una solicitud de soporte se aprueba, el coordinador genera una **Orden de Trabajo** para el técnico. Esta orden tiene muchos datos: unos son **obligatorios** (folio, equipo, falla, técnico, modalidad) y otros son **opcionales** (prioridad, refacciones, fecha, tiempo estimado, observaciones, correo de aviso). Además, debe cumplir **reglas de negocio**; por ejemplo, una orden remota no puede pedir refacciones.

Crear el objeto con un constructor de 12 parámetros sería ilegible y propenso a errores (`new OrdenTrabajo("HW-0007", "LAB-1", "PC-07", ..., null, null, 3, ...)`). Además, podrían quedar órdenes a medias o inválidas en el sistema.

## 2. Caso de uso: «Generar orden de trabajo para una solicitud»

| Elemento | Descripción |
|---|---|
| Actor | Coordinador o técnico de soporte |
| Precondición | Existe una solicitud de soporte registrada |
| Flujo principal | 1. El actor indica los datos obligatorios de la orden. 2. Agrega, si quiere, los datos opcionales. 3. Solicita construir la orden. 4. El sistema valida obligatorios y reglas. 5. El sistema entrega la orden de trabajo lista e inmutable. |
| Flujo alterno | Si falta un dato obligatorio o se rompe una regla, el sistema **rechaza** la orden lanzando `ConfiguracionInvalidaException` con la lista de **todos** los errores. No se crea ningún objeto. |
| Postcondición | El técnico recibe una orden válida y completa. |

## 3. Patrón aplicado: Builder

**Definición:** separa la construcción de un objeto complejo de su representación, de modo que el mismo proceso de construcción pueda crear distintas configuraciones.

### Identificación de roles

| Rol GoF | Clase del proyecto | Carpeta |
|---|---|---|
| **Builder** (interfaz con los pasos) | `ConstructorOrden` | `orden/` |
| **Builder concreto** | `ConstructorOrdenTrabajo` | `orden/` |
| **Producto** | `OrdenTrabajo` (inmutable y con constructor no público) | `orden/` |
| **Director** | `DirectorOrdenes` (recetas de configuraciones frecuentes) | `director/` |
| **Cliente** | `Principal` | raíz `soporte/` |
| Rechazo explícito | `ConfiguracionInvalidaException` | `excepcion/` |

> `OrdenTrabajo` y `ConstructorOrdenTrabajo` están en el mismo paquete para que el constructor de la orden no sea público. Así, **la única forma de crear una orden es mediante el Builder**, y siempre llega validada.

### Pasos de construcción y campos

| Paso (método del Builder) | Campo | ¿Obligatorio? | Valor por defecto |
|---|---|---|---|
| `conFolio(folio)` | folio | ✅ Sí | — |
| `paraEquipo(laboratorio, equipo)` | laboratorio, equipo | ✅ Sí | — |
| `conDescripcionFalla(descripcion)` | descripcionFalla | ✅ Sí | — |
| `asignadaATecnico(tecnico)` | tecnico | ✅ Sí | — |
| `conModalidad(modalidad)` | modalidad (`REMOTA` / `PRESENCIAL`) | ✅ Sí | — |
| `conPrioridad(prioridad)` | prioridad (`BAJA` / `MEDIA` / `ALTA`) | ⬜ Opcional | `MEDIA` |
| `agregarRefaccion(refaccion)` | refacciones (0 o más) | ⬜ Opcional | lista vacía |
| `programadaPara(fecha)` | fechaProgramada | ⬜ Opcional | hoy |
| `conTiempoEstimadoHoras(horas)` | tiempoEstimadoHoras | ⬜ Opcional | 2 h |
| `conObservaciones(texto)` | observaciones | ⬜ Opcional | vacío |
| `notificarA(correo)` | correoNotificacion | ⬜ Opcional | sin aviso |
| `construir()` | — | Paso final: valida y entrega la `OrdenTrabajo` | — |
| `reiniciar()` | — | Limpia el Builder (se llama solo después de `construir()`) | — |

Los pasos se pueden **encadenar** en cualquier orden porque cada uno devuelve el mismo Builder.

### Reglas de validación (en `construir()`)

1. Los 5 campos obligatorios deben tener valor.
2. Una orden **REMOTA** no puede llevar refacciones.
3. El tiempo estimado debe estar entre **1 y 40 horas**.
4. Una orden de prioridad **ALTA** debe resolverse en **máximo 4 horas**.
5. La fecha programada no puede ser anterior a hoy.
6. Si se da un correo de notificación, debe tener un formato válido.

Si alguna regla falla, `construir()` **no crea la orden** y lanza `ConfiguracionInvalidaException`, que trae la lista completa de errores (`obtenerErrores()`).

### Configuraciones válidas que se demuestran

| | Configuración 1: Remota de software | Configuración 2: Presencial de hardware |
|---|---|---|
| ¿Cómo se construye? | Con el **Director** (`construirOrdenRemotaSoftware`) | **Paso a paso** desde el cliente |
| Modalidad | REMOTA | PRESENCIAL |
| Prioridad | BAJA | ALTA |
| Refacciones | Ninguna | Fuente de poder, cable de corriente |
| Tiempo estimado | 1 h | 3 h |
| Notificación | No | Sí (correo del docente) |

## 4. Estructura de carpetas

```
Patrones-creacionales-GoF-Builder/
├── pom.xml                          # Configuración Maven (Java 17), opcional
├── README.md                        # Este documento
├── .gitignore
├── src/main/java/soporte/
│   ├── Principal.java               # CLIENTE: demuestra 2 configuraciones válidas y 2 inválidas
│   ├── orden/
│   │   ├── ConstructorOrden.java          # BUILDER (interfaz con los pasos)
│   │   ├── ConstructorOrdenTrabajo.java   # BUILDER CONCRETO (pasos, valores por defecto y validación)
│   │   ├── OrdenTrabajo.java              # PRODUCTO (inmutable)
│   │   ├── Modalidad.java                 # Enum REMOTA / PRESENCIAL
│   │   └── Prioridad.java                 # Enum BAJA / MEDIA / ALTA
│   ├── director/
│   │   └── DirectorOrdenes.java           # DIRECTOR (recetas de configuraciones)
│   └── excepcion/
│       └── ConfiguracionInvalidaException.java  # Rechazo explícito con lista de errores
└── docs/
    ├── flujo_agentico.md            # Flujo de trabajo asistido por IA
    ├── infografia_patron.png        # Infografía del patrón
    └── uml/
        ├── diagrama_clases.svg      # Diagrama de clases con los roles del patrón
        └── diagrama_secuencia.svg   # Diagrama de secuencia del caso de uso
```

## 5. Requisitos

- **Java JDK 17** o superior (probado con OpenJDK 21).
- Opcional: **Apache Maven 3.8+**. El proyecto no tiene dependencias externas.

## 6. Instrucciones para ejecutar

Clonar el repositorio:

```bash
git clone https://github.com/cuh512510640-sys/Patrones-creacionales-GoF-Builder.git
cd Patrones-creacionales-GoF-Builder
```

**Opción A: solo con el JDK**

Linux / macOS / Git Bash:
```bash
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out soporte.Principal
```

Windows (PowerShell):
```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out soporte.Principal
```

**Opción B: con Maven**
```bash
mvn compile
java -cp target/classes soporte.Principal
```

> En Windows, si los acentos o los símbolos se ven mal, ejecute antes `chcp 65001`
> o use `java -Dstdout.encoding=UTF-8 -cp out soporte.Principal`.

### Resultado de la ejecución

(Las fechas dependen del día en que se ejecute.)

```
=== Sistema de Gestión de Soporte Técnico - Laboratorios de Informática ===
=== Patrón Builder: construcción de Órdenes de Trabajo ===

[1] Configuración válida 1: orden REMOTA de software (usando el Director)
  ┌─ ORDEN DE TRABAJO SW-0001
  │ Equipo:        LAB-2 / PC-14
  │ Falla:         NetBeans marca error de licencia
  │ Técnico:       Ing. Laura Méndez
  │ Modalidad:     REMOTA
  │ Prioridad:     BAJA
  │ Programada:    2026-12-04
  │ Tiempo est.:   1 h
  │ Refacciones:   (ninguna)
  │ Notificar a:   (no)
  └ Observaciones: Atender por conexión remota fuera del horario de clase.
  ✔ Orden creada correctamente.

[2] Configuración válida 2: orden PRESENCIAL de hardware (paso a paso)
  ┌─ ORDEN DE TRABAJO HW-0007
  │ Equipo:        LAB-1 / PC-07
  │ Falla:         La computadora no enciende
  │ Técnico:       Téc. Carlos Ruiz
  │ Modalidad:     PRESENCIAL
  │ Prioridad:     ALTA
  │ Programada:    2026-12-05
  │ Tiempo est.:   3 h
  │ Refacciones:   Fuente de poder 500 W, Cable de corriente
  │ Notificar a:   docente.redes@cuh.edu.mx
  └ Observaciones: Revisar también el regulador de la mesa 2.
  ✔ Orden creada correctamente.

[3] Configuración INVÁLIDA: sin técnico ni modalidad, ALTA con 8 h y correo inválido
  ✘ Orden RECHAZADA. Errores encontrados:
     - Falta el técnico asignado
     - Falta la modalidad de atención (REMOTA o PRESENCIAL)
     - Una orden de prioridad ALTA debe resolverse en máximo 4 horas
     - El correo de notificación no es válido

[4] Configuración INVÁLIDA: orden REMOTA que pide refacciones
  ✘ Orden RECHAZADA: Una orden REMOTA no puede llevar refacciones (requiere atención PRESENCIAL)
```

## 7. Diagramas UML

| Diagrama | Archivo |
|---|---|
| Clases (roles del patrón) | [`docs/uml/diagrama_clases.svg`](docs/uml/diagrama_clases.svg) |
| Secuencia del caso de uso | [`docs/uml/diagrama_secuencia.svg`](docs/uml/diagrama_secuencia.svg) |

![Diagrama de clases](docs/uml/diagrama_clases.svg)

![Diagrama de secuencia](docs/uml/diagrama_secuencia.svg)

## 8. Documentación adicional

- [Flujo agéntico](docs/flujo_agentico.md)
- [Infografía del patrón](docs/infografia_patron.png)
