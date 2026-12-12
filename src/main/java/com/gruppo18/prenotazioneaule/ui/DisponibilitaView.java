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


