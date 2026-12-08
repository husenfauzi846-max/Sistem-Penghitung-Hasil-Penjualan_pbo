package com.mycompany.sistempenghitunghasilpenjualan;

import java.util.function.Consumer;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class PelangganController {

    @FXML private TextField txtId;
    @FXML private TextField txtNama;
    @FXML private TextField txtTelepon;
    @FXML private ComboBox<String> cmbLevel;
    @FXML private TextField txtTotalBelanja;
    @FXML private TextField txtTambahBelanja;

    @FXML private TableView<Pelanggan> tblPelanggan;
    @FXML private TableColumn<Pelanggan, String> colId;
    @FXML private TableColumn<Pelanggan, String> colNama;
    @FXML private TableColumn<Pelanggan, String> colTelepon;
    @FXML private TableColumn<Pelanggan, String> colLevel;
    @FXML private TableColumn<Pelanggan, String> colTotalBelanja;

    @FXML private TextArea txtRiwayatBelanja;

    private DataRepository repository;
    private Consumer<String> navigasiHandler;

    public void setContext(DataRepository repository, Consumer<String> navigasiHandler) {
        this.repository = repository;
        this.navigasiHandler = navigasiHandler;
        muatTabel();
        perbaruiRiwayat();
    }

    @FXML
    public void initialize() {
        cmbLevel.setItems(FXCollections.observableArrayList(
                "Reguler", "Silver", "Gold", "Reseller"
        ));
        cmbLevel.getSelectionModel().selectFirst();

        colId.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getIdPelanggan()));
        colNama.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNamaPelanggan()));
        colTelepon.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNoTelepon()));
        colLevel.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getLevelMember()));
        colTotalBelanja.setCellValueFactory(data -> new SimpleStringProperty(FormatHelper.rupiah(data.getValue().getTotalBelanja())));

        tblPelanggan.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, dipilih) -> {
            if (dipilih != null) {
                isiFormDariPelanggan(dipilih);
                tampilkanDetailPelanggan(dipilih);
            }
        });
    }

    private void isiFormDariPelanggan(Pelanggan pelanggan) {
        txtId.setText(pelanggan.getIdPelanggan());
        txtNama.setText(pelanggan.getNamaPelanggan());
        txtTelepon.setText(pelanggan.getNoTelepon());
        cmbLevel.setValue(pelanggan.getLevelMember());
        txtTotalBelanja.setText(String.valueOf((long) pelanggan.getTotalBelanja()));
        txtTambahBelanja.setText("0");
    }

    private void muatTabel() {
        if (repository == null) {
            return;
        }
        tblPelanggan.setItems(FXCollections.observableArrayList(repository.getDaftarPelanggan()));
    }

    private void tampilkanDetailPelanggan(Pelanggan pelanggan) {
        StringBuilder sb = new StringBuilder();
        sb.append("Pelanggan Terpilih: ").append(pelanggan.formatRingkasanLaporan())
          .append(" | Telp: ").append(pelanggan.getNoTelepon()).append("\n");
        sb.append("--- Daftar Transaksi Sistem ---\n");
        if (repository == null || repository.getDaftarPenjualan().isEmpty()) {
            sb.append("Belum ada transaksi tercatat.");
        } else {
            for (ItemPenjualan item : repository.getDaftarPenjualan()) {
                sb.append("• ").append(item.formatRingkasanLaporan()).append("\n");
            }
        }
        txtRiwayatBelanja.setText(sb.toString());
    }

    private void perbaruiRiwayat() {
        Pelanggan terpilih = tblPelanggan.getSelectionModel().getSelectedItem();
        if (terpilih != null) {
            tampilkanDetailPelanggan(terpilih);
            return;
        }
        if (repository == null || repository.getDaftarPelanggan().isEmpty()) {
            txtRiwayatBelanja.setText("Belum ada data pelanggan.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Rekap Pelanggan & Member:\n");
        for (Pelanggan p : repository.getDaftarPelanggan()) {
            sb.append("• ").append(p.formatRingkasanLaporan()).append("\n");
        }
        txtRiwayatBelanja.setText(sb.toString());
    }

    @FXML
    private void tambahPelanggan() {
        try {
            Pelanggan baru = bacaPelangganDariForm();
            repository.getDaftarPelanggan().add(baru);
            muatTabel();
            perbaruiRiwayat();
            bersihkanForm();
            DialogHelper.info("Sukses", "Data pelanggan berhasil ditambahkan.");
        } catch (NumberFormatException ex) {
            DialogHelper.peringatan("Input Tidak Valid", "Total belanja harus berupa angka.");
        } catch (IllegalArgumentException ex) {
            DialogHelper.peringatan("Validasi Data", ex.getMessage());
        }
    }

    @FXML
    private void ubahPelanggan() {
        Pelanggan terpilih = tblPelanggan.getSelectionModel().getSelectedItem();
        if (terpilih == null) {
            DialogHelper.peringatan("Pilih Data", "Pilih pelanggan pada tabel terlebih dahulu.");
            return;
        }
        try {
            Pelanggan dataBaru = bacaPelangganDariForm();
            int index = repository.getDaftarPelanggan().indexOf(terpilih);
            if (index >= 0) {
                repository.getDaftarPelanggan().set(index, dataBaru);
                muatTabel();
                perbaruiRiwayat();
                bersihkanForm();
                DialogHelper.info("Sukses", "Data pelanggan berhasil diperbarui.");
            }
        } catch (NumberFormatException ex) {
            DialogHelper.peringatan("Input Tidak Valid", "Total belanja harus berupa angka.");
        } catch (IllegalArgumentException ex) {
            DialogHelper.peringatan("Validasi Data", ex.getMessage());
        }
    }

    @FXML
    private void catatBelanja() {
        Pelanggan terpilih = tblPelanggan.getSelectionModel().getSelectedItem();
        if (terpilih == null) {
            DialogHelper.peringatan("Pilih Data", "Pilih pelanggan pada tabel terlebih dahulu.");
            return;
        }
        try {
            double tambahan = Double.parseDouble(txtTambahBelanja.getText().trim());
            if (tambahan <= 0) {
                DialogHelper.peringatan("Nominal Tidak Valid", "Nominal tambahan belanja harus lebih dari 0.");
                return;
            }
            terpilih.tambahTotalBelanja(tambahan);
            tblPelanggan.refresh();
            txtTotalBelanja.setText(String.valueOf((long) terpilih.getTotalBelanja()));
            txtTambahBelanja.setText("0");
            tampilkanDetailPelanggan(terpilih);
            DialogHelper.info("Berhasil", "Belanja " + FormatHelper.rupiah(tambahan) + " dicatat untuk " + terpilih.getNamaPelanggan() + ".");
        } catch (NumberFormatException ex) {
            DialogHelper.peringatan("Input Tidak Valid", "Tambahan belanja harus berupa angka.");
        }
    }

    @FXML
    private void hapusPelanggan() {
        Pelanggan terpilih = tblPelanggan.getSelectionModel().getSelectedItem();
        if (terpilih == null) {
            DialogHelper.peringatan("Pilih Data", "Pilih pelanggan pada tabel terlebih dahulu.");
            return;
        }
        boolean yakin = DialogHelper.konfirmasi(
                "Konfirmasi Hapus",
                "Hapus pelanggan \"" + terpilih.getNamaPelanggan() + "\"?"
        );
        if (yakin) {
            repository.getDaftarPelanggan().remove(terpilih);
            muatTabel();
            perbaruiRiwayat();
            bersihkanForm();
            DialogHelper.info("Terhapus", "Data pelanggan berhasil dihapus.");
        }
    }

    private Pelanggan bacaPelangganDariForm() {
        String id = txtId.getText() == null ? "" : txtId.getText().trim();
        String nama = txtNama.getText() == null ? "" : txtNama.getText().trim();
        String telp = txtTelepon.getText() == null ? "" : txtTelepon.getText().trim();
        String level = cmbLevel.getValue() == null ? "Reguler" : cmbLevel.getValue();

        if (id.isEmpty() || nama.isEmpty()) {
            throw new IllegalArgumentException("ID pelanggan dan nama pelanggan wajib diisi.");
        }

        double totalBelanja = Double.parseDouble(txtTotalBelanja.getText().trim());
        if (totalBelanja < 0) {
            throw new IllegalArgumentException("Total belanja tidak boleh negatif.");
        }

        return new Pelanggan(
                id,
                nama,
                telp.isEmpty() ? "-" : telp,
                level,
                totalBelanja
        );
    }

    @FXML
    private void bersihkanForm() {
        txtId.clear();
        txtNama.clear();
        txtTelepon.clear();
        cmbLevel.getSelectionModel().selectFirst();
        txtTotalBelanja.setText("0");
        txtTambahBelanja.setText("0");
        tblPelanggan.getSelectionModel().clearSelection();
    }

    @FXML
    private void kembaliKeDashboard() {
        if (navigasiHandler != null) {
            navigasiHandler.accept("DASHBOARD");
        }
    }
}