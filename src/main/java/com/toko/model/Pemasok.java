package com.toko.model;

import java.io.Serializable;

/** Pemasok yang dapat dipilih pada form produk. */
public final class Pemasok implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String nama;
    private final String kontak;

    public Pemasok(String id, String nama) {
        this(id, nama, "");
    }

    public Pemasok(String id, String nama, String kontak) {
        this.id = id;
        this.nama = nama;
        this.kontak = kontak;
    }

    public String getId() { return id; }
    public String getNama() { return nama; }
    public String getKontak() { return kontak == null ? "" : kontak; }

    @Override
    public String toString() { return nama; }
}
