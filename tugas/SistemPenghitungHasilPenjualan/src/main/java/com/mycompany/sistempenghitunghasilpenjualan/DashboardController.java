package com.mycompany.sistempenghitunghasilpenjualan;

import java.util.function.Consumer;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

public class DashboardController {

    @FXML private Label lblInfoSesi;
    @FXML private Label lblTotalOmzet;
    @FXML private Label lblTotalLaba;
    @FXML private Label lblJumlahTransaksi;

    @FXML private TableView<ItemPenjualan> tblRingkasan;
    @FXML private TableColumn<ItemPenjualan, String> colKode;
    @FXML private TableColumn<ItemPenjualan, String> colNama;
    @FXML private TableColumn<ItemPenjualan, String> colJenis;
    @FXML private TableColumn<ItemPenjualan, String> colJumlah;
    @FXML private TableColumn<ItemPenjualan, String> colBersih;
    @FXML private TableColumn<ItemPenjualan, String> colLaba;

    private DataRepository repository;
    private Consumer<String> navigasiHandler;

    public void setContext(DataRepository repository, Consumer<String> navigasiHandler) {
        this.repository = repository;
        this.navigasiHandler = navigasiHandler;
        muatUlangDashboard();
    }

    @FXML
    public void initialize() {
        colKode.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getKodeTransaksi()));
        colNama.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNamaItem()));
        colJenis.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getJenisPenjualan()));
        colJumlah.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getJumlah())));
        colBersih.setCellValueFactory(data -> new SimpleStringProperty(formatRupiah(data.getValue().hitungTotalBersih())));
        colLaba.setCellValueFactory(data -> new SimpleStringProperty(formatRupiah(data.getValue().hitungLabaBersih())));
    }

    @FXML
    public void muatUlangDashboard() {
        if (repository == null) {
            return;
        }
        Pengguna aktif = repository.getPenggunaAktif();
        String infoSesi = (aktif != null) ? aktif.formatRingkasanLaporan() : "Tidak ada sesi aktif";
        lblInfoSesi.setText("Pengguna: " + infoSesi);

        lblTotalOmzet.setText(formatRupiah(repository.hitungTotalOmzetBersih()));
        lblTotalLaba.setText(formatRupiah(repository.hitungTotalLabaBersih()));
        lblJumlahTransaksi.setText(String.valueOf(repository.getDaftarPenjualan().size()));

        tblRingkasan.setItems(FXCollections.observableArrayList(repository.getDaftarPenjualan()));
    }

    @FXML
    private void bukaFormTransaksi() {
        if (navigasiHandler != null) {
            navigasiHandler.accept("TRANSAKSI_FORM");
        }
    }

    @FXML
    private void bukaLogin() {
        if (navigasiHandler != null) {
            navigasiHandler.accept("LOGIN");
        }
    }

    @FXML
    private void bukaProduk() {
        if (navigasiHandler != null) {
            navigasiHandler.accept("PRODUK");
        }
    }

    @FXML
    private void bukaPelanggan() {
        if (navigasiHandler != null) {
            navigasiHandler.accept("PELANGGAN");
        }
    }

    @FXML
    private void bukaRiwayat() {
        if (navigasiHandler != null) {
            navigasiHandler.accept("RIWAYAT");
        }
    }

    @FXML
    private void bukaKomisiPajak() {
        if (navigasiHandler != null) {
            navigasiHandler.accept("KOMISI_PAJAK");
        }
    }

    @FXML
    private void bukaLaporan() {
        if (navigasiHandler != null) {
            navigasiHandler.accept("LAPORAN");
        }
    }

    private String formatRupiah(double nilai) {
        return String.format("Rp %,.0f", nilai);
    }
}