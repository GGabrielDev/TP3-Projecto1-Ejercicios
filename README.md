# Simulador de Boleta Electrónica

Este proyecto es un simulador de sistema de votación electrónica desarrollado en Java.

## Funcionalidades
1. Gestión de Candidatos
2. Gestión de Electores
3. Configuración de Elección
4. Autenticación de Votante
5. Interfaz de Boleta Digital
6. Conteo en Tiempo Real
7. Simulación de Votos Masivos
8. Reportes y Estadísticas
9. Auditoría (Logs)
10. Persistencia de Datos

## Requisitos
- Java 17 o superior
- Maven (opcional, para gestión de dependencias)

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
-   **JFoenix**: Librería añadida para componentes Material Design.

