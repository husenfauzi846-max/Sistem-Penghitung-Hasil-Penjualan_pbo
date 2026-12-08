package com.mycompany.sistempenghitunghasilpenjualan;

import java.time.LocalDate;
import java.util.function.Consumer;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class TransaksiFormController {

    @FXML private TextField txtKode;
    @FXML private ComboBox<String> cmbJenis;
    @FXML private TextField txtNamaItem;
    @FXML private DatePicker dpTanggal;
    @FXML private TextField txtHargaSatuan;
    @FXML private TextField txtJumlah;
    @FXML private TextField txtDiskon;
    @FXML private Label lblBiayaTambahan;
    @FXML private TextField txtBiayaTambahan;
    @FXML private Label lblEkstra;
    @FXML private TextField txtEkstra;
    @FXML private TextField txtTarifPajak;

    @FXML private Label lblPreviewBersih;
    @FXML private Label lblPreviewPajak;
    @FXML private Label lblPreviewLaba;

    private DataRepository repository;
    private Consumer<String> navigasiHandler;

    public void setContext(DataRepository repository, Consumer<String> navigasiHandler) {
        this.repository = repository;
        this.navigasiHandler = navigasiHandler;
    }

    @FXML
    public void initialize() {
        cmbJenis.setItems(FXCollections.observableArrayList("Satuan", "Grosir", "Jasa"));
        cmbJenis.getSelectionModel().selectFirst();
        dpTanggal.setValue(LocalDate.now());
        cmbJenis.setOnAction(e -> sesuaikanLabelJenis());
        sesuaikanLabelJenis();
    }

    private void sesuaikanLabelJenis() {
        String jenis = cmbJenis.getValue();
        if ("Grosir".equals(jenis)) {
            lblBiayaTambahan.setText("Modal / Unit (Rp)");
            lblEkstra.setVisible(true);
            txtEkstra.setVisible(true);
            lblEkstra.setText("Bonus Grosir (%)");
        } else if ("Jasa".equals(jenis)) {
            lblBiayaTambahan.setText("Biaya Operasional (Rp)");
            lblEkstra.setVisible(false);
            txtEkstra.setVisible(false);
            txtEkstra.setText("0");
        } else {
            lblBiayaTambahan.setText("Modal / Unit (Rp)");
            lblEkstra.setVisible(false);
            txtEkstra.setVisible(false);
            txtEkstra.setText("0");
        }
    }

    private ItemPenjualan bangunObjekPenjualan() {
        String kode = txtKode.getText();
        String jenis = cmbJenis.getValue();
        String nama = txtNamaItem.getText();
        LocalDate tanggal = dpTanggal.getValue();

        double harga = Double.parseDouble(txtHargaSatuan.getText().trim());
        int jumlah = Integer.parseInt(txtJumlah.getText().trim());
        double diskon = Double.parseDouble(txtDiskon.getText().trim());
        double biaya = Double.parseDouble(txtBiayaTambahan.getText().trim());
        double ekstra = Double.parseDouble(txtEkstra.getText().trim());

        if ("Grosir".equals(jenis)) {
            return new PenjualanGrosir(kode, nama, tanggal, harga, jumlah, diskon, biaya, ekstra);
        } else if ("Jasa".equals(jenis)) {
            return new PenjualanJasa(kode, nama, tanggal, harga, jumlah, diskon, biaya);
        } else {
            return new PenjualanSatuan(kode, nama, tanggal, harga, jumlah, diskon, biaya);
        }
    }

    @FXML
    private void hitungPreview() {
        try {
            ItemPenjualan item = bangunObjekPenjualan();
            double tarifPajak = Double.parseDouble(txtTarifPajak.getText().trim());
            double pajak = (item instanceof DapatDihitungPajak)
                    ? ((DapatDihitungPajak) item).hitungPajak(tarifPajak)
                    : 0.0;

            lblPreviewBersih.setText("Total Bersih: " + formatRupiah(item.hitungTotalBersih()));
            lblPreviewPajak.setText("Estimasi Pajak: " + formatRupiah(pajak));
            lblPreviewLaba.setText("Estimasi Laba Bersih: " + formatRupiah(item.hitungLabaBersih()));
        } catch (NumberFormatException ex) {
            tampilkanPeringatan("Pastikan field angka (harga, jumlah, diskon, modal/biaya, pajak) terisi angka valid.");
        } catch (IllegalArgumentException ex) {
            tampilkanPeringatan(ex.getMessage());
        }
    }

    @FXML
    private void simpanTransaksi() {
        try {
            ItemPenjualan item = bangunObjekPenjualan();
            if (repository != null) {
                repository.tambahPenjualan(item);
            }
            hitungPreview();
            tampilkanInfo("Transaksi " + item.getKodeTransaksi() + " berhasil disimpan.");
            bersihkanForm();
        } catch (NumberFormatException ex) {
            tampilkanPeringatan("Pastikan field angka terisi dengan format yang benar.");
        } catch (IllegalArgumentException ex) {
            tampilkanPeringatan(ex.getMessage());
        }
    }

    private void bersihkanForm() {
        txtKode.clear();
        txtNamaItem.clear();
        txtHargaSatuan.clear();
        txtJumlah.clear();
        txtDiskon.setText("0");
        txtBiayaTambahan.setText("0");
        txtEkstra.setText("0");
    }

    @FXML
    private void kembaliKeDashboard() {
        if (navigasiHandler != null) {
            navigasiHandler.accept("DASHBOARD");
        }
    }

    private void tampilkanPeringatan(String pesan) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Peringatan Input");
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }

    private void tampilkanInfo(String pesan) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Informasi");
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }

    private String formatRupiah(double nilai) {
        return String.format("Rp %,.0f", nilai);
    }
}