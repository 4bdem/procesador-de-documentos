package com.docproc.domain;

public record Document(String id, String title, String content) {
    public int length() {
        return content == null ? 0 : content.length();
    }
}