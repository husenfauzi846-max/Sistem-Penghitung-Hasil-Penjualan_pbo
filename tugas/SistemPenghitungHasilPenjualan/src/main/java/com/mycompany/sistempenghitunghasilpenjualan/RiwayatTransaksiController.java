package com.mycompany.sistempenghitunghasilpenjualan;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class RiwayatTransaksiController {

    @FXML private TextField txtCari;
    @FXML private ComboBox<String> cmbFilterJenis;
    @FXML private DatePicker dpFilterTanggal;

    @FXML private TableView<ItemPenjualan> tblRiwayat;
    @FXML private TableColumn<ItemPenjualan, String> colTanggal;
    @FXML private TableColumn<ItemPenjualan, String> colKode;
    @FXML private TableColumn<ItemPenjualan, String> colNama;
    @FXML private TableColumn<ItemPenjualan, String> colJenis;
    @FXML private TableColumn<ItemPenjualan, String> colJumlah;
    @FXML private TableColumn<ItemPenjualan, String> colTotalBersih;
    @FXML private TableColumn<ItemPenjualan, String> colLabaBersih;

    @FXML private TextArea txtDetailStruk;

    private DataRepository repository;
    private Consumer<String> navigasiHandler;

    public void setContext(DataRepository repository, Consumer<String> navigasiHandler) {
        this.repository = repository;
        this.navigasiHandler = navigasiHandler;
        terapkanFilter();
    }

    @FXML
    public void initialize() {
        cmbFilterJenis.setItems(FXCollections.observableArrayList(
                "Semua Jenis", "Satuan", "Grosir", "Jasa"
        ));
        cmbFilterJenis.getSelectionModel().selectFirst();

        colTanggal.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getTanggal() != null ? data.getValue().getTanggal().toString() : "-"
        ));
        colKode.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getKodeTransaksi()));
        colNama.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNamaItem()));
        colJenis.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getJenisPenjualan()));
        colJumlah.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getJumlah())));
        colTotalBersih.setCellValueFactory(data -> new SimpleStringProperty(
                FormatHelper.rupiah(data.getValue().hitungTotalBersih())
        ));
        colLabaBersih.setCellValueFactory(data -> new SimpleStringProperty(
                FormatHelper.rupiah(data.getValue().hitungLabaBersih())
        ));

        txtCari.textProperty().addListener((obs, oldVal, newVal) -> terapkanFilter());
        cmbFilterJenis.valueProperty().addListener((obs, oldVal, newVal) -> terapkanFilter());
        dpFilterTanggal.valueProperty().addListener((obs, oldVal, newVal) -> terapkanFilter());

        tblRiwayat.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, dipilih) -> {
            if (dipilih != null) {
                tulisDetailStruk(dipilih);
            }
        });
    }

    private void terapkanFilter() {
        if (repository == null) {
            return;
        }

        String kataKunci = txtCari.getText() == null ? "" : txtCari.getText().trim().toLowerCase();
        String jenisDipilih = cmbFilterJenis.getValue();
        LocalDate tanggalDipilih = dpFilterTanggal.getValue();

        List<ItemPenjualan> hasil = new ArrayList<>();
        for (ItemPenjualan item : repository.getDaftarPenjualan()) {
            boolean cocokKata = kataKunci.isEmpty()
                    || (item.getKodeTransaksi() != null && item.getKodeTransaksi().toLowerCase().contains(kataKunci))
                    || (item.getNamaItem() != null && item.getNamaItem().toLowerCase().contains(kataKunci));

            boolean cocokJenis = jenisDipilih == null
                    || "Semua Jenis".equalsIgnoreCase(jenisDipilih)
                    || (item.getJenisPenjualan() != null && item.getJenisPenjualan().equalsIgnoreCase(jenisDipilih));

            boolean cocokTanggal = tanggalDipilih == null
                    || tanggalDipilih.equals(item.getTanggal());

            if (cocokKata && cocokJenis && cocokTanggal) {
                hasil.add(item);
            }
        }

        tblRiwayat.setItems(FXCollections.observableArrayList(hasil));
    }

    private void tulisDetailStruk(ItemPenjualan item) {
        String struk = "========================================\n"
                + "           DETAIL STRUK TRANSAKSI\n"
                + "========================================\n"
                + "Tanggal      : " + (item.getTanggal() != null ? item.getTanggal() : "-") + "\n"
                + "Kode Item    : " + item.getKodeTransaksi() + "\n"
                + "Nama Item    : " + item.getNamaItem() + "\n"
                + "Jenis        : " + item.getJenisPenjualan() + "\n"
                + "Jumlah       : " + item.getJumlah() + "\n"
                + "Total Bersih : " + FormatHelper.rupiah(item.hitungTotalBersih()) + "\n"
                + "Laba Bersih  : " + FormatHelper.rupiah(item.hitungLabaBersih()) + "\n"
                + "Ringkasan    : " + item.formatRingkasanLaporan() + "\n"
                + "========================================";
        txtDetailStruk.setText(struk);
    }

    @FXML
    private void tampilkanStrukTerpilih() {
        ItemPenjualan terpilih = tblRiwayat.getSelectionModel().getSelectedItem();
        if (terpilih == null) {
            DialogHelper.peringatan("Pilih Transaksi", "Pilih transaksi pada tabel untuk melihat detail struk.");
            return;
        }
        tulisDetailStruk(terpilih);
    }

    @FXML
    private void hapusTransaksi() {
        ItemPenjualan terpilih = tblRiwayat.getSelectionModel().getSelectedItem();
        if (terpilih == null) {
            DialogHelper.peringatan("Pilih Transaksi", "Pilih transaksi yang ingin dihapus atau dibatalkan.");
            return;
        }

        boolean yakin = DialogHelper.konfirmasi(
                "Konfirmasi Pembatalan",
                "Hapus / batalkan transaksi \"" + terpilih.getKodeTransaksi() + " - " + terpilih.getNamaItem() + "\"?"
        );
        if (yakin) {
            repository.getDaftarPenjualan().remove(terpilih);
            terapkanFilter();
            txtDetailStruk.clear();
            DialogHelper.info("Berhasil", "Transaksi telah dihapus dari riwayat.");
        }
    }

    @FXML
    private void resetFilter() {
        txtCari.clear();
        cmbFilterJenis.getSelectionModel().selectFirst();
        dpFilterTanggal.setValue(null);
        terapkanFilter();
    }

    @FXML
    private void muatUlangData() {
        terapkanFilter();
    }

    @FXML
    private void kembaliKeDashboard() {
        if (navigasiHandler != null) {
            navigasiHandler.accept("DASHBOARD");
        }
    }
}