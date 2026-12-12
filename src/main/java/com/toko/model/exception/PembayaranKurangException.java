package com.toko.model.exception;

/** Pembayaran tunai tidak mencapai total transaksi. */
public class PembayaranKurangException extends Exception {
    public PembayaranKurangException(String message) { super(message); }
}
