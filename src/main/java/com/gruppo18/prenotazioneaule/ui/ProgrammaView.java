package com.gruppo18.prenotazioneaule.ui;

import com.gruppo18.prenotazioneaule.model.Aula;
import com.gruppo18.prenotazioneaule.model.Docente;
import com.gruppo18.prenotazioneaule.model.PeriodoProgramma;
import com.gruppo18.prenotazioneaule.model.Prenotazione;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * @brief Vista dell'area "Programma" (UC17).
 *
 * @details Contiene le scelte di aula, docente, periodo e giorno di riferimento, i comandi per
 * mostrare il programma di un'aula o di un docente e per esportarlo, il titolo del programma
 * mostrato e l'elenco delle prenotazioni. Non contiene logica: i componenti sono pubblici e
 * vengono collegati ai service da ProgrammaController.
 */
public class ProgrammaView extends VBox {

    /** Scelta dell'aula. */
    public final ComboBox<Aula> cmbAula = new ComboBox<>();
    /** Scelta del docente. */
    public final ComboBox<Docente> cmbDocente = new ComboBox<>();
    /** Scelta del periodo, giornaliero o settimanale. */
    public final ComboBox<PeriodoProgramma> cmbPeriodo = new ComboBox<>();
    /** Selezione del giorno di riferimento. */
    public final DatePicker dpGiorno = new DatePicker();
    /** Comando che mostra il programma dell'aula scelta. */
    public final Button btnMostraAula = new Button("Mostra programma dell'aula");
    /** Comando che mostra il programma del docente scelto. */
    public final Button btnMostraDocente = new Button("Mostra programma del docente");
    /** Comando che esporta su file il programma mostrato. */
    public final Button btnEsporta = new Button("Esporta su file");
    /** Titolo del programma mostrato. */
    public final Label lblTitolo = new Label();
    /** Elenco delle prenotazioni del programma. */
    public final TableView<Prenotazione> tabella = UiUtil.creaTabellaPrenotazioni();

    /** @brief Costruisce la vista disponendo i componenti. */
    public ProgrammaView() {
        super(14);
        setPadding(new Insets(18));
        getStyleClass().add("vista");

        cmbPeriodo.getItems().setAll(PeriodoProgramma.values());
        cmbPeriodo.setValue(PeriodoProgramma.GIORNALIERO);
        cmbAula.setPromptText("Scegli l'aula");
        cmbDocente.setPromptText("Scegli il docente");
        dpGiorno.setEditable(false);
        dpGiorno.setPromptText("Scegli il giorno");

        GridPane modulo = UiUtil.creaModulo();
        UiUtil.aggiungiCampo(modulo, "Aula", cmbAula, 0, 0);
        UiUtil.aggiungiCampo(modulo, "Docente", cmbDocente, 1, 0);
        UiUtil.aggiungiCampo(modulo, "Periodo", cmbPeriodo, 0, 1);
        UiUtil.aggiungiCampo(modulo, "Giorno di riferimento", dpGiorno, 1, 1);

        btnMostraAula.getStyleClass().add("principale");
        btnMostraDocente.getStyleClass().add("principale");
        HBox comandi = new HBox(10, btnMostraAula, btnMostraDocente);

        VBox.setVgrow(tabella, Priority.ALWAYS);
        lblTitolo.getStyleClass().add("sottotitolo");
        HBox barra = new HBox(10, lblTitolo, btnEsporta);
        barra.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(lblTitolo, Priority.ALWAYS);
        lblTitolo.setMaxWidth(Double.MAX_VALUE);
        VBox elenco = UiUtil.creaSezione("Programma", barra, tabella);
        VBox.setVgrow(elenco, Priority.ALWAYS);

        getChildren().addAll(UiUtil.creaSezione("Che cosa mostrare", modulo, comandi),
                elenco);
    }
}

