package com.docproc.domain;

public record DocumentMetrics(int characterCount, int wordCount, double estimatedLoad) {
}