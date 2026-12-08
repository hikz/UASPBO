package com.toko.model.exception;

/** TODO: exception ketika uang pembayaran kurang. */
public class PembayaranKurangException extends Exception {
    public PembayaranKurangException(String message) { super(message); }
}
