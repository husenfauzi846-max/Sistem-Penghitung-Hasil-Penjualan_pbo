package com.mycompany.sistempenghitunghasilpenjualan;

import java.util.function.Consumer;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class ProdukController {

    @FXML private TextField txtKode;
    @FXML private TextField txtNama;
    @FXML private ComboBox<String> cmbKategori;
    @FXML private TextField txtStok;
    @FXML private TextField txtHargaModal;
    @FXML private TextField txtHargaJual;

    @FXML private TableView<ProdukKatalog> tblProduk;
    @FXML private TableColumn<ProdukKatalog, String> colKode;
    @FXML private TableColumn<ProdukKatalog, String> colNama;
    @FXML private TableColumn<ProdukKatalog, String> colKategori;
    @FXML private TableColumn<ProdukKatalog, String> colStok;
    @FXML private TableColumn<ProdukKatalog, String> colHargaModal;
    @FXML private TableColumn<ProdukKatalog, String> colHargaJual;

    private DataRepository repository;
    private Consumer<String> navigasiHandler;

    public void setContext(DataRepository repository, Consumer<String> navigasiHandler) {
        this.repository = repository;
        this.navigasiHandler = navigasiHandler;
        muatTabel();
    }

    @FXML
    public void initialize() {
        cmbKategori.setItems(FXCollections.observableArrayList(
                "Makanan", "Minuman", "Elektronik", "Perlengkapan", "Jasa"
        ));
        cmbKategori.getSelectionModel().selectFirst();

        colKode.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getKodeProduk()));
        colNama.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNamaProduk()));
        colKategori.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getKategori()));
        colStok.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getStok())));
        colHargaModal.setCellValueFactory(data -> new SimpleStringProperty(FormatHelper.rupiah(data.getValue().getHargaModal())));
        colHargaJual.setCellValueFactory(data -> new SimpleStringProperty(FormatHelper.rupiah(data.getValue().getHargaJual())));

        tblProduk.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, dipilih) -> {
            if (dipilih != null) {
                isiFormDariProduk(dipilih);
            }
        });
    }

    private void isiFormDariProduk(ProdukKatalog produk) {
        txtKode.setText(produk.getKodeProduk());
        txtNama.setText(produk.getNamaProduk());
        cmbKategori.setValue(produk.getKategori());
        txtStok.setText(String.valueOf(produk.getStok()));
        txtHargaModal.setText(String.valueOf((long) produk.getHargaModal()));
        txtHargaJual.setText(String.valueOf((long) produk.getHargaJual()));
    }

    private void muatTabel() {
        if (repository == null) {
            return;
        }
        tblProduk.setItems(FXCollections.observableArrayList(repository.getDaftarProduk()));
    }

    private ProdukKatalog bacaProdukDariForm() {
        String kode = txtKode.getText() == null ? "" : txtKode.getText().trim();
        String nama = txtNama.getText() == null ? "" : txtNama.getText().trim();
        String kategori = cmbKategori.getValue() == null ? "Umum" : cmbKategori.getValue();

        if (kode.isEmpty() || nama.isEmpty()) {
            throw new IllegalArgumentException("Kode dan nama produk wajib diisi.");
        }

        int stok = Integer.parseInt(txtStok.getText().trim());
        double modal = Double.parseDouble(txtHargaModal.getText().trim());
        double jual = Double.parseDouble(txtHargaJual.getText().trim());

        if (stok < 0 || modal < 0 || jual < 0) {
            throw new IllegalArgumentException("Stok, harga modal, dan harga jual tidak boleh negatif.");
        }

        return new ProdukKatalog(kode, nama, kategori, modal, jual, stok);
    }

    @FXML
    private void tambahProduk() {
        try {
            ProdukKatalog baru = bacaProdukDariForm();
            repository.getDaftarProduk().add(baru);
            muatTabel();
            bersihkanForm();
            DialogHelper.info("Sukses", "Produk berhasil ditambahkan.");
        } catch (NumberFormatException ex) {
            DialogHelper.peringatan("Input Tidak Valid", "Stok, harga modal, dan harga jual harus berupa angka.");
        } catch (IllegalArgumentException ex) {
            DialogHelper.peringatan("Validasi Data", ex.getMessage());
        }
    }

    @FXML
    private void ubahProduk() {
        ProdukKatalog terpilih = tblProduk.getSelectionModel().getSelectedItem();
        if (terpilih == null) {
            DialogHelper.peringatan("Pilih Produk", "Pilih produk pada tabel terlebih dahulu.");
            return;
        }
        try {
            ProdukKatalog dataBaru = bacaProdukDariForm();
            int index = repository.getDaftarProduk().indexOf(terpilih);
            if (index >= 0) {
                repository.getDaftarProduk().set(index, dataBaru);
                muatTabel();
                bersihkanForm();
                DialogHelper.info("Sukses", "Data produk berhasil diperbarui.");
            }
        } catch (NumberFormatException ex) {
            DialogHelper.peringatan("Input Tidak Valid", "Stok, harga modal, dan harga jual harus berupa angka.");
        } catch (IllegalArgumentException ex) {
            DialogHelper.peringatan("Validasi Data", ex.getMessage());
        }
    }

    @FXML
    private void hapusProduk() {
        ProdukKatalog terpilih = tblProduk.getSelectionModel().getSelectedItem();
        if (terpilih == null) {
            DialogHelper.peringatan("Pilih Produk", "Pilih produk pada tabel terlebih dahulu.");
            return;
        }
        boolean yakin = DialogHelper.konfirmasi("Konfirmasi Hapus", "Hapus produk \"" + terpilih.getNamaProduk() + "\"?");
        if (yakin) {
            repository.getDaftarProduk().remove(terpilih);
            muatTabel();
            bersihkanForm();
            DialogHelper.info("Terhapus", "Produk berhasil dihapus.");
        }
    }

    @FXML
    private void bersihkanForm() {
        txtKode.clear();
        txtNama.clear();
        cmbKategori.getSelectionModel().selectFirst();
        txtStok.clear();
        txtHargaModal.clear();
        txtHargaJual.clear();
        tblProduk.getSelectionModel().clearSelection();
    }

    @FXML
    private void kembaliKeDashboard() {
        if (navigasiHandler != null) {
            navigasiHandler.accept("DASHBOARD");
        }
    }
}