# Flujo agéntico — Builder

Este documento describe el flujo de trabajo asistido por inteligencia artificial que se usó para construir el caso de uso y la validación humana que hizo el equipo.

## 1. Objetivo

Construir, con apoyo de un agente de IA, un caso de uso en Java del proyecto personal (**Sistema de Gestión de Soporte Técnico para Laboratorios de Informática**) que aplique el patrón **Builder**. El caso de uso construye paso a paso una **Orden de Trabajo** con campos obligatorios y opcionales, permite al menos dos configuraciones válidas y rechaza de forma explícita las configuraciones inválidas.

## 2. Entradas

| Entrada | Descripción |
|---|---|
| Instrucciones de la actividad | Criterios de aceptación y entregables obligatorios publicados en Classroom |
| SRS v0.1 del proyecto | Requisitos del sistema de soporte técnico: solicitudes, técnicos, prioridades y laboratorios |
| Proyectos anteriores (Factory Method y Abstract Factory) | Misma temática y convenciones, para mantener coherencia |
| Infografía de referencia | Material adjunto por el docente sobre Builder |
| Convenciones del equipo | Nombres, variables y mensajes en español; código organizado en carpetas; Java 17 |

## 3. Agentes y herramientas utilizadas

| Herramienta | Uso en el flujo |
|---|---|
| **Claude (asistente de IA, modo agente)** | Análisis del caso de uso, definición de campos y reglas, generación de código, diagramas, infografía y documentación |
| **OpenJDK 21 (javac / java)** | Compilación y ejecución del programa |
| **Graphviz** | Generación del diagrama de clases en SVG |
| **Matplotlib (Python)** | Generación del diagrama de secuencia en SVG y de la infografía PNG |
| **Git / GitHub** | Control de versiones y publicación del repositorio |

## 4. Pasos del flujo

```
[Instrucciones + SRS] → 1. Análisis → 2. Campos y reglas → 3. Código → 4. Ejecución → 5. UML (SVG) → 6. Infografía y documentación → 7. Revisión humana → 8. Publicación
```

1. **Análisis del problema.** Se pidió al agente un objeto del dominio con muchos campos y opciones. Se eligió la **Orden de Trabajo** que recibe el técnico al atender una solicitud.
2. **Definición de campos y reglas.** El agente propuso 5 campos obligatorios, 6 opcionales con valores por defecto y 6 reglas de validación. El equipo revisó la lista y la aprobó (ver sección 6).
3. **Generación del código.** El agente escribió el Builder (`ConstructorOrden`), el Builder concreto (`ConstructorOrdenTrabajo`), el producto inmutable (`OrdenTrabajo`), el Director (`DirectorOrdenes`) y la excepción `ConfiguracionInvalidaException`, organizados en las carpetas `orden`, `director` y `excepcion`.
4. **Ejecución y demostración.** Se compiló con `javac` y se ejecutó `Principal`. La salida muestra dos configuraciones válidas (una con el Director y otra paso a paso) y dos inválidas rechazadas con su lista de errores. Se corrigió una etiqueta de la demostración que no coincidía con los errores mostrados.
5. **Diagramas UML en SVG.** El agente generó `diagrama_clases.svg` (roles del patrón) y `diagrama_secuencia.svg` (con tres marcos: configuración 1, configuración 2 y configuración inválida). Se revisaron visualmente y se corrigieron elementos encimados.
6. **Infografía y documentación.** El agente elaboró `infografia_patron.png` y redactó el `README.md`, con las tablas de pasos, campos y reglas, y este documento.
7. **Revisión humana** (ver sección 6).
8. **Publicación.** Se inicializó el repositorio Git, se hizo commit y se subió a GitHub; la URL se entregó en Classroom.

## 5. Archivos generados

| Archivo | Contenido |
|---|---|
| `src/main/java/soporte/orden/ConstructorOrden.java` | Builder (interfaz con los pasos) |
| `src/main/java/soporte/orden/ConstructorOrdenTrabajo.java` | Builder concreto con valores por defecto y validación |
| `src/main/java/soporte/orden/OrdenTrabajo.java` | Producto inmutable |
| `src/main/java/soporte/orden/Modalidad.java`, `Prioridad.java` | Enumeraciones |
| `src/main/java/soporte/director/DirectorOrdenes.java` | Director con dos recetas |
| `src/main/java/soporte/excepcion/ConfiguracionInvalidaException.java` | Rechazo explícito con lista de errores |
| `src/main/java/soporte/Principal.java` | Demostración ejecutable |
| `pom.xml` | Configuración Maven opcional |
| `README.md` | Documentación principal |
| `docs/uml/diagrama_clases.svg` | Diagrama de clases |
| `docs/uml/diagrama_secuencia.svg` | Diagrama de secuencia |
| `docs/infografia_patron.png` | Infografía: definición, funcionamiento, cuándo usarlo, ventajas y limitaciones |
| `docs/flujo_agentico.md` | Este documento |

## 6. Validación humana

El equipo revisó y aprobó cada resultado del agente antes de publicarlo:

| Punto revisado | Cómo se validó | Resultado |
|---|---|---|
| El objeto pertenece al dominio del proyecto | Se comparó la Orden de Trabajo con el SRS v0.1 (solicitudes, técnicos, prioridades) | ✅ Aprobado |
| Los pasos están separados del objeto final | Revisión del código: los pasos están en el Builder y `OrdenTrabajo` no tiene constructor público ni métodos *set* | ✅ Aprobado |
| Campos obligatorios y opcionales correctos | Se revisó la tabla de campos del README contra el código | ✅ Aprobado |
| Las reglas de validación tienen sentido para el negocio | El equipo confirmó cada regla (orden remota sin refacciones, ALTA en máximo 4 h, etc.) | ✅ Aprobado |
| Dos configuraciones válidas y el manejo de una inválida | Se ejecutó el programa: 2 órdenes creadas y 2 rechazadas con mensajes claros | ✅ Aprobado |
| Nombres, variables y mensajes en español | Revisión manual de todo el código | ✅ Aprobado |
| Diagramas UML coinciden con el código | Se comparó cada clase, método y relación con el código fuente | ✅ Aprobado |
| Infografía | El equipo revisó el contenido y ajustó la redacción | ✅ Aprobado |

**Decisiones tomadas por el equipo (no por el agente):** elegir la Orden de Trabajo como objeto, definir qué campos son obligatorios, aprobar las reglas de negocio y los valores por defecto, decidir que una configuración inválida lance una excepción con todos los errores, y aprobar la versión final antes de subirla.
