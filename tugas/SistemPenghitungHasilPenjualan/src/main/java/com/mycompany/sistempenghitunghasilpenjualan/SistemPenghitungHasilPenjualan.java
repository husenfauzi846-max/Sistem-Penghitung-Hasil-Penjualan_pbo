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
        tampilkanHalaman("DashboardView.fxml");
        primaryStage.show();
    }

    public static void tampilkanHalaman(String namaFxml) throws IOException {
        String path = "/com/mycompany/sistempenghitunghasilpenjualan/" + namaFxml;
        FXMLLoader loader = new FXMLLoader(SistemPenghitungHasilPenjualan.class.getResource(path));
        Parent root = loader.load();

        Object controller = loader.getController();
        if (controller instanceof DashboardController) {
            ((DashboardController) controller).setContext(
                    DataRepository.getInstance(),
                    tujuan -> {
                        try {
                            if ("TRANSAKSI_FORM".equals(tujuan)) {
                                tampilkanHalaman("TransaksiFormView.fxml");
                            } else if ("DASHBOARD".equals(tujuan)) {
                                tampilkanHalaman("DashboardView.fxml");
                            }
                        } catch (IOException ex) {
                            DialogHelper.peringatan("Navigasi Gagal", ex.getMessage());
                        }
                    }
            );
        } else if (controller instanceof TransaksiFormController) {
            ((TransaksiFormController) controller).setContext(
                    DataRepository.getInstance(),
                    tujuan -> {
                        try {
                            if ("DASHBOARD".equals(tujuan)) {
                                tampilkanHalaman("DashboardView.fxml");
                            }
                        } catch (IOException ex) {
                            DialogHelper.peringatan("Navigasi Gagal", ex.getMessage());
                        }
                    }
            );
        }

        if (primaryStage.getScene() == null) {
            primaryStage.setScene(new Scene(root, 900, 600));
        } else {
            primaryStage.getScene().setRoot(root);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}