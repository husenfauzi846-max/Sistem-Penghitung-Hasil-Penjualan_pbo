package com.mycompany.sistempenghitunghasilpenjualan;

import java.time.LocalDate;

public class PenjualanGrosir extends ItemPenjualan implements DapatDihitungPajak {
    private static final long serialVersionUID = 1L;

    private double modalPerUnit;
    private double bonusPotonganPersen;

    public PenjualanGrosir(
            String kodeTransaksi,
            String namaItem,
            LocalDate tanggal,
            double hargaSatuan,
            int jumlah,
            double diskonPersen,
            double modalPerUnit,
            double bonusPotonganPersen
    ) {
        super(kodeTransaksi, namaItem, tanggal, hargaSatuan, jumlah, diskonPersen);
        if (modalPerUnit < 0) {
            throw new IllegalArgumentException("Modal per unit tidak boleh negatif.");
        }
        if (bonusPotonganPersen < 0 || bonusPotonganPersen > 100) {
            throw new IllegalArgumentException("Bonus potongan grosir harus 0% sampai 100%.");
        }
        this.modalPerUnit = modalPerUnit;
        this.bonusPotonganPersen = bonusPotonganPersen;
    }

    public double getModalPerUnit() {
        return modalPerUnit;
    }

    public double getBonusPotonganPersen() {
        return bonusPotonganPersen;
    }

    @Override
    public String getJenisPenjualan() {
        return "Grosir";
    }

    @Override
    public double hitungTotalBersih() {
        double setelahDiskonAwal = hitungSubtotalKotor() - hitungNominalDiskon();
        return setelahDiskonAwal * (1.0 - (bonusPotonganPersen / 100.0));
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