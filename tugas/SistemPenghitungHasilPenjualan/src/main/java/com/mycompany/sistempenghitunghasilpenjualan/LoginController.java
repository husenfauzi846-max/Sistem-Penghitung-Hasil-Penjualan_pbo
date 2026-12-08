package com.mycompany.sistempenghitunghasilpenjualan;

import java.time.LocalDate;
import java.util.function.Consumer;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {

    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private ComboBox<String> cmbPeran;
    @FXML private ComboBox<String> cmbShift;
    @FXML private DatePicker dpTanggalKerja;

    private DataRepository repository;
    private Consumer<String> navigasiHandler;

    public void setContext(DataRepository repository, Consumer<String> navigasiHandler) {
        this.repository = repository;
        this.navigasiHandler = navigasiHandler;
    }

    @FXML
    public void initialize() {
        cmbPeran.setItems(FXCollections.observableArrayList("Kasir", "Admin", "Manajer"));
        cmbPeran.getSelectionModel().selectFirst();

        cmbShift.setItems(FXCollections.observableArrayList("Shift Pagi", "Shift Siang", "Shift Malam"));
        cmbShift.getSelectionModel().selectFirst();

        dpTanggalKerja.setValue(LocalDate.now());
    }

    private Pengguna buatPenggunaDariInput(String username, String peran, String shift, LocalDate tanggal) {
        String idPengguna = "USR-" + username.toUpperCase();
        String namaLengkap = username;
        String infoTambahan = shift + " (" + tanggal + ")";

        if ("Admin".equalsIgnoreCase(peran) || "Manajer".equalsIgnoreCase(peran)) {
            return new AdminToko(idPengguna, namaLengkap, username, peran + " - " + infoTambahan);
        }
        return new Kasir(idPengguna, namaLengkap, username, infoTambahan);
    }

    @FXML
    private void prosesLogin() {
        String username = txtUsername.getText() == null ? "" : txtUsername.getText().trim();
        String password = txtPassword.getText() == null ? "" : txtPassword.getText().trim();
        String peran = cmbPeran.getValue();
        String shift = cmbShift.getValue();
        LocalDate tanggal = dpTanggalKerja.getValue();

        if (username.isEmpty() || password.isEmpty()) {
            DialogHelper.peringatan("Login Gagal", "Username dan password/PIN wajib diisi.");
            return;
        }
        if (peran == null || shift == null || tanggal == null) {
            DialogHelper.peringatan("Data Belum Lengkap", "Pilih peran, shift kerja, dan tanggal kerja.");
            return;
        }

        if (repository != null) {
            Pengguna penggunaAktif = buatPenggunaDariInput(username, peran, shift, tanggal);
            repository.setPenggunaAktif(penggunaAktif);
        }

        DialogHelper.info("Login Berhasil", "Selamat datang, " + username + " (" + peran + " - " + shift + ").");

        if (navigasiHandler != null) {
            navigasiHandler.accept("DASHBOARD");
        }
    }

    @FXML
    private void bukaProduk() {
        if (navigasiHandler != null) {
            navigasiHandler.accept("PRODUK_VIEW");
        }
    }

    @FXML
    private void bersihkanForm() {
        txtUsername.clear();
        txtPassword.clear();
        cmbPeran.getSelectionModel().selectFirst();
        cmbShift.getSelectionModel().selectFirst();
        dpTanggalKerja.setValue(LocalDate.now());
    }
}