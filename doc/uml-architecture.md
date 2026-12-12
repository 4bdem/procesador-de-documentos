# Diagrama de clases UML — Adaptive Document Processor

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