package com.mycompany.sistempenghitunghasilpenjualan;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.function.Consumer;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.stage.FileChooser;

public class LaporanController {

    @FXML private Label lblOmzet;
    @FXML private Label lblModalHpp;
    @FXML private Label lblLabaRugi;
    @FXML private TextArea txtPratinjauLaporan;

    private DataRepository repository;
    private Consumer<String> navigasiHandler;

    public void setContext(DataRepository repository, Consumer<String> navigasiHandler) {
        this.repository = repository;
        this.navigasiHandler = navigasiHandler;
        muatLaporan();
    }

    private double hitungTotalModalHpp() {
        if (repository == null) {
            return 0.0;
        }
        double totalModal = 0.0;
        for (ItemPenjualan item : repository.getDaftarPenjualan()) {
            double modalItem = item.hitungTotalBersih() - item.hitungLabaBersih();
            totalModal += Math.max(0.0, modalItem);
        }
        return totalModal;
    }

    private String bangunIsiLaporan() {
        double omzet = repository != null ? repository.hitungTotalOmzetBersih() : 0.0;
        double laba = repository != null ? repository.hitungTotalLabaBersih() : 0.0;
        double modalHpp = hitungTotalModalHpp();
        int jumlahTransaksi = repository != null ? repository.getDaftarPenjualan().size() : 0;

        StringBuilder sb = new StringBuilder();
        sb.append("========================================================\n");
        sb.append("      LAPORAN REKAPITULASI HASIL PENJUALAN\n");
        sb.append("========================================================\n");
        sb.append("Dicetak pada     : ").append(LocalDateTime.now()).append("\n");
        sb.append("Jumlah Transaksi : ").append(jumlahTransaksi).append("\n");
        sb.append("Total Omzet Bersih: ").append(FormatHelper.rupiah(omzet)).append("\n");
        sb.append("Total Modal / HPP : ").append(FormatHelper.rupiah(modalHpp)).append("\n");
        sb.append("Laba / Rugi Bersih: ").append(FormatHelper.rupiah(laba)).append("\n");
        sb.append("--------------------------------------------------------\n");
        sb.append("RINCIAN TRANSAKSI:\n");

        if (repository == null || repository.getDaftarPenjualan().isEmpty()) {
            sb.append("- Belum ada transaksi tercatat.\n");
        } else {
            for (ItemPenjualan item : repository.getDaftarPenjualan()) {
                sb.append("- ").append(item.formatRingkasanLaporan()).append("\n");
            }
        }
        sb.append("========================================================\n");
        return sb.toString();
    }

    @FXML
    private void muatLaporan() {
        double omzet = repository != null ? repository.hitungTotalOmzetBersih() : 0.0;
        double laba = repository != null ? repository.hitungTotalLabaBersih() : 0.0;
        double modalHpp = hitungTotalModalHpp();

        lblOmzet.setText(FormatHelper.rupiah(omzet));
        lblModalHpp.setText(FormatHelper.rupiah(modalHpp));
        lblLabaRugi.setText(FormatHelper.rupiah(laba));
        txtPratinjauLaporan.setText(bangunIsiLaporan());
    }

    @FXML
    private void eksporTxt() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Simpan Laporan TXT");
        chooser.setInitialFileName("laporan-penjualan.txt");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text File (*.txt)", "*.txt"));

        File file = chooser.showSaveDialog(txtPratinjauLaporan.getScene().getWindow());
        if (file == null) {
            return;
        }

        try {
            Files.writeString(file.toPath(), bangunIsiLaporan(), StandardCharsets.UTF_8);
            DialogHelper.info("Ekspor Berhasil", "Laporan TXT disimpan ke:\n" + file.getAbsolutePath());
        } catch (IOException ex) {
            DialogHelper.peringatan("Ekspor Gagal", "Gagal menyimpan file TXT: " + ex.getMessage());
        }
    }

    @FXML
    private void eksporCsv() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Simpan Laporan CSV");
        chooser.setInitialFileName("laporan-penjualan.csv");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV File (*.csv)", "*.csv"));

        File file = chooser.showSaveDialog(txtPratinjauLaporan.getScene().getWindow());
        if (file == null) {
            return;
        }

        try (BufferedWriter writer = Files.newBufferedWriter(file.toPath(), StandardCharsets.UTF_8)) {
            writer.write("Tanggal,Kode,Nama Item,Jenis,Jumlah,Total Bersih,Laba Bersih");
            writer.newLine();

            if (repository != null) {
                for (ItemPenjualan item : repository.getDaftarPenjualan()) {
                    String tgl = item.getTanggal() != null ? item.getTanggal().toString() : "";
                    String namaAman = item.getNamaItem() != null ? item.getNamaItem().replace("\"", "\"\"") : "";
                    writer.write(String.format("\"%s\",\"%s\",\"%s\",\"%s\",%d,%.2f,%.2f",
                            tgl,
                            item.getKodeTransaksi(),
                            namaAman,
                            item.getJenisPenjualan(),
                            item.getJumlah(),
                            item.hitungTotalBersih(),
                            item.hitungLabaBersih()
                    ));
                    writer.newLine();
                }
            }
            DialogHelper.info("Ekspor Berhasil", "Laporan CSV disimpan ke:\n" + file.getAbsolutePath());
        } catch (IOException ex) {
            DialogHelper.peringatan("Ekspor Gagal", "Gagal menyimpan file CSV: " + ex.getMessage());
        }
    }

    @FXML
    private void simpanSer() {
        if (repository == null) {
            return;
        }

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Simpan Data Serialisasi (.ser)");
        chooser.setInitialFileName("data-penjualan.ser");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Serialized File (*.ser)", "*.ser"));

        File file = chooser.showSaveDialog(txtPratinjauLaporan.getScene().getWindow());
        if (file == null) {
            return;
        }

        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
            oos.writeObject(new ArrayList<>(repository.getDaftarPenjualan()));
            DialogHelper.info("Simpan Berhasil", "Data transaksi (.ser) berhasil disimpan ke:\n" + file.getAbsolutePath());
        } catch (IOException ex) {
            DialogHelper.peringatan("Simpan Gagal", "Pastikan model data mendukung Serializable: " + ex.getMessage());
        }
    }

    @FXML
    private void kembaliKeDashboard() {
        if (navigasiHandler != null) {
            navigasiHandler.accept("DASHBOARD");
        }
    }
}