package com.toko.model;

import java.math.BigInteger;
import java.util.List;

/** Total penjualan untuk satu periode. */
public record LaporanPenjualan(int jumlahTransaksi, BigInteger pendapatan, long unitTerjual) {
    static LaporanPenjualan dari(List<Penjualan> transaksi) {
        BigInteger pendapatan = BigInteger.ZERO;
        long unitTerjual = 0;
        for (Penjualan penjualan : transaksi) {
            pendapatan = pendapatan.add(BigInteger.valueOf(penjualan.getTotal()));
            unitTerjual += penjualan.getJumlahUnit();
        }
        return new LaporanPenjualan(transaksi.size(), pendapatan, unitTerjual);
    }
}
