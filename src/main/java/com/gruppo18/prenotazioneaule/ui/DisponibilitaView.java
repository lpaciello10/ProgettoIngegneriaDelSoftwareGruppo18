package com.gruppo18.prenotazioneaule.ui;

import com.gruppo18.prenotazioneaule.model.Aula;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * @brief Vista dell'area "Disponibilità" (UC9).
 *
 * @details Contiene i campi dei criteri di ricerca (data, orario, capienza minima), il comando di
 * ricerca e l'elenco delle aule libere. Non contiene logica: i componenti sono pubblici e
 * vengono collegati al service da DisponibilitaController.
 */
public class DisponibilitaView extends VBox {

    /** Selezione della data. */
    public final DatePicker dpData = new DatePicker();
    /** Campo dell'ora di inizio (HH:mm). */
    public final TextField txtOraInizio = new TextField();
    /** Campo dell'ora di fine (HH:mm). */
    public final TextField txtOraFine = new TextField();
    /** Campo della capienza minima, facoltativo. */
    public final TextField txtCapienzaMinima = new TextField();
    /** Comando di ricerca. */
    public final Button btnCerca = new Button("Cerca aule libere");
    /** Etichetta con l'esito della ricerca. */
    public final Label lblEsito = new Label();
    /** Elenco delle aule libere. */
    public final TableView<Aula> tabella = new TableView<>();

    /** @brief Costruisce la vista disponendo i componenti. */
    public DisponibilitaView() {
        super(14);
        setPadding(new Insets(18));
        getStyleClass().add("vista");

        dpData.setEditable(false);
        dpData.setPromptText("Scegli la data");
        txtOraInizio.setPromptText("HH:mm");
        txtOraFine.setPromptText("HH:mm");
        txtCapienzaMinima.setPromptText("Facoltativa");

        GridPane modulo = UiUtil.creaModulo();
        UiUtil.aggiungiCampo(modulo, "Data", dpData, 0, 0);
        UiUtil.aggiungiCampo(modulo, "Ora di inizio", txtOraInizio, 1, 0);
        UiUtil.aggiungiCampo(modulo, "Capienza minima", txtCapienzaMinima, 0, 1);
        UiUtil.aggiungiCampo(modulo, "Ora di fine", txtOraFine, 1, 1);

        btnCerca.getStyleClass().add("principale");
        HBox comandi = new HBox(10, btnCerca);

        tabella.getColumns().add(UiUtil.<Aula>creaColonna("Codice", a -> a.getCodice()));
        tabella.getColumns().add(UiUtil.<Aula>creaColonna("Nome", a -> a.getNome()));
        tabella.getColumns().add(UiUtil.<Aula>creaColonna("Edificio", a -> a.getEdificio()));
        tabella.getColumns().add(UiUtil.<Aula>creaColonna("Piano", a -> String.valueOf(a.getPiano())));
        tabella.getColumns().add(UiUtil.<Aula>creaColonna("Capienza", a -> String.valueOf(a.getCapienza())));
        tabella.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabella.setPlaceholder(new Label("Nessuna ricerca eseguita"));
        VBox.setVgrow(tabella, Priority.ALWAYS);
        lblEsito.getStyleClass().add("nota");
        VBox elenco = UiUtil.creaSezione("Aule libere", lblEsito, tabella);
        VBox.setVgrow(elenco, Priority.ALWAYS);

        getChildren().addAll(UiUtil.creaSezione("Criteri di ricerca", modulo, comandi),
                elenco);
    }
}
