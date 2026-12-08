package com.mycompany.sistempenghitunghasilpenjualan;

public class AdminToko extends Pengguna {
    private static final long serialVersionUID = 1L;

    private String divisi;

    public AdminToko(String idPengguna, String namaLengkap, String username, String divisi) {
        super(idPengguna, namaLengkap, username);
        this.divisi = (divisi == null || divisi.isBlank()) ? "Umum" : divisi.trim();
    }

    public String getDivisi() {
        return divisi;
    }

    public void setDivisi(String divisi) {
        if (divisi != null && !divisi.isBlank()) {
            this.divisi = divisi.trim();
        }
    }

    @Override
    public String getPeran() {
        return "Admin Toko";
    }

    @Override
    public String getInfoSesi() {
        return "Divisi: " + divisi;
    }
}