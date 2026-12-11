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
