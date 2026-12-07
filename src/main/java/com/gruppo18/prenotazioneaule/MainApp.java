/**
 * @mainpage Prenotazione aule universitarie - Gruppo 18
 *
 * Applicazione desktop per la gestione delle aule universitarie e delle loro prenotazioni.
 * L'Amministratore può gestire aule e docenti, cercare le aule libere, registrare, modificare
 * ed eliminare prenotazioni (anche ricorrenti) e consultare o esportare il programma di
 * un'aula o di un docente. Il sistema impedisce le sovrapposizioni di orari e salva i dati
 * su file.
 *
 * @authors Luca Paciello, Anna Chiara Maiorino, Leonardo Nappo, Alessandra Manzi
 */

package com.gruppo18.prenotazioneaule;

import javafx.application.Application;
import static javafx.application.Application.launch;
import javafx.stage.Stage;

/**
 * @brief Punto di ingresso dell'applicazione JavaFX (NF01, NF02).
 *
 * @details All'avvio crea FileManager e Archivio (che carica i dati salvati, NF03), poi i quattro
 * service e i cinque controller.
 * Mostra una finestra con una scheda per sezione: Aule, Docenti, Disponibilità, Prenotazioni,
 * Programma. Se l'archivio non è leggibile mostra un messaggio
 * invece di terminare in modo anomalo (NF04).
 */
public class MainApp extends Application {

    /**
     * @brief Costruisce gli oggetti dell'applicazione e mostra la finestra principale.
     * @param primaryStage palco principale fornito da JavaFX
     */
    @Override
    public void start(Stage primaryStage) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Avvia l'applicazione.
     * @param args argomenti da riga di comando, non usati
     */
    public static void main(String[] args) {
        launch(args);
    }
}
