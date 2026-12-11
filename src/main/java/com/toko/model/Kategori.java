package com.toko.model;

import java.io.Serializable;

/** Kategori yang dapat dipilih pada form produk. */
public final class Kategori implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String nama;

    public Kategori(String id, String nama) {
        this.id = id;
        this.nama = nama;
    }

    public String getId() { return id; }
    public String getNama() { return nama; }

    @Override
    public String toString() { return nama; }
}
