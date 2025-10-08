# Visualizador de Datos - P2-Maven

Resumen
-------
Aplicación Java (Swing) para visualizar datasets CSV (y XML en parte), con selección de dataset, vista tabular y generación de gráficas (barras, tarta, dispersión). Incluye la posibilidad de descargar un fichero CSV desde una URL y guardarlo en la carpeta `data/`.

Contenido de este README
- Requisitos
- Cómo compilar y ejecutar
- Uso de la aplicación (flujo principal)
- Estructura del proyecto y ficheros relevantes
- Notas de arquitectura y refactor
- Problemas conocidos y soluciones
- Cómo contribuir

Requisitos
----------
- Java 11+ (JDK instalado y `java`/`javac` en PATH).
- Maven (para compilar el proyecto) — si usas IDE puedes ejecutar `Main` desde allí.
- Conexión a internet para probar la descarga desde URL.

Si no tienes Maven instalado puedes ejecutar la aplicación desde tu IDE (IntelliJ IDEA, Eclipse) importando el proyecto como Maven.

Compilar y ejecutar (línea de comandos - Windows cmd.exe)
------------------------------------------------------
Abre una consola (cmd.exe) apuntando a la carpeta raíz del proyecto (donde está `pom.xml`) y ejecuta:

```cmd
cd /d D:\ModeladoSoftware\P2-Maven
mvn -DskipTests package
```

Si el build se completa, ejecuta el JAR:

```cmd
java -jar target\P2-Maven.-1.0-SNAPSHOT.jar
```

Alternativa (IDE): importa el proyecto Maven en tu IDE y ejecuta la clase `org.example.Main`.

Uso - flujo principal de la aplicación
-------------------------------------
1. Al arrancar aparece el diálogo "Selecciona dataset".
   - En la parte superior verás un combo con los ficheros CSV detectados en la carpeta `data/`.
   - Si no hay ficheros, el combo estará vacío y puedes usar el bloque "URL / Nombre del fichero / Guardar como CSV".

2. Descargar un CSV desde una URL:
   - Introduce la URL pública del CSV en el campo `URL:`.
   - Opcional: introduce un `Nombre del fichero:`. Si lo dejas vacío se usará el segmento final de la URL o `download.csv`.
   - Pulsa `Guardar como CSV`. La descarga ocurre en segundo plano (no bloquea la UI). El fichero se guarda en `data/` y el combo se refresca cuando termina.
   - Nota: se sobrescribirá cualquier fichero con el mismo nombre.

3. Selecciona un dataset del combo y pulsa `Aceptar` para cargarlo.
   - El `DataContext` analizará y cargará el fichero (se detecta el formato CSV o XML según extensión).
   - Se abre la ventana principal del `DataViewer` con la tabla y los controles de visualización.

4. En `DataViewer`:
   - Elige la columna de *Etiquetas* (solo cualitativas) y la(s) columna(s) de datos.
   - Selecciona el `Modo` (1 variable / 2 variables) y el `Tipo de gráfica` apropiado.
   - Pulsa `Generar Gráfica` para abrir la ventana de la gráfica (`ChartWindow`).

5. En la ventana de gráfica (`ChartWindow`):
   - Hay controles de paginación: entradas por página, anterior/siguiente y la etiqueta de página. La gráfica se renderiza usando sólo la página actual (útil para datasets grandes).
   - Tipos soportados: Barras (1 variable), Tarta (1 variable), Dispersión (2 variables).

Estructura del proyecto (ficheros destacados)
--------------------------------------------
- `pom.xml` — fichero de build Maven.
- `src/main/java/org/example/Main.java` — punto de entrada.
- `src/main/java/org/example/DataContext.java` — carga de datos y orquestador de análisis.
- `src/main/java/org/example/ui/DatasetSelectorDialog.java` — diálogo para seleccionar/detectar descargar datasets.
- `src/main/java/org/example/ui/DataViewer.java` — ventana principal: tabla, selección de columnas y generación de gráficas.
- `src/main/java/org/example/ui/ChartWindow.java` — ventana de visualización de gráficas con paginación.
- `src/main/java/org/example/visualization/` — estrategias de visualización (BarChartStrategy, PieChartStrategy, ScatterPlotStrategy).
- `src/main/java/org/example/util/Utils.java` — utilidades comunes (detectar datasets, parseos, descarga).
- `src/main/java/org/example/util/Paginator.java` — utilidad de paginación reutilizable.
- `data/` — carpeta donde el usuario debe colocar CSVs; aquí también se guardan las descargas realizadas desde URL.

Notas de arquitectura
---------------------
- Se sigue el patrón Strategy para las visualizaciones: cada tipo de gráfica implementa la interfaz `DataVisualizationStrategy` y recibe los datos procesados para renderizar el `JPanel` que contiene la gráfica.
- Separación UI/Logica: `DataViewer` construye la UI y delega la creación de la gráfica en `ChartWindow` y las estrategias de `visualization`.
- Operaciones de I/O (descarga) se hacen en un `SwingWorker` para no bloquear el Event Dispatch Thread.
- `Utils` centraliza utilidades reutilizables para evitar duplicación.

Problemas conocidos y recomendaciones
------------------------------------
- El proyecto puede mostrar advertencias de análisis estático (p. ej. usos "raw" de la API de JFreeChart). Se han silenciado donde era apropiado.
- Si al compilar con Maven encuentras errores, revisa que tu JDK y Maven estén en PATH y que el `pom.xml` tenga las dependencias necesarias (JFreeChart, etc.).
- Si la descarga falla por red, se mostrará un mensaje en la UI con el error. Intenta abrir la URL en el navegador para comprobar la accesibilidad.

Pruebas rápidas (URLs de ejemplo)
---------------------------------
Puedes probar la descarga con URLs públicas (raw) de GitHub u otros repositorios. Ejemplos:
- https://raw.githubusercontent.com/selva86/datasets/master/BostonHousing.csv
- https://raw.githubusercontent.com/cs109/2014_data/master/countries.csv

Mejoras propuestas
------------------
- Añadir barra de progreso para descargas grandes.
- Validación previa mediante petición HTTP para detectar códigos de error (4xx/5xx) antes de descargar.
- Añadir tests unitarios para `Utils` y `Paginator`.
- Añadir logging estructurado en lugar de `System.out`/`JOptionPane` para seguimiento en producción.

Contacto / Contribuciones
-------------------------
- Si colaboras en el proyecto: crea una rama, añade tests para tu cambio y abre un pull request describiendo la razón del cambio.

Gracias — si quieres, añado una sección de debugging avanzada o genero un informe de cambios (changelog) con los commits realizados.
