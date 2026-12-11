
package com.gruppo18.prenotazioneaule.exceptions;

/**
 * @brief Segnala dati non validi o riferimenti inesistenti.
 *
 * @details Viene lanciata quando:
 * - un campo obbligatorio è vuoto o composto da soli spazi (VC07);
 * - un valore numerico non è valido, per esempio una capienza non positiva (VC07);
 * - un intervallo temporale non è valido: ora di inizio non precedente all'ora di fine, o
 *   data finale della serie precedente alla data di inizio (VC07);
 * - l'aula o il docente di una prenotazione non esistono nell'archivio (VC04);
 * - l'operazione richiesta non è applicabile all'elemento (per esempio cancellare come
 *   "singola" una prenotazione che appartiene a una serie).
 *
 * @par Casi d'uso
 * Flussi alternativi 4a di UC1, UC2, UC5, UC6, UC9, UC10, UC11, UC15.
 */
public class ValidationException extends RuntimeException {

    /** Versione di serializzazione. */
    private static final long serialVersionUID = 1L;

    /**
     * @brief Crea l'eccezione.
     * @param messaggio spiegazione comprensibile all'utente di cosa correggere
     */
    public ValidationException(String messaggio) {
        super(messaggio);
    }
}
