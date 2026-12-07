package com.gruppo18.prenotazioneaule.ui;

import com.gruppo18.prenotazioneaule.service.DocenteService;
import javafx.scene.Node;

/**
 * @brief Controller dell'area "Docenti" (UC5, UC6, UC7, UC8).
 *
 * @details Riceve le richieste dell'Amministratore sui docenti (registrazione, modifica,
 * eliminazione, ricerca) e le inoltra a DocenteService. Mostra l'elenco ordinato per cognome e
 * nome e il numero totale. Non contiene logica di business: comunica l'esito o il messaggio
 * d'errore (NF04). Prima di eliminare avvisa che verranno cancellate anche tutte le prenotazioni
 * del docente e chiede conferma (UC7 2a).
 *
 * @par Requisiti coperti
 * FI05-FI08, IU03.
 */
public class DocenteController {

    /** Service della logica di business sui docenti. */
    private final DocenteService docenteService;

    /**
     * @brief Crea il controller e carica l'elenco dei docenti.
     * @param docenteService service dei docenti
     */
    public DocenteController(DocenteService docenteService) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Restituisce la vista dell'area Docenti.
     * @return l'elemento radice della vista
     */
    public Node getView() {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Rilegge l'elenco ordinato dei docenti e il conteggio totale (UC8).
     * @details Chiamato dopo ogni modifica e quando l'Amministratore torna in quest'area.
     */
    public void aggiorna() {
        throw new UnsupportedOperationException("TODO");
    }

    /** @brief Gestisce la richiesta di registrare un nuovo docente (UC5). */
    private void onRegistra() {
        throw new UnsupportedOperationException("TODO");
    }

    /** @brief Gestisce la richiesta di modificare il docente selezionato (UC6). */
    private void onModifica() {
        throw new UnsupportedOperationException("TODO");
    }

    /** @brief Gestisce la richiesta di eliminare il docente selezionato e le sue prenotazioni, dopo conferma (UC7). */
    private void onElimina() {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Gestisce la ricerca dei docenti per cognome o e-mail (UC8).
     * @details Se nessun docente corrisponde comunica che non ci sono corrispondenze.
     */
    private void onCerca() {
        throw new UnsupportedOperationException("TODO");
    }
}