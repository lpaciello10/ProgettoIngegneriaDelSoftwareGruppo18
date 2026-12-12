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

/**
 * @brief Vista dell'area "Docenti" (IU03).
 *
 * @details Contiene i campi per inserire o modificare i dati di un docente, i comandi, il campo
 * di ricerca, l'elenco dei docenti e il loro numero totale. Non contiene logica: i componenti
 * sono pubblici e vengono collegati ai service da DocenteController.
 */
public class DocenteView extends VBox {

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

    /** @brief Costruisce la vista disponendo i componenti. */
    public DocenteView() {
        super(14);
        setPadding(new Insets(18));
        getStyleClass().add("vista");

        txtNome.setPromptText("es. Maria");
        txtCognome.setPromptText("es. Rossi");
        txtEmail.setPromptText("es. m.rossi@unisa.it");
        GridPane modulo = UiUtil.creaModulo();
        UiUtil.aggiungiCampo(modulo, "Nome", txtNome, 0, 0);
        UiUtil.aggiungiCampo(modulo, "Cognome", txtCognome, 1, 0);
        UiUtil.aggiungiCampo(modulo, "E-mail", txtEmail, 0, 1);

        btnRegistra.getStyleClass().add("principale");
        btnElimina.getStyleClass().add("pericolo");
        HBox comandi = new HBox(10, btnRegistra, btnModifica, btnSvuota, btnElimina);

        txtCerca.setPromptText("Cognome o e-mail");
        HBox.setHgrow(txtCerca, Priority.ALWAYS);
        HBox ricerca = new HBox(10, txtCerca, btnCerca, btnMostraTutti);

        tabella.getColumns().add(UiUtil.<Docente>creaColonna("Cognome", d -> d.getCognome()));
        tabella.getColumns().add(UiUtil.<Docente>creaColonna("Nome", d -> d.getNome()));
        tabella.getColumns().add(UiUtil.<Docente>creaColonna("E-mail", d -> d.getEmail()));
        tabella.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabella.setPlaceholder(new Label("Nessun docente da mostrare"));
        VBox.setVgrow(tabella, Priority.ALWAYS);
        lblTotale.getStyleClass().add("nota");
        VBox elenco = UiUtil.creaSezione("Elenco dei docenti", tabella, lblTotale);
        VBox.setVgrow(elenco, Priority.ALWAYS);

        getChildren().addAll(UiUtil.creaSezione("Dati del docente", modulo, comandi),
                UiUtil.creaSezione("Ricerca", ricerca),
                elenco);
    }
}
