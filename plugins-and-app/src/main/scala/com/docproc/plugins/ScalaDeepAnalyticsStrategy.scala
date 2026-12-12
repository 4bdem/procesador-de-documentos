package com.docproc.plugins

import com.docproc.api.Strategy
import com.docproc.domain.{Document, ProcessingResult}

/**
 * @brief Estrategia implementada en Scala 3 para analisis profundo en documentos extensos.
 */

class ScalaDeepAnalyticsStrategy extends Strategy[Document, ProcessingResult]:

  override def id(): String = "ScalaDeepAnalytics"

  override def execute(doc: Document): ProcessingResult =
    val content = Option(doc.content()).getOrElse("")
    val topKeywords = content
      .toLowerCase
      .split("\\W+")
      .filter(_.length > 3)
      .groupBy(identity)
      .view.mapValues(_.length)
      .toSeq
      .sortBy(-_._2)
      .take(5)
      .map((word, count) => s"$word($count)")
      .mkString(", ")

    val summary = s"[ANALISIS PROFUNDO SCALA] Palabras clave: $topKeywords"
    ProcessingResult(doc.id(), id(), summary)