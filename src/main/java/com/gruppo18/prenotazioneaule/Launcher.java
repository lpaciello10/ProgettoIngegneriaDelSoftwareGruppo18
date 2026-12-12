package com.gruppo18.prenotazioneaule;

import javafx.application.Application;

/**
 * @brief Classe di avvio dell'applicazione.
 *
 * @details Si limita ad avviare MainApp, che costruisce e collega gli oggetti del sistema.
 */
public final class Launcher {

    /** Classe di avvio: non istanziabile. */
    private Launcher() {
    }

    /**
     * @brief Avvia l'applicazione.
     * @param args argomenti da riga di comando, non usati
     */
    public static void main(String[] args) {
        Application.launch(MainApp.class, args);
    }
}
