package com.gruppo18.prenotazioneaule.ui;

import com.gruppo18.prenotazioneaule.model.Aula;
import com.gruppo18.prenotazioneaule.model.Docente;
import com.gruppo18.prenotazioneaule.model.Prenotazione;
import com.gruppo18.prenotazioneaule.model.TipoAttivita;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * @brief Vista dell'area "Prenotazioni" (IU04).
 *
 * @details Contiene i campi dei dati di una prenotazione (anche ricorrente), i comandi di
 * registrazione, modifica ed eliminazione, i filtri di consultazione e l'elenco delle
 * prenotazioni. Non contiene logica: i componenti sono pubblici e vengono collegati ai service
 * da PrenotazioneController.
 */
public class PrenotazioneView extends VBox {

    /** Scelta dell'aula. */
    public final ComboBox<Aula> cmbAula = new ComboBox<>();
    /** Scelta del docente. */
    public final ComboBox<Docente> cmbDocente = new ComboBox<>();
    /** Scelta del tipo di attività. */
    public final ComboBox<TipoAttivita> cmbTipo = new ComboBox<>();
    /** Campo della denominazione dell'attività. */
    public final TextField txtDenominazione = new TextField();
    /** Selezione della data. */
    public final DatePicker dpData = new DatePicker();
    /** Campo dell'ora di inizio (HH:mm). */
    public final TextField txtOraInizio = new TextField();
    /** Campo dell'ora di fine (HH:mm). */
    public final TextField txtOraFine = new TextField();
    /** Casella che attiva la ricorrenza settimanale. */
    public final CheckBox chkRicorrente = new CheckBox("Ripeti ogni settimana fino al:");
    /** Selezione della data finale della serie. */
    public final DatePicker dpFineSerie = new DatePicker();
    /** Comando di registrazione (UC10, UC11). */
    public final Button btnRegistra = new Button("Registra");
    /** Comando di modifica della prenotazione selezionata (UC15). */
    public final Button btnModifica = new Button("Modifica");
    /** Comando di eliminazione di una prenotazione singola (UC13). */
    public final Button btnEliminaSingola = new Button("Elimina prenotazione");
    /** Comando di eliminazione di una sola occorrenza di una serie (UC16). */
    public final Button btnEliminaOccorrenza = new Button("Elimina occorrenza");
    /** Comando di eliminazione delle occorrenze future di una serie (UC14). */
    public final Button btnEliminaSerie = new Button("Elimina occorrenze future");
    /** Comando che svuota i campi. */
    public final Button btnSvuota = new Button("Svuota campi");
    /** Filtro per aula. */
    public final ComboBox<Aula> cmbFiltroAula = new ComboBox<>();
    /** Filtro per docente. */
    public final ComboBox<Docente> cmbFiltroDocente = new ComboBox<>();
    /** Filtro per data. */
    public final DatePicker dpFiltroData = new DatePicker();
    /** Comando che applica i filtri (UC12). */
    public final Button btnFiltra = new Button("Filtra");
    /** Comando che toglie i filtri. */
    public final Button btnAzzeraFiltri = new Button("Azzera filtri");
    /** Elenco delle prenotazioni. */
    public final TableView<Prenotazione> tabella = UiUtil.creaTabellaPrenotazioni();

    /** @brief Costruisce la vista disponendo i componenti. */
    public PrenotazioneView() {
        super(14);
        setPadding(new Insets(18));
        getStyleClass().add("vista");

        cmbTipo.getItems().setAll(TipoAttivita.values());
        cmbAula.setPromptText("Scegli l'aula");
        cmbDocente.setPromptText("Scegli il docente");
        cmbTipo.setPromptText("Scegli il tipo");
        txtDenominazione.setPromptText("es. Ingegneria del Software");
        txtOraInizio.setPromptText("HH:mm");
        txtOraFine.setPromptText("HH:mm");
        dpData.setEditable(false);
        dpFineSerie.setEditable(false);
        dpFiltroData.setEditable(false);
        dpData.setPromptText("Scegli la data");
        dpFineSerie.setPromptText("Data finale");
        cmbFiltroAula.setPromptText("Tutte le aule");
        cmbFiltroDocente.setPromptText("Tutti i docenti");
        dpFiltroData.setPromptText("Tutte le date");

        GridPane modulo = UiUtil.creaModulo();
        UiUtil.aggiungiCampo(modulo, "Aula", cmbAula, 0, 0);
        UiUtil.aggiungiCampo(modulo, "Docente", cmbDocente, 1, 0);
        UiUtil.aggiungiCampo(modulo, "Tipo di attività", cmbTipo, 0, 1);
        UiUtil.aggiungiCampo(modulo, "Denominazione", txtDenominazione, 1, 1);
        UiUtil.aggiungiCampo(modulo, "Data", dpData, 0, 2);
        UiUtil.aggiungiCampo(modulo, "Ora di inizio", txtOraInizio, 1, 2);
        UiUtil.aggiungiCampo(modulo, "Ora di fine", txtOraFine, 0, 3);
        dpFineSerie.setMaxWidth(Double.MAX_VALUE);
        modulo.add(chkRicorrente, 2, 3);
        modulo.add(dpFineSerie, 3, 3);

        btnRegistra.getStyleClass().add("principale");
        btnEliminaSingola.getStyleClass().add("pericolo");
        btnEliminaOccorrenza.getStyleClass().add("pericolo");
        btnEliminaSerie.getStyleClass().add("pericolo");
        HBox comandi = new HBox(10, btnRegistra, btnModifica, btnSvuota,
                btnEliminaSingola, btnEliminaOccorrenza, btnEliminaSerie);

        HBox.setHgrow(cmbFiltroAula, Priority.ALWAYS);
        HBox.setHgrow(cmbFiltroDocente, Priority.ALWAYS);
        cmbFiltroAula.setMaxWidth(Double.MAX_VALUE);
        cmbFiltroDocente.setMaxWidth(Double.MAX_VALUE);
        HBox filtri = new HBox(10, cmbFiltroAula, cmbFiltroDocente, dpFiltroData, btnFiltra, btnAzzeraFiltri);

        VBox.setVgrow(tabella, Priority.ALWAYS);
        VBox elenco = UiUtil.creaSezione("Prenotazioni", filtri, tabella);
        VBox.setVgrow(elenco, Priority.ALWAYS);

        getChildren().addAll(UiUtil.creaSezione("Dati della prenotazione", modulo, comandi),
                elenco);
    }
}
