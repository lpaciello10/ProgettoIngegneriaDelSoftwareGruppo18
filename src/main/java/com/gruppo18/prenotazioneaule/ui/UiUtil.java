package com.gruppo18.prenotazioneaule.ui;

import com.gruppo18.prenotazioneaule.exceptions.ValidationException;
import com.gruppo18.prenotazioneaule.model.Prenotazione;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * @brief Funzioni di utilità condivise dai controller e dalle viste.
 *
 * @details Raccoglie la comunicazione dei messaggi all'Amministratore (NF04), la conversione
 * dei testi inseriti (ore e numeri), alcuni aiuti per tabelle ed elenchi a scelta e per
 * l'impaginazione delle viste (titoli, sezioni, moduli), per non duplicare codice nelle classi
 * dell'interfaccia. L'aspetto grafico è definito nel foglio di stile stile.css, che le viste
 * richiamano con le classi di stile "sezione", "principale" e "pericolo".
 */
public final class UiUtil {

    /** Classe di utilità: non istanziabile. */
    private UiUtil() {
    }

    /**
     * @brief Mostra una finestra con un messaggio di errore comprensibile (NF04).
     * @param messaggio testo da comunicare
     */
    public static void mostraErrore(String messaggio) {
        Alert alert = new Alert(Alert.AlertType.ERROR, messaggio);
        alert.setTitle("Errore");
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    /**
     * @brief Mostra una finestra con un'informazione (per esempio l'esito di un'esportazione).
     * @param messaggio testo da comunicare
     */
    public static void mostraInformazione(String messaggio) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, messaggio);
        alert.setTitle("Informazione");
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    /**
     * @brief Chiede conferma all'Amministratore prima di un'operazione distruttiva.
     * @param domanda testo della domanda
     * @return true se l'Amministratore conferma, false se annulla (flussi 2a di UC3, UC7, UC13, UC14, UC16)
     */
    public static boolean chiediConferma(String domanda) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, domanda, ButtonType.OK, ButtonType.CANCEL);
        alert.setTitle("Conferma");
        alert.setHeaderText(null);
        Optional<ButtonType> risposta = alert.showAndWait();
        return risposta.isPresent() && risposta.get() == ButtonType.OK;
    }


    /**
     * @brief Converte un testo inserito in un'ora nel formato HH:mm.
     * @param testo testo inserito
     * @param nomeCampo nome del dato, usato nel messaggio d'errore
     * @return l'ora corrispondente
     * @throws ValidationException se il testo è vuoto o non è un'ora valida
     */
    public static LocalTime leggiOra(String testo, String nomeCampo) {
        if (testo == null || testo.trim().isEmpty()) {
            throw new ValidationException("Il campo \"" + nomeCampo + "\" è obbligatorio.");
        }
        try {
            return LocalTime.parse(testo.trim());
        } catch (DateTimeParseException ex) {
            throw new ValidationException("Il campo \"" + nomeCampo + "\" deve essere un'ora nel formato HH:mm.");
        }
    }


    /**
     * @brief Converte un testo inserito in un numero intero.
     * @param testo testo inserito
     * @param nomeCampo nome del dato, usato nel messaggio d'errore
     * @return il numero corrispondente
     * @throws ValidationException se il testo è vuoto o non è un intero
     */
    public static int leggiIntero(String testo, String nomeCampo) {
        if (testo == null || testo.trim().isEmpty()) {
            throw new ValidationException("Il campo \"" + nomeCampo + "\" è obbligatorio.");
        }
        try {
            return Integer.parseInt(testo.trim());
        } catch (NumberFormatException ex) {
            throw new ValidationException("Il campo \"" + nomeCampo + "\" deve essere un numero intero.");
        }
    }
            /**
     * @brief Converte un testo facoltativo in un numero intero.
     * @param testo testo inserito, anche vuoto
     * @param nomeCampo nome del dato, usato nel messaggio d'errore
     * @return il numero corrispondente, oppure null se il testo è vuoto
     * @throws ValidationException se il testo non è vuoto e non è un intero
     */
    public static Integer  leggiInteroFacoltativo(String testo, String nomeCampo) {
        if (testo == null || testo.trim().isEmpty()) {
            return null;
        }
        return leggiIntero(testo, nomeCampo);
    }
        /**
     * @brief Crea una colonna di tabella che mostra un testo ricavato da ogni elemento.
     * @param titolo intestazione della colonna
     * @param valore funzione che dato un elemento restituisce il testo da mostrare
     * @param <T> tipo degli elementi della tabella
     * @return la colonna pronta da aggiungere alla tabella
     */
    public static <T> TableColumn<T, String> creaColonna(String titolo, Function<T, String> valore) {
        TableColumn<T, String> colonna = new TableColumn<>(titolo);
        colonna.setCellValueFactory(cella -> new SimpleStringProperty(valore.apply(cella.getValue())));
        return colonna;
    }
        /**
     * @brief Sostituisce gli elementi di un elenco a scelta mantenendo la scelta già fatta.
     * @param elenco elenco a scelta da aggiornare
     * @param elementi nuovi elementi
     * @param <T> tipo degli elementi
     * @post se l'elemento prima selezionato è ancora tra i nuovi elementi resta selezionato
     */
    public static <T> void aggiornaElenco(ComboBox<T> elenco, List<T> elementi) {
        T scelto = elenco.getValue();
        elenco.getItems().setAll(elementi);
        if (scelto != null && elementi.contains(scelto)) {
            elenco.setValue(scelto);
        } else {
            elenco.setValue(null);
        }
    }
    /**
     * @brief Crea la tabella che elenca le prenotazioni, usata in più aree dell'interfaccia.
     * @return la tabella vuota, con le colonne Data, Orario, Aula, Docente, Tipo, Denominazione e Serie
     */
    public static TableView<Prenotazione> creaTabellaPrenotazioni() {
        TableView<Prenotazione> tabella = new TableView<>();
        tabella.getColumns().add(creaColonna("Data", (Prenotazione p) -> p.getData().toString()));
        tabella.getColumns().add(creaColonna("Orario",
                (Prenotazione p) -> p.getOraInizio() + " - " + p.getOraFine()));
        tabella.getColumns().add(creaColonna("Aula", (Prenotazione p) -> p.getAula().toString()));
        tabella.getColumns().add(creaColonna("Docente", (Prenotazione p) -> p.getDocente().toString()));
        tabella.getColumns().add(creaColonna("Tipo", (Prenotazione p) -> p.getTipoAttivita().toString()));
        tabella.getColumns().add(creaColonna("Denominazione", (Prenotazione p) -> p.getDenominazione()));
        tabella.getColumns().add(creaColonna("Serie",
                (Prenotazione p) -> p.isRicorrente() ? "Ricorrente" : "Singola"));
        tabella.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabella.setPlaceholder(new Label("Nessuna prenotazione da mostrare"));
        return tabella;
    }
    
    /**
     * @brief Crea una sezione di una vista: un riquadro con un'intestazione e i componenti dati.
     * @param titolo intestazione della sezione
     * @param contenuto componenti da inserire nel riquadro, nell'ordine
     * @return il riquadro con la classe di stile "sezione"
     */
    public static VBox creaSezione(String titolo, Node... contenuto) {
        Label intestazione = new Label(titolo);
        intestazione.getStyleClass().add("sezione-titolo");
        VBox sezione = new VBox(10, intestazione);
        sezione.getStyleClass().add("sezione");
        sezione.getChildren().addAll(contenuto);
        return sezione;
    }
    /**
     * @brief Crea un modulo a quattro colonne: etichetta, campo, etichetta, campo.
     * @return la griglia vuota; i campi occupano lo spazio disponibile
     * @see #aggiungiCampo(GridPane, String, Region, int, int)
     */
    public static GridPane creaModulo() {
        GridPane modulo = new GridPane();
        modulo.setHgap(12);
        modulo.setVgap(10);
        for (int i = 0; i < 4; i++) {
            ColumnConstraints colonna = new ColumnConstraints();
            if (i % 2 == 0) {
                colonna.setMinWidth(130);
            } else {
                colonna.setHgrow(Priority.ALWAYS);
            }
            modulo.getColumnConstraints().add(colonna);
        }
        return modulo;
    } 
    /**
     * @brief Aggiunge a un modulo un campo preceduto dalla sua etichetta.
     * @param modulo griglia creata con creaModulo()
     * @param etichetta testo da mostrare davanti al campo
     * @param campo componente di input, che viene allargato alla colonna
     * @param coppia 0 per la coppia di sinistra, 1 per quella di destra
     * @param riga numero di riga, a partire da 0
     */
    public static void aggiungiCampo(GridPane modulo, String etichetta, Region campo, int coppia, int riga) {
        campo.setMaxWidth(Double.MAX_VALUE);
        modulo.add(new Label(etichetta), 2 * coppia, riga);
        modulo.add(campo, 2 * coppia + 1, riga);
    }
}