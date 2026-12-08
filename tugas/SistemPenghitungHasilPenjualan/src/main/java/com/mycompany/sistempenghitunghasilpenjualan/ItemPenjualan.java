package com.mycompany.sistempenghitunghasilpenjualan;

import java.io.Serializable;
import java.time.LocalDate;

public abstract class ItemPenjualan implements Serializable, DapatDilaporkan {
    private static final long serialVersionUID = 1L;

    private String kodeTransaksi;
    private String namaItem;
    private LocalDate tanggal;
    private double hargaSatuan;
    private int jumlah;
    private double diskonPersen;

    public ItemPenjualan(
            String kodeTransaksi,
            String namaItem,
            LocalDate tanggal,
            double hargaSatuan,
            int jumlah,
            double diskonPersen
    ) {
        if (kodeTransaksi == null || kodeTransaksi.isBlank()) {
            throw new IllegalArgumentException("Kode transaksi tidak boleh kosong.");
        }
        if (namaItem == null || namaItem.isBlank()) {
            throw new IllegalArgumentException("Nama item tidak boleh kosong.");
        }
        if (hargaSatuan < 0) {
            throw new IllegalArgumentException("Harga satuan tidak boleh negatif.");
        }
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0.");
        }
        if (diskonPersen < 0 || diskonPersen > 100) {
            throw new IllegalArgumentException("Diskon harus berada di antara 0% sampai 100%.");
        }

        this.kodeTransaksi = kodeTransaksi.trim();
        this.namaItem = namaItem.trim();
        this.tanggal = (tanggal == null) ? LocalDate.now() : tanggal;
        this.hargaSatuan = hargaSatuan;
        this.jumlah = jumlah;
        this.diskonPersen = diskonPersen;
    }

    public String getKodeTransaksi() {
        return kodeTransaksi;
    }

    public String getNamaItem() {
        return namaItem;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public double getHargaSatuan() {
        return hargaSatuan;
    }

    public int getJumlah() {
        return jumlah;
    }

    public double getDiskonPersen() {
        return diskonPersen;
    }

    public double hitungSubtotalKotor() {
        return hargaSatuan * jumlah;
    }

    public double hitungNominalDiskon() {
        return hitungSubtotalKotor() * (diskonPersen / 100.0);
    }

    public abstract String getJenisPenjualan();

    public abstract double hitungTotalBersih();

    public abstract double hitungLabaBersih();

    @Override
    public String formatRingkasanLaporan() {
        return kodeTransaksi + " | " + namaItem + " (" + getJenisPenjualan() + ") | Bersih: "
                + FormatHelper.rupiah(hitungTotalBersih()) + " | Laba: " + FormatHelper.rupiah(hitungLabaBersih());
    }
}