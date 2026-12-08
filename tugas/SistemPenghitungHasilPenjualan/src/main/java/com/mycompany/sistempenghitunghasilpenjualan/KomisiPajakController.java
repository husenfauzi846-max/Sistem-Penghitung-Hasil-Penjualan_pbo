package com.mycompany.sistempenghitunghasilpenjualan;

import java.util.function.Consumer;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class KomisiPajakController {

    @FXML private TextField txtNominal;
    @FXML private ComboBox<String> cmbLevelMember;
    @FXML private TextField txtDiskonTambahan;
    @FXML private TextField txtTarifKomisi;
    @FXML private TextField txtTarifPpn;
    @FXML private TextField txtBiayaLayanan;
    @FXML private TextArea txtHasilSimulasi;

    private DataRepository repository;
    private Consumer<String> navigasiHandler;

    public void setContext(DataRepository repository, Consumer<String> navigasiHandler) {
        this.repository = repository;
        this.navigasiHandler = navigasiHandler;
        if (repository != null && (txtNominal.getText() == null || txtNominal.getText().isBlank())) {
            double omzet = repository.hitungTotalOmzetBersih();
            if (omzet > 0) {
                txtNominal.setText(String.valueOf((long) omzet));
            }
        }
    }

    @FXML
    public void initialize() {
        cmbLevelMember.setItems(FXCollections.observableArrayList(
                "Reguler (0%)",
                "Silver (5%)",
                "Gold (10%)",
                "Reseller (15%)"
        ));
        cmbLevelMember.getSelectionModel().selectFirst();
        txtHasilSimulasi.setText("Masukkan nominal dan parameter lalu klik \"Hitung Simulasi\".");
    }

    private double potonganPersenMember() {
        String pilihan = cmbLevelMember.getValue();
        if (pilihan == null) {
            return 0.0;
        }
        if (pilihan.contains("5%")) {
            return 5.0;
        }
        if (pilihan.contains("10%")) {
            return 10.0;
        }
        if (pilihan.contains("15%")) {
            return 15.0;
        }
        return 0.0;
    }

    @FXML
    private void hitungSimulasi() {
        try {
            double nominalAwal = Double.parseDouble(txtNominal.getText().trim());
            double diskonTambahanPersen = Double.parseDouble(txtDiskonTambahan.getText().trim());
            double tarifKomisiPersen = Double.parseDouble(txtTarifKomisi.getText().trim());
            double tarifPpnPersen = Double.parseDouble(txtTarifPpn.getText().trim());
            double biayaLayanan = Double.parseDouble(txtBiayaLayanan.getText().trim());

            if (nominalAwal < 0 || biayaLayanan < 0) {
                throw new IllegalArgumentException("Nominal transaksi dan biaya layanan tidak boleh negatif.");
            }
            if (diskonTambahanPersen < 0 || diskonTambahanPersen > 100
                    || tarifKomisiPersen < 0 || tarifKomisiPersen > 100
                    || tarifPpnPersen < 0 || tarifPpnPersen > 100) {
                throw new IllegalArgumentException("Persentase diskon, komisi, dan PPN harus antara 0% sampai 100%.");
            }

            double diskonMemberPersen = potonganPersenMember();
            double totalDiskonPersen = Math.min(100.0, diskonMemberPersen + diskonTambahanPersen);

            double nominalPotongan = nominalAwal * (totalDiskonPersen / 100.0);
            double setelahDiskon = nominalAwal - nominalPotongan;
            double nominalPpn = setelahDiskon * (tarifPpnPersen / 100.0);
            double grandTotal = setelahDiskon + nominalPpn + biayaLayanan;
            double nominalKomisi = setelahDiskon * (tarifKomisiPersen / 100.0);

            String ringkasan = "=== HASIL SIMULASI KOMISI, DISKON & PAJAK ===\n"
                    + "Nominal Awal           : " + FormatHelper.rupiah(nominalAwal) + "\n"
                    + "Member / Promo         : " + cmbLevelMember.getValue() + "\n"
                    + "Total Diskon Efektif   : " + String.format("%.1f%%", totalDiskonPersen)
                    + " (" + FormatHelper.rupiah(nominalPotongan) + ")\n"
                    + "Subtotal Setelah Diskon: " + FormatHelper.rupiah(setelahDiskon) + "\n"
                    + "PPN (" + String.format("%.1f%%", tarifPpnPersen) + ")           : " + FormatHelper.rupiah(nominalPpn) + "\n"
                    + "Biaya Layanan          : " + FormatHelper.rupiah(biayaLayanan) + "\n"
                    + "Total Tagihan Akhir     : " + FormatHelper.rupiah(grandTotal) + "\n"
                    + "Komisi Sales/Kasir (" + String.format("%.1f%%", tarifKomisiPersen) + "): " + FormatHelper.rupiah(nominalKomisi);

            txtHasilSimulasi.setText(ringkasan);
        } catch (NumberFormatException ex) {
            DialogHelper.peringatan("Input Tidak Valid", "Pastikan semua kolom angka diisi dengan format angka yang benar.");
        } catch (IllegalArgumentException ex) {
            DialogHelper.peringatan("Validasi Simulasi", ex.getMessage());
        }
    }

    @FXML
    private void muatOmzetDariRepository() {
        if (repository == null) {
            return;
        }
        double omzet = repository.hitungTotalOmzetBersih();
        txtNominal.setText(String.valueOf((long) omzet));
        hitungSimulasi();
    }

    @FXML
    private void bersihkanForm() {
        txtNominal.clear();
        cmbLevelMember.getSelectionModel().selectFirst();
        txtDiskonTambahan.setText("0");
        txtTarifKomisi.setText("3");
        txtTarifPpn.setText("11");
        txtBiayaLayanan.setText("0");
        txtHasilSimulasi.clear();
    }

    @FXML
    private void kembaliKeDashboard() {
        if (navigasiHandler != null) {
            navigasiHandler.accept("DASHBOARD");
        }
    }
}