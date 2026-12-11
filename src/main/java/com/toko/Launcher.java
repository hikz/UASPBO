package com.toko;

import javafx.application.Application;

/** Titik masuk untuk menjalankan JavaFX dari IDE atau Maven. */
public final class Launcher {
    private Launcher() {
    }

    public static void main(String[] args) {
        Application.launch(MainApp.class, args);
    }
}
