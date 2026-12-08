package com.mycompany.sistempenghitunghasilpenjualan;

import java.io.Serializable;

public class ProdukKatalog implements Serializable, DapatDilaporkan {
    private static final long serialVersionUID = 1L;

    private String kodeProduk;
    private String namaProduk;
    private String kategori;
    private double hargaModal;
    private double hargaJual;
    private int stok;

    public ProdukKatalog(
            String kodeProduk,
            String namaProduk,
            String kategori,
            double hargaModal,
            double hargaJual,
            int stok
    ) {
        this.kodeProduk = kodeProduk;
        this.namaProduk = namaProduk;
        this.kategori = kategori;
        this.hargaModal = hargaModal;
        this.hargaJual = hargaJual;
        this.stok = stok;
    }

    public String getKodeProduk() {
        return kodeProduk;
    }

    public String getNamaProduk() {
        return namaProduk;
    }

    public String getKategori() {
        return kategori;
    }

    public double getHargaModal() {
        return hargaModal;
    }

    public double getHargaJual() {
        return hargaJual;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        if (stok < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif.");
        }
        this.stok = stok;
    }

    @Override
    public String formatRingkasanLaporan() {
        return kodeProduk + " - " + namaProduk + " (" + kategori + ") | Jual: "
                + FormatHelper.rupiah(hargaJual) + " | Stok: " + stok;
    }

    @Override
    public String toString() {
        return namaProduk + " (" + FormatHelper.rupiah(hargaJual) + ")";
    }
}