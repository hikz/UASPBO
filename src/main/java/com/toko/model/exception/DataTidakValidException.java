package com.toko.model.exception;

/** TODO: exception untuk data atau aturan bisnis yang tidak valid. */
public class DataTidakValidException extends Exception {
    public DataTidakValidException(String message) { super(message); }
}
