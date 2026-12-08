package com.mycompany.sistempenghitunghasilpenjualan;

import java.io.Serializable;

public class Pelanggan implements Serializable, DapatDilaporkan {
    private static final long serialVersionUID = 1L;

    private String idPelanggan;
    private String namaPelanggan;
    private String noTelepon;
    private String levelMember;
    private double totalBelanja;

    public Pelanggan(
            String idPelanggan,
            String namaPelanggan,
            String noTelepon,
            String levelMember,
            double totalBelanja
    ) {
        this.idPelanggan = idPelanggan;
        this.namaPelanggan = namaPelanggan;
        this.noTelepon = noTelepon;
        this.levelMember = levelMember;
        this.totalBelanja = totalBelanja;
    }

    public String getIdPelanggan() {
        return idPelanggan;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public String getNoTelepon() {
        return noTelepon;
    }

    public String getLevelMember() {
        return levelMember;
    }

    public double getTotalBelanja() {
        return totalBelanja;
    }

    public void tambahTotalBelanja(double nominal) {
        if (nominal > 0) {
            this.totalBelanja += nominal;
        }
    }

    @Override
    public String formatRingkasanLaporan() {
        return idPelanggan + " - " + namaPelanggan + " [" + levelMember + "] | Total Belanja: "
                + FormatHelper.rupiah(totalBelanja);
    }

    @Override
    public String toString() {
        return namaPelanggan + " (" + levelMember + ")";
    }
}