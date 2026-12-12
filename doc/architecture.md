# Arquitectura del sistema — Adaptive Document Processor

## Visión general

El proyecto está organizado como un reactor Maven multi-módulo sobre **Java 21** y **Scala 3.3.4**, con pruebas unitarias en **JUnit 5** y persistencia relacional en **SQL Server** mediante **JDBC**.

## Módulos del proyecto

1. **`plugin-api`**: define el contrato genérico `Strategy<I, O>` (`id()`, `process(I)`) y la clase base abstracta `AbstractDocumentStrategy` para estrategias en Java.
2. **`domain`**: concentra los modelos inmutables del dominio: `Document` (`id`, `title`, `content`), `DocumentMetrics` (`wordCount`, `estimatedLoad`) y `ProcessingResult` (`documentId`, `strategyId`, `summary`).
3. **`adaptive-core`**: implementa `DocumentAnalyzer` (cálculo de métricas) y `AdaptiveProcessor` (evaluación de reglas con `Stream` y lambdas para elegir la estrategia adecuada).
4. **`plugins-and-app`**: reúne:
   - Estrategias concretas: `FastSummaryStrategy` (Java), `KeywordExtractStrategy` (Java) y `ScalaDeepAnalyticsStrategy` (Scala 3).
   - Cargador dinámico: `PluginRegistryLoader` (descubrimiento, validación e instanciación mediante **Reflection**).
   - Repositorio relacional: `SqlServerResultRepository` (lectura de `DB_URL`, `DB_USER`, `DB_PASSWORD`, creación de tabla `processing_results` y operaciones CRUD con **JDBC**).
   - Punto de entrada: `MainApp` (ejecución de escenarios corto, mediano y extenso).

## Flujo de ejecución

1. `PluginRegistryLoader` descubre, valida y construye las estrategias disponibles en tiempo de ejecución vía Reflection.
2. `MainApp` recibe un `Document` y `AdaptiveProcessor` solicita a `DocumentAnalyzer` sus `DocumentMetrics` (`wordCount` y `estimatedLoad`).
3. Las reglas basadas en `Stream` y lambdas seleccionan `FastSummary`, `KeywordExtract` o `ScalaDeepAnalytics`.
4. Se genera el `ProcessingResult` y, si las variables de entorno de SQL Server están configuradas, `SqlServerResultRepository` inicializa el esquema y persiste o consulta el resultado.

## Diagrama de clases

Revisa el diagrama UML en [`docs/uml-architecture.md`](uml-architecture.md) o en la sección correspondiente del [`README.md`](../README.md).