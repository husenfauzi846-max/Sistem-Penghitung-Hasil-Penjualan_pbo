package com.mycompany.sistempenghitunghasilpenjualan;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DataRepository {
    private static DataRepository instance;

    private final List<ItemPenjualan> daftarPenjualan = new ArrayList<>();
    private final List<ProdukKatalog> daftarProduk = new ArrayList<>();
    private final List<Pelanggan> daftarPelanggan = new ArrayList<>();
    private final List<Pengguna> daftarPengguna = new ArrayList<>();
    private Pengguna penggunaAktif;

    private DataRepository() {
        seedAwal();
    }

    public static DataRepository getInstance() {
        if (instance == null) {
            instance = new DataRepository();
        }
        return instance;
    }

    private void seedAwal() {
        AdminToko admin = new AdminToko("USR-01", "Admin Utama", "admin", "Operasional");
        Kasir kasir = new Kasir("USR-02", "Kasir Shift Pagi", "kasir1", "Pagi");
        daftarPengguna.add(admin);
        daftarPengguna.add(kasir);
        penggunaAktif = admin;

        daftarProduk.add(new ProdukKatalog("PRD-01", "Kopi Susu Literan", "Minuman", 42000, 65000, 25));
        daftarProduk.add(new ProdukKatalog("PRD-02", "Kertas HVS A4 Rim", "ATK", 36000, 45000, 100));
        daftarProduk.add(new ProdukKatalog("JSA-01", "Jasa Instalasi & Setup", "Layanan", 35000, 150000, 999));

        daftarPelanggan.add(new Pelanggan("PLG-01", "Budi Santoso", "081234567890", "Silver", 1250000));
        daftarPelanggan.add(new Pelanggan("PLG-02", "Sari Wulandari", "081298765432", "Regular", 350000));

        daftarPenjualan.add(new PenjualanSatuan("TRX-001", "Kopi Susu Literan", LocalDate.now(), 65000, 3, 5, 42000));
        daftarPenjualan.add(new PenjualanGrosir("TRX-002", "Kertas HVS A4 Rim", LocalDate.now(), 45000, 20, 5, 36000, 5));
        daftarPenjualan.add(new PenjualanJasa("TRX-003", "Jasa Instalasi & Setup", LocalDate.now(), 150000, 1, 0, 35000));
    }

    public void tambahPenjualan(ItemPenjualan item) {
        if (item == null) {
            throw new IllegalArgumentException("Item penjualan tidak boleh null.");
        }
        daftarPenjualan.add(item);
    }

    public List<ItemPenjualan> getDaftarPenjualan() { return daftarPenjualan; }
    public List<ProdukKatalog> getDaftarProduk() { return daftarProduk; }
    public List<Pelanggan> getDaftarPelanggan() { return daftarPelanggan; }
    public List<Pengguna> getDaftarPengguna() { return daftarPengguna; }

    public Pengguna getPenggunaAktif() { return penggunaAktif; }
    public void setPenggunaAktif(Pengguna penggunaAktif) { this.penggunaAktif = penggunaAktif; }

    public double hitungTotalOmzetBersih() {
        double total = 0;
        for (ItemPenjualan item : daftarPenjualan) {
            total += item.hitungTotalBersih();
        }
        return total;
    }

    public double hitungTotalLabaBersih() {
        double total = 0;
        for (ItemPenjualan item : daftarPenjualan) {
            total += item.hitungLabaBersih();
        }
        return total;
    }
}