package com.mycompany.sistempenghitunghasilpenjualan;

import java.time.LocalDate;

public class PenjualanSatuan extends ItemPenjualan implements DapatDihitungPajak {
    private static final long serialVersionUID = 1L;

    private double modalPerUnit;

    public PenjualanSatuan(
            String kodeTransaksi,
            String namaItem,
            LocalDate tanggal,
            double hargaSatuan,
            int jumlah,
            double diskonPersen,
            double modalPerUnit
    ) {
        super(kodeTransaksi, namaItem, tanggal, hargaSatuan, jumlah, diskonPersen);
        if (modalPerUnit < 0) {
            throw new IllegalArgumentException("Modal per unit tidak boleh negatif.");
        }
        this.modalPerUnit = modalPerUnit;
    }

    public double getModalPerUnit() {
        return modalPerUnit;
    }

    @Override
    public String getJenisPenjualan() {
        return "Satuan";
    }

    @Override
    public double hitungTotalBersih() {
        return hitungSubtotalKotor() - hitungNominalDiskon();
    }

    @Override
    public double hitungLabaBersih() {
        return hitungTotalBersih() - (modalPerUnit * getJumlah());
    }

    @Override
    public double hitungPajak(double tarifPersen) {
        if (tarifPersen < 0) {
            return 0.0;
        }
        return hitungTotalBersih() * (tarifPersen / 100.0);
    }
}