package com.gruppo18.prenotazioneaule.ui;

import com.gruppo18.prenotazioneaule.exceptions.ConflictException;
import com.gruppo18.prenotazioneaule.exceptions.PersistenceException;
import com.gruppo18.prenotazioneaule.exceptions.ValidationException;
import com.gruppo18.prenotazioneaule.model.Aula;
import com.gruppo18.prenotazioneaule.service.AulaService;
import java.util.List;

/**
 * @brief Controller dell'area "Aule" (UC1, UC2, UC3, UC4).
 *
 * @details Collega AulaView ad AulaService: legge i dati inseriti dall'Amministratore, chiama il
 * service e comunica l'esito. Non contiene logica di business: intercetta ValidationException,
 * ConflictException e PersistenceException e ne mostra il messaggio (NF04). Prima di eliminare
 * chiede conferma (UC3 2a). Quando si seleziona un'aula nell'elenco i suoi dati compaiono nei
 * campi, e i comandi di modifica ed eliminazione sono abilitati solo se c'è una selezione.
 *
 * @par Requisiti coperti
 * FI01-FI04, IU01 (ricerca per codice), IU02 (elenco aule).
 */
public class AulaController {

    /** Service della logica di business sulle aule. */
    private final AulaService aulaService;
    /** Vista controllata. */
    private final AulaView view;

    /**
     * @brief Crea il controller, collega i comandi della vista e carica l'elenco delle aule.
     * @param aulaService service delle aule
     * @param view        vista dell'area Aule
     */
    public AulaController(AulaService aulaService, AulaView view) {
        this.aulaService = aulaService;
        this.view = view;

        view.btnModifica.disableProperty().bind(view.tabella.getSelectionModel().selectedItemProperty().isNull());
        view.btnElimina.disableProperty().bind(view.tabella.getSelectionModel().selectedItemProperty().isNull());

        view.btnRegistra.setOnAction(event -> onRegistra());
        view.btnModifica.setOnAction(event -> onModifica());
        view.btnElimina.setOnAction(event -> onElimina());
        view.btnSvuota.setOnAction(event -> svuotaCampi());
        view.btnCerca.setOnAction(event -> onCerca());
        view.btnMostraTutte.setOnAction(event -> aggiorna());
        view.tabella.getSelectionModel().selectedItemProperty()
                .addListener((osservato, vecchia, nuova) -> mostraNeiCampi(nuova));

        aggiorna();
    }

    /**
     * @brief Rilegge l'elenco completo delle aule dal service e lo mostra.
     * @details Chiamato dopo ogni modifica e quando l'Amministratore chiede di vedere tutte le aule.
     */
    public Node getView() {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Rilegge l'elenco delle aule dal service e aggiorna ciò che viene mostrato.
     * @details Chiamato dopo ogni modifica e quando l'Amministratore torna in quest'area.
     */
    public void aggiorna() {
        throw new UnsupportedOperationException("TODO");
    }

    /** @brief Gestisce la richiesta di registrare una nuova aula (UC1). */
    private void onRegistra() {
        throw new UnsupportedOperationException("TODO");
    }

    /** @brief Gestisce la richiesta di modificare l'aula selezionata (UC2). */
    private void onModifica() {
        throw new UnsupportedOperationException("TODO");
    }

    /** @brief Gestisce la richiesta di eliminare l'aula selezionata, dopo conferma (UC3). */
    private void onElimina() {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Gestisce la ricerca delle aule per nome, codice e capienza minima (UC4).
     * @details Se nessuna aula corrisponde comunica che non ci sono corrispondenze (UC4 4a).
     */
    private void onCerca() {
        throw new UnsupportedOperationException("TODO");
    }
}