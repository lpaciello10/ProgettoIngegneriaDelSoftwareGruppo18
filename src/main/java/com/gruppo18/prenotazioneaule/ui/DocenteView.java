package com.gruppo18.prenotazioneaule.ui;

import com.gruppo18.prenotazioneaule.model.Docente;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
    /** Campo del nome. */
    public final TextField txtNome = new TextField();
    /** Campo del cognome. */
    public final TextField txtCognome = new TextField();
    /** Campo dell'e-mail istituzionale. */
    public final TextField txtEmail = new TextField();
    /** Comando di registrazione (UC5). */
    public final Button btnRegistra = new Button("Registra");
    /** Comando di modifica del docente selezionato (UC6). */
    public final Button btnModifica = new Button("Modifica");
    /** Comando di eliminazione del docente selezionato (UC7). */
    public final Button btnElimina = new Button("Elimina");
    /** Comando che svuota i campi. */
    public final Button btnSvuota = new Button("Svuota campi");
    /** Campo di ricerca per cognome o e-mail. */
    public final TextField txtCerca = new TextField();
    /** Comando di ricerca (UC8). */
    public final Button btnCerca = new Button("Cerca");
    /** Comando che mostra tutti i docenti. */
    public final Button btnMostraTutti = new Button("Mostra tutti");
    /** Etichetta con il numero totale di docenti registrati. */
    public final Label lblTotale = new Label();
    /** Elenco dei docenti. */
    public final TableView<Docente> tabella = new TableView<>();


