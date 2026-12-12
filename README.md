# Adaptive Document Processor

Sistema multi-módulo en **Java 21** y **Scala 3.3.4** gestionado con **Maven** y probado con **JUnit 5** que analiza documentos, selecciona dinámicamente una estrategia de procesamiento según métricas calculadas, carga plugins mediante **Reflection** y persiste resultados en **SQL Server** vía **JDBC**.

## Arquitectura multi-módulo

- **`plugin-api`**: define la interfaz genérica `Strategy<I, O>` y la clase abstracta `AbstractDocumentStrategy`.
- **`domain`**: contiene los modelos de datos `Document`, `DocumentMetrics` (`wordCount`, `estimatedLoad`) y `ProcessingResult`.
- **`adaptive-core`**: implementa `DocumentAnalyzer` y `AdaptiveProcessor`, evaluando reglas con `Stream` y lambdas sobre las métricas de cada documento.
- **`plugins-and-app`**: reúne las estrategias (`FastSummaryStrategy` y `KeywordExtractStrategy` en Java, y `ScalaDeepAnalyticsStrategy` en Scala), `PluginRegistryLoader` (carga por Reflection), `SqlServerResultRepository` (persistencia JDBC) y `MainApp`.

## Diagrama de clases UML

```mermaid
classDiagram
    class Strategy~I, O~ {
        <<interface>>
        +id() String
        +process(input I) O
    }
    class AbstractDocumentStrategy {
        <<abstract>>
        +id() String
        +process(doc Document) ProcessingResult
    }
    class Document {
        +id() String
        +title() String
        +content() String
    }
    class DocumentMetrics {
        +wordCount() int
        +estimatedLoad() double
    }
    class ProcessingResult {
        +documentId() String
        +strategyId() String
        +summary() String
    }
    class DocumentAnalyzer {
        +analyze(doc Document) DocumentMetrics
    }
    class AdaptiveProcessor {
        +process(doc Document) ProcessingResult
    }
    class FastSummaryStrategy {
        +id() String
        +process(doc Document) ProcessingResult
    }
    class KeywordExtractStrategy {
        +id() String
        +process(doc Document) ProcessingResult
    }
    class ScalaDeepAnalyticsStrategy {
        +id() String
        +process(doc Document) ProcessingResult
    }
    class PluginRegistryLoader {
        +loadPlugins() List~Strategy~
    }
    class SqlServerResultRepository {
        +isConfigured() boolean
        +initSchema() void
        +save(doc Document, result ProcessingResult) void
        +findByDocumentId(documentId String) Optional~ProcessingResult~
        +findAll() List~ProcessingResult~
        +updateSummary(documentId String, newSummary String) int
        +deleteByDocumentId(documentId String) int
    }
    class MainApp {
        +main(args String[]) void
    }

    Strategy <|.. AbstractDocumentStrategy
    AbstractDocumentStrategy <|-- FastSummaryStrategy
    AbstractDocumentStrategy <|-- KeywordExtractStrategy
    Strategy <|.. ScalaDeepAnalyticsStrategy
    AdaptiveProcessor --> DocumentAnalyzer
    AdaptiveProcessor --> Strategy
    DocumentAnalyzer --> DocumentMetrics
    PluginRegistryLoader ..> Strategy : loads via Reflection
    MainApp --> PluginRegistryLoader
    MainApp --> AdaptiveProcessor
    MainApp --> DocumentAnalyzer
    MainApp --> SqlServerResultRepository
    SqlServerResultRepository --> Document
    SqlServerResultRepository --> ProcessingResult
```

## Selección adaptativa y escenarios

`MainApp` evalúa tres escenarios representativos a través de `AdaptiveProcessor`:

1. **Documento corto (`FastSummary`)**: textos breves de baja carga estimada.
2. **Documento mediano (`KeywordExtract`)**: textos de longitud intermedia orientados a extracción de palabras clave.
3. **Documento extenso (`ScalaDeepAnalytics`)**: textos amplios o de mayor carga delegados a la estrategia implementada en Scala 3.

## Carga dinámica de plugins por Reflection

`PluginRegistryLoader` descubre las clases candidatas en `com.docproc.plugins`, valida que no sean abstractas ni interfaces, que implementen `Strategy` y que cuenten con constructor accesible sin argumentos, instanciándolas automáticamente en tiempo de ejecución.

## Persistencia en SQL Server (variables de entorno)

`SqlServerResultRepository` lee los parámetros de conexión desde las variables de entorno del sistema:

- `DB_URL`: cadena de conexión JDBC hacia SQL Server.
- `DB_USER`: usuario de SQL Server.
- `DB_PASSWORD`: contraseña de SQL Server.

Inicializa la tabla `processing_results` si no existe y soporta las cuatro operaciones CRUD (`save`, `findByDocumentId` / `findAll`, `updateSummary` y `deleteByDocumentId`).

## Compilación y verificación

Desde la carpeta raíz del proyecto:

```bash
mvn clean verify
```

Para compilar e instalar los artefactos de todos los módulos en el repositorio local de Maven:

```bash
mvn clean install
```

## Documentación adicional

- Diagrama de clases UML dedicado: [`doc/uml-architecture.md`](doc/uml-architecture.md)
- Demostración interactiva: https://4bdem.github.io/procesador-de-documentos/demo-adaptacion.html