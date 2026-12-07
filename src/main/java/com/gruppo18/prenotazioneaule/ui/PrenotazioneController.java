package com.gruppo18.prenotazioneaule.ui;

import com.gruppo18.prenotazioneaule.service.AulaService;
import com.gruppo18.prenotazioneaule.service.DocenteService;
import com.gruppo18.prenotazioneaule.service.PrenotazioneService;
import javafx.scene.Node;

/**
 * @brief Controller dell'area "Prenotazioni" (UC10-UC16).
 *
 * @details Riceve le richieste dell'Amministratore sulle prenotazioni: registrazione singola o
 * ricorrente, modifica di una prenotazione singola, consultazione filtrata per aula, docente e
 * data, eliminazione (prenotazione singola, singola occorrenza o occorrenze future di una serie).
 * Usa AulaService e DocenteService per ottenere le aule e i docenti tra cui scegliere. Ogni
 * eliminazione chiede conferma. Dopo un errore di salvataggio rilegge i dati, perché
 * l'Archivio ha ripristinato quelli precedenti.
 *
 * @par Requisiti coperti
 * BF02, BF03, FI10-FI16, IU04.
 */
public class PrenotazioneController {

    /** Service della logica di business sulle prenotazioni. */
    private final PrenotazioneService prenotazioneService;
    /** Service delle aule, usato per ottenere le aule tra cui scegliere. */
    private final AulaService aulaService;
    /** Service dei docenti, usato per ottenere i docenti tra cui scegliere. */
    private final DocenteService docenteService;

    /**
     * @brief Crea il controller e carica aule, docenti e prenotazioni.
     * @param prenotazioneService service delle prenotazioni
     * @param aulaService         service delle aule
     * @param docenteService      service dei docenti
     */
    public PrenotazioneController(PrenotazioneService prenotazioneService, AulaService aulaService,
                                  DocenteService docenteService) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Restituisce la vista dell'area Prenotazioni.
     * @return l'elemento radice della vista
     */
    public Node getView() {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Rilegge aule, docenti e prenotazioni.
     * @details Chiamato quando l'Amministratore torna in quest'area, perché aule e docenti
     * possono essere cambiati nelle altre aree.
     */
    public void aggiorna() {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Gestisce la richiesta di registrare una prenotazione singola o, se è richiesta la ricorrenza, una serie (UC10, UC11).
     * @details Per una serie comunica il numero di occorrenze registrate.
     */
    private void onRegistra() {
        throw new UnsupportedOperationException("TODO");
    }

    /** @brief Gestisce la richiesta di modificare la prenotazione singola selezionata (UC15). */
    private void onModifica() {
        throw new UnsupportedOperationException("TODO");
    }

    /** @brief Gestisce la richiesta di eliminare la prenotazione singola selezionata, dopo conferma (UC13). */
    private void onEliminaSingola() {
        throw new UnsupportedOperationException("TODO");
    }

    /** @brief Gestisce la richiesta di eliminare la singola occorrenza selezionata di una serie, dopo conferma (UC16). */
    private void onEliminaOccorrenza() {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Gestisce la richiesta di eliminare le occorrenze future della serie dell'occorrenza selezionata, dopo conferma (UC14).
     * @details Se la serie non ha occorrenze future informa l'Amministratore (UC14 3a).
     */
    private void onEliminaSerie() {
        throw new UnsupportedOperationException("TODO");
    }

    /** @brief Applica i filtri per aula, docente e data e aggiorna l'elenco mostrato (UC12). */
    private void onFiltra() {
        throw new UnsupportedOperationException("TODO");
    }

    /** @brief Toglie tutti i filtri e mostra tutte le prenotazioni. */
    private void onAzzeraFiltri() {
        throw new UnsupportedOperationException("TODO");
    }
}