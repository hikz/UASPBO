package com.toko.model;

/** Kredensial akun operator lokal untuk demonstrasi aplikasi. */
public final class AkunOperator {
    private final String namaPengguna;
    private final String kataSandi;

    public AkunOperator(String namaPengguna, String kataSandi) {
        this.namaPengguna = namaPengguna;
        this.kataSandi = kataSandi;
    }

    public boolean cocok(String namaPengguna, String kataSandi) {
        return this.namaPengguna.equals(namaPengguna) && this.kataSandi.equals(kataSandi);
    }
}
