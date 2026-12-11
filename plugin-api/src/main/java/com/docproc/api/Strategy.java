package com.docproc.api;

public interface Strategy<I, O> {
    String id();
    O execute(I input);
}