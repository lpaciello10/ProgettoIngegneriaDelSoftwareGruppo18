package com.gruppo18.prenotazioneaule.ui;

import com.gruppo18.prenotazioneaule.service.AulaService;
import javafx.scene.Node;

/**
 * @brief Controller dell'area "Aule" (UC1, UC2, UC3, UC4).
 *
 * @details Riceve le richieste dell'Amministratore sulle aule (registrazione, modifica,
 * eliminazione, ricerca), le inoltra ad AulaService e comunica l'esito. Non contiene logica di
 * business: intercetta ValidationException, ConflictException e PersistenceException e ne
 * comunica il messaggio (NF04). Prima di eliminare chiede conferma (UC3 2a).
 *
 * @par Requisiti coperti
 * FI01-FI04, IU01 (ricerca per codice), IU02 (elenco aule).
 */
public class AulaController {

    /** Service della logica di business sulle aule. */
    private final AulaService aulaService;

    /**
     * @brief Crea il controller e carica l'elenco delle aule.
     * @param aulaService service delle aule
     */
    public AulaController(AulaService aulaService) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Restituisce la vista dell'area Aule.
     * @return l'elemento radice della vista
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
