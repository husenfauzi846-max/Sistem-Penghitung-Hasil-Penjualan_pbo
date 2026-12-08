package com.mycompany.sistempenghitunghasilpenjualan;

import java.time.LocalDate;

public class PenjualanJasa extends ItemPenjualan implements DapatDihitungPajak {
    private static final long serialVersionUID = 1L;

    private double biayaOperasional;

    public PenjualanJasa(
            String kodeTransaksi,
            String namaItem,
            LocalDate tanggal,
            double hargaSatuan,
            int jumlah,
            double diskonPersen,
            double biayaOperasional
    ) {
        super(kodeTransaksi, namaItem, tanggal, hargaSatuan, jumlah, diskonPersen);
        if (biayaOperasional < 0) {
            throw new IllegalArgumentException("Biaya operasional tidak boleh negatif.");
        }
        this.biayaOperasional = biayaOperasional;
    }

    public double getBiayaOperasional() {
        return biayaOperasional;
    }

    @Override
    public String getJenisPenjualan() {
        return "Jasa";
    }

    @Override
    public double hitungTotalBersih() {
        return hitungSubtotalKotor() - hitungNominalDiskon();
    }

    @Override
    public double hitungLabaBersih() {
        return hitungTotalBersih() - biayaOperasional;
    }

    @Override
    public double hitungPajak(double tarifPersen) {
        if (tarifPersen < 0) {
            return 0.0;
        }
        return hitungTotalBersih() * (tarifPersen / 100.0);
    }
}