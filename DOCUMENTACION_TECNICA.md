# DOCUMENTACIÓN TÉCNICA

## 1. Introducción
El presente proyecto tiene como finalidad el desarrollo de un sistema de votación electrónica ("Electronic Ballot Simulator") que permita modernizar y agilizar los procesos electorales tradicionales. La importancia de este sistema radica en su capacidad para reducir tiempos de conteo, minimizar errores humanos y garantizar la transparencia del sufragio mediante el uso de tecnologías de software. La metodología empleada se basa en el desarrollo iterativo e incremental, utilizando Java y JavaFX para la construcción de una interfaz robusta y amigable. El informe detalla la arquitectura, implementación y validación del sistema.

## 2. Análisis Crítico
El caso de estudio plantea la necesidad de un sistema que gestione candidatos, votantes y el registro de votos de manera segura y eficiente.
**Fortalezas:**
- **Eficiencia:** El conteo es instantáneo y libre de errores aritméticos manuales.
- **Usabilidad:** La interfaz gráfica facilita la participación de votantes sin experiencia técnica.
- **Auditoría:** El sistema de logs permite rastrear todas las acciones críticas.
**Debilidades:**
- **Dependencia Tecnológica:** Requiere hardware y energía eléctrica constante.
- **Seguridad:** Aunque se implementan validaciones, un sistema real requeriría encriptación avanzada y autenticación biométrica.
**Oportunidades:**
- Implementación de voto remoto seguro.
- Integración con bases de datos nacionales de identidad.

## 3. Objetivo General
Desarrollar una aplicación de escritorio en Java que simule un sistema de votación electrónica completo, permitiendo la gestión de candidatos, votantes y el proceso electoral con una interfaz gráfica amigable.

## 4. Objetivos Específicos
- Implementar un módulo de administración para gestionar candidatos y votantes.
- Desarrollar una interfaz gráfica intuitiva para la emisión del voto.
- Asegurar la integridad del voto mediante validaciones de identidad.
- Permitir la persistencia de datos para recuperar el estado de la elección.
- Generar reportes y estadísticas de los resultados en tiempo real.

## 5. Diagrama de Flujo

```mermaid
graph TD
    A[Inicio] --> B{¿Elección Activa?}
    B -- No --> C[Admin Inicia Elección]
    C --> B
    B -- Sí --> D[Login Votante]
    D --> E{¿Votante Registrado?}
    E -- No --> F[Registrar Nuevo Votante]
    E -- Sí --> G{¿Ya Votó?}
    G -- Sí --> H[Mostrar Error]
    G -- No --> I[Acceso a Boleta]
    F --> I
    I --> J[Seleccionar Candidato]
    J --> K[Confirmar Voto]
    K --> L[Guardar Voto y Actualizar Estado]
    L --> M[Fin Sesión Votante]
    M --> D
```

## 6. Tablas de Clases y Métodos

| Clase | Paquete | Descripción Principal | Métodos Clave |
|-------|---------|-----------------------|---------------|
| `ElectionManager` | `model` | Singleton que gestiona el estado global de la elección. | `startNewElection()`, `castVote()`, `closeElection()` |
| `Candidate` | `model` | Representa a un candidato. | `incrementVote()`, `getVoteCount()` |
| `Voter` | `model` | Representa a un votante. | `hasVoted()`, `setHasVoted()` |
| `Vote` | `model` | Representa un voto individual. | Constructor |
| `SimulationService` | `service` | Genera votos masivos para pruebas. | `simulateVotes(int count)` |
| `StatisticsService` | `service` | Calcula resultados y estadísticas. | `getPercentagePerCandidate()`, `getWinner()` |
| `AuditService` | `service` | Registra eventos en logs. | `log(String action, String details)` |
| `AdminController` | `controller` | Gestiona la UI de administración. | `handleAddCandidate()`, `handleStartElection()` |
| `VotingController` | `controller` | Gestiona la UI de votación. | `handleVote()`, `loadCandidates()` |

## 7. Validaciones
- Validación de DNI único.
- Validación de campos obligatorios en registro.
- Validación de voto único por elector.

## 8. Código y Pantallas

El código fuente está organizado siguiendo el patrón MVC (Modelo-Vista-Controlador).
- **Modelo:** Clases en `com.voting.model` definen la lógica de negocio y datos.
- **Vista:** Archivos FXML en `src/main/resources/com/voting/view` definen la interfaz gráfica.
- **Controlador:** Clases en `com.voting.controller` manejan la interacción entre la vista y el modelo.

**Pantallas Principales:**
1.  **Menú Principal:** Punto de entrada para Votantes y Administradores.
2.  **Login de Votante:** Formulario para ingresar Cédula y Nombre.
3.  **Boleta Electrónica:** Tarjetas con colores distintivos para cada candidato.
4.  **Panel de Administración:** Tabla de gestión de candidatos y controles de elección.
5.  **Resultados:** Gráfico de pastel y tabla de porcentajes en tiempo real.
6.  **Historial:** Lista de elecciones pasadas archivadas.

## 9. Conclusiones
El proyecto ha logrado cumplir con todos los objetivos planteados. Se ha desarrollado un sistema de votación funcional, seguro y fácil de usar.
**Logros destacados:**
- Implementación exitosa de un patrón MVC limpio.
- Interfaz gráfica moderna y responsiva (JavaFX).
- Sistema de simulación de votos optimizado para alto rendimiento.
- Persistencia de datos robusta utilizando JSON y Gson.
- Capacidad de auditoría y revisión histórica de elecciones.

El sistema está listo para ser utilizado en simulacros electorales y demostraciones académicas.

## 10. Referencias
- Java Documentation
- Gson Library Documentation
