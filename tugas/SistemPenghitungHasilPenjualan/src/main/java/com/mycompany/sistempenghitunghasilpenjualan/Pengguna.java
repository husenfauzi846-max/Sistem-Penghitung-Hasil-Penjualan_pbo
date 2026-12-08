package com.mycompany.sistempenghitunghasilpenjualan;

import java.io.Serializable;

public abstract class Pengguna implements Serializable, DapatDilaporkan {
    private static final long serialVersionUID = 1L;

    private String idPengguna;
    private String namaLengkap;
    private String username;

    public Pengguna(String idPengguna, String namaLengkap, String username) {
        if (idPengguna == null || idPengguna.isBlank()) {
            throw new IllegalArgumentException("ID pengguna tidak boleh kosong.");
        }
        if (namaLengkap == null || namaLengkap.isBlank()) {
            throw new IllegalArgumentException("Nama pengguna tidak boleh kosong.");
        }
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username tidak boleh kosong.");
        }
        this.idPengguna = idPengguna.trim();
        this.namaLengkap = namaLengkap.trim();
        this.username = username.trim();
    }

    public String getIdPengguna() {
        return idPengguna;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public String getUsername() {
        return username;
    }

    public abstract String getPeran();

    public abstract String getInfoSesi();

    @Override
    public String formatRingkasanLaporan() {
        return "[" + getPeran() + "] " + namaLengkap + " (" + username + ") - " + getInfoSesi();
    }

    @Override
    public String toString() {
        return namaLengkap + " (" + getPeran() + ")";
    }
}