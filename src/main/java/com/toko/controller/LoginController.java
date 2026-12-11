package com.toko.controller;

import com.toko.model.AkunOperator;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/** Memvalidasi form login sebelum meminta MainApp membuka dashboard. */
public class LoginController {
    @FXML private TextField namaPengguna;
    @FXML private PasswordField kataSandi;
    @FXML private Label pesanValidasi;

    private AkunOperator akun;
    private Runnable setelahMasuk;

    public void setAkun(AkunOperator akun, Runnable setelahMasuk) {
        this.akun = akun;
        this.setelahMasuk = setelahMasuk;
    }

    @FXML
    private void masuk() {
        String nama = namaPengguna.getText().strip();
        String sandi = kataSandi.getText();
        if (nama.isEmpty() || sandi.isEmpty()) {
            pesanValidasi.setText("Isi nama pengguna dan kata sandi.");
            if (nama.isEmpty()) {
                namaPengguna.requestFocus();
            } else {
                kataSandi.requestFocus();
            }
            return;
        }

        kataSandi.clear();
        if (!akun.cocok(nama, sandi)) {
            pesanValidasi.setText("Nama pengguna atau kata sandi salah.");
            kataSandi.requestFocus();
            return;
        }

        pesanValidasi.setText("");
        setelahMasuk.run();
    }
}
