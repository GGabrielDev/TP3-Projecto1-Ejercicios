# Desarrollo de un Sistema de Votación Electrónica en JavaFX para la Aplicación de Arquitecturas de Software (Proyecto 1)

Este proyecto es un simulador de sistema de votación electrónica desarrollado en Java.

## Capacidades Operacionales del Sistema

Las siguientes capacidades operacionales del sistema demuestran la aplicación exitosa de los objetivos específicos:

1. **Gestión de Candidatos (CRUD)**: El programa permite al administrador agregar, eliminar y listar candidatos.
2. **Control del Ciclo Electoral (Inicio)**: El sistema permite al administrador iniciar una nueva elección (`startNewElection`), archivando automáticamente los resultados anteriores.
3. **Control del Ciclo Electoral (Cierre)**: El sistema puede cerrar la elección (`closeElection`), activando la validación que rechaza votos posteriores (Validación de Estado de la Elección).
4. **Autenticación y Registro de Votantes**: Permite el inicio de sesión al votante mediante ID/Nombre. El sistema tiene la funcionalidad de registrar automáticamente al votante si no existe.
5. **Garantía de Voto Único**: El sistema implementa una regla de negocio que verifica el estado `hasVoted`, rechazando el sufragio si el votante ya ha participado.
6. **Emisión del Sufragio**: El votante puede seleccionar un candidato y registrar su voto (`castVote`) a través de la Boleta Electrónica.
7. **Persistencia Transparente**: El sistema es capaz de cargar y guardar el estado completo de la elección en archivos JSON al inicio y durante la ejecución, conservando los datos entre sesiones.
8. **Visualización de Resultados en Tiempo Real**: El programa muestra el escrutinio actualizado al instante, presentando datos en una tabla y un gráfico de pastel.
9. **Determinación del Ganador Virtual**: El sistema calcula y despliega al candidato ganador actual basado en mayoría simple.
10. **Simulación de Votos Masivos**: Incluye una funcionalidad para la generación de votos aleatorios a gran escala, lo que permite al desarrollador probar el rendimiento y el algoritmo.
11. **Auditoría de Eventos (Logs)**: El sistema registra todas las acciones críticas (`ELECTION_START`, `VOTE_CAST`) mediante un servicio de auditoría, facilitando la trazabilidad.
12. **Consulta de Historial**: Permite al administrador acceder y visualizar los resultados detallados (gráficos y tablas) de las elecciones pasadas y archivadas.

## Requisitos
- Java 17 o superior
- Maven

## Ejecución
Para ejecutar la aplicación, utilice el siguiente comando de Maven:

```bash
mvn javafx:run
```

Este comando compilará el proyecto y lanzará la ventana principal de la aplicación.

## Pruebas
Para ejecutar las pruebas unitarias y verificar la lógica del sistema:

```bash
mvn test
```

Esto ejecutará los tests de JUnit para `ElectionManager`, `StatisticsService` y `SimulationService`.

## Configuración del Entorno
El proyecto utiliza **Maven** para la gestión de dependencias y **JavaFX** para la interfaz gráfica.
-   **JavaFX**: Configurado en el `pom.xml` mediante el plugin `javafx-maven-plugin`.

