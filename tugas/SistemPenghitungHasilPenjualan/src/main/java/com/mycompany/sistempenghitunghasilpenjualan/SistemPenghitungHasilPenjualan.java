package com.mycompany.sistempenghitunghasilpenjualan;

import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class SistemPenghitungHasilPenjualan extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws IOException {
        primaryStage = stage;
        primaryStage.setTitle("Sistem Penghitung Hasil Penjualan");
        tampilkanHalaman("LoginView.fxml");
        primaryStage.show();
    }

    public static void tampilkanHalaman(String namaAtauKunci) throws IOException {
        String namaFxml = mapKeNamaFxml(namaAtauKunci);
        String path = "/com/mycompany/sistempenghitunghasilpenjualan/" + namaFxml;
        FXMLLoader loader = new FXMLLoader(SistemPenghitungHasilPenjualan.class.getResource(path));
        Parent root = loader.load();

        DataRepository repo = DataRepository.getInstance();
        Object controller = loader.getController();

        if (controller instanceof DashboardController) {
            ((DashboardController) controller).setContext(repo, SistemPenghitungHasilPenjualan::navigasiAman);
        } else if (controller instanceof TransaksiFormController) {
            ((TransaksiFormController) controller).setContext(repo, SistemPenghitungHasilPenjualan::navigasiAman);
        } else if (controller instanceof LoginController) {
            ((LoginController) controller).setContext(repo, SistemPenghitungHasilPenjualan::navigasiAman);
        } else if (controller instanceof ProdukController) {
            ((ProdukController) controller).setContext(repo, SistemPenghitungHasilPenjualan::navigasiAman);
        } else if (controller instanceof PelangganController) {
            ((PelangganController) controller).setContext(repo, SistemPenghitungHasilPenjualan::navigasiAman);
        } else if (controller instanceof RiwayatTransaksiController) {
            ((RiwayatTransaksiController) controller).setContext(repo, SistemPenghitungHasilPenjualan::navigasiAman);
        } else if (controller instanceof KomisiPajakController) {
            ((KomisiPajakController) controller).setContext(repo, SistemPenghitungHasilPenjualan::navigasiAman);
        } else if (controller instanceof LaporanController) {
            ((LaporanController) controller).setContext(repo, SistemPenghitungHasilPenjualan::navigasiAman);
        }

        if (primaryStage.getScene() == null) {
            primaryStage.setScene(new Scene(root, 960, 640));
        } else {
            primaryStage.getScene().setRoot(root);
        }
    }

    private static void navigasiAman(String tujuan) {
        try {
            tampilkanHalaman(tujuan);
        } catch (IOException ex) {
            DialogHelper.peringatan("Navigasi Gagal", "Tidak dapat membuka halaman (" + tujuan + "): " + ex.getMessage());
        }
    }

    private static String mapKeNamaFxml(String input) {
        if (input == null || input.isBlank()) {
            return "DashboardView.fxml";
        }
        if (input.endsWith(".fxml")) {
            return input;
        }
        switch (input.trim().toUpperCase()) {
            case "DASHBOARD":
            case "DASHBOARD_VIEW":
                return "DashboardView.fxml";
            case "LOGIN":
            case "LOGIN_VIEW":
                return "LoginView.fxml";
            case "TRANSAKSI":
            case "TRANSAKSI_FORM":
            case "TRANSAKSI_VIEW":
                return "TransaksiFormView.fxml";
            case "PRODUK":
            case "PRODUK_VIEW":
            case "KATALOG_PRODUK":
                return "ProdukView.fxml";
            case "PELANGGAN":
            case "PELANGGAN_VIEW":
            case "DATA_PELANGGAN":
                return "PelangganView.fxml";
            case "RIWAYAT":
            case "RIWAYAT_TRANSAKSI":
            case "RIWAYAT_VIEW":
                return "RiwayatTransaksiView.fxml";
            case "KOMISI":
            case "PAJAK":
            case "KOMISI_PAJAK":
            case "KOMISI_PAJAK_VIEW":
                return "KomisiPajakView.fxml";
            case "LAPORAN":
            case "LAPORAN_VIEW":
                return "LaporanView.fxml";
            default:
                return input;
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}