package com.gruppo18.prenotazioneaule.ui;

import com.gruppo18.prenotazioneaule.model.Aula;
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
 * @brief Vista dell'area "Aule" (IU01, IU02).
 *
 * @details Contiene i campi per inserire o modificare i dati di un'aula, i comandi, i campi di
 * ricerca e l'elenco delle aule. Non contiene logica: i componenti sono pubblici e vengono
 * collegati ai service da AulaController.
 */
public class AulaView extends VBox {

    /** Campo del codice. */
    public final TextField txtCodice = new TextField();
    /** Campo del nome. */
    public final TextField txtNome = new TextField();
    /** Campo dell'edificio. */
    public final TextField txtEdificio = new TextField();
    /** Campo del piano. */
    public final TextField txtPiano = new TextField();
    /** Campo della capienza. */
    public final TextField txtCapienza = new TextField();
    /** Comando di registrazione (UC1). */
    public final Button btnRegistra = new Button("Registra");
    /** Comando di modifica dell'aula selezionata (UC2). */
    public final Button btnModifica = new Button("Modifica");
    /** Comando di eliminazione dell'aula selezionata (UC3). */
    public final Button btnElimina = new Button("Elimina");
    /** Comando che svuota i campi. */
    public final Button btnSvuota = new Button("Svuota campi");
    /** Campo di ricerca per nome. */
    public final TextField txtCercaNome = new TextField();
    /** Campo di ricerca per codice. */
    public final TextField txtCercaCodice = new TextField();
    /** Campo di ricerca per capienza minima. */
    public final TextField txtCercaCapienza = new TextField();
    /** Comando di ricerca (UC4). */
    public final Button btnCerca = new Button("Cerca");
    /** Comando che mostra tutte le aule. */
    public final Button btnMostraTutte = new Button("Mostra tutte");
    /** Elenco delle aule. */
    public final TableView<Aula> tabella = new TableView<>();

    /** @brief Costruisce la vista disponendo i componenti. */
    public AulaView() {
        super(14);
        setPadding(new Insets(18));
        getStyleClass().add("vista");

        txtCodice.setPromptText("es. A101");
        txtNome.setPromptText("es. Aula Magna");
        txtEdificio.setPromptText("es. Edificio F");
        txtPiano.setPromptText("es. 1");
        txtCapienza.setPromptText("es. 120");
        GridPane modulo = UiUtil.creaModulo();
        UiUtil.aggiungiCampo(modulo, "Codice", txtCodice, 0, 0);
        UiUtil.aggiungiCampo(modulo, "Nome", txtNome, 1, 0);
        UiUtil.aggiungiCampo(modulo, "Edificio", txtEdificio, 0, 1);
        UiUtil.aggiungiCampo(modulo, "Piano", txtPiano, 1, 1);
        UiUtil.aggiungiCampo(modulo, "Capienza", txtCapienza, 0, 2);

        btnRegistra.getStyleClass().add("principale");
        btnElimina.getStyleClass().add("pericolo");
        HBox comandi = new HBox(10, btnRegistra, btnModifica, btnSvuota, btnElimina);

        txtCercaNome.setPromptText("Nome");
        txtCercaCodice.setPromptText("Codice");
        txtCercaCapienza.setPromptText("Capienza minima");
        HBox.setHgrow(txtCercaNome, Priority.ALWAYS);
        HBox.setHgrow(txtCercaCodice, Priority.ALWAYS);
        HBox.setHgrow(txtCercaCapienza, Priority.ALWAYS);
        HBox ricerca = new HBox(10, txtCercaNome, txtCercaCodice, txtCercaCapienza, btnCerca, btnMostraTutte);

        tabella.getColumns().add(UiUtil.<Aula>creaColonna("Codice", a -> a.getCodice()));
        tabella.getColumns().add(UiUtil.<Aula>creaColonna("Nome", a -> a.getNome()));
        tabella.getColumns().add(UiUtil.<Aula>creaColonna("Edificio", a -> a.getEdificio()));
        tabella.getColumns().add(UiUtil.<Aula>creaColonna("Piano", a -> String.valueOf(a.getPiano())));
        tabella.getColumns().add(UiUtil.<Aula>creaColonna("Capienza", a -> String.valueOf(a.getCapienza())));
        tabella.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabella.setPlaceholder(new Label("Nessuna aula da mostrare"));
        VBox.setVgrow(tabella, Priority.ALWAYS);
        VBox elenco = UiUtil.creaSezione("Elenco delle aule", tabella);
        VBox.setVgrow(elenco, Priority.ALWAYS);

        getChildren().addAll(UiUtil.creaSezione("Dati dell'aula", modulo, comandi),
                UiUtil.creaSezione("Ricerca", ricerca),
                elenco);
    }
}
