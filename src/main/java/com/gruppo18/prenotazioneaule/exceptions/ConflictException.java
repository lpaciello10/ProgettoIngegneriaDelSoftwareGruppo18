
package com.gruppo18.prenotazioneaule.exceptions;

/**
 * @brief Segnala un conflitto tra l'operazione richiesta e i dati già presenti.
 *
 * @details Viene lanciata quando:
 * - il codice di un'aula è già assegnato a un'altra aula (VC01);
 * - l'e-mail di un docente è già assegnata a un altro docente (VC02);
 * - un docente risulterebbe responsabile di due prenotazioni sovrapposte (VC03);
 * - un'aula risulterebbe assegnata a due prenotazioni sovrapposte (VC08);
 * - almeno un'occorrenza di una serie è in conflitto: l'intera serie è rifiutata (VC05);
 * - si tenta di eliminare un'aula che ha prenotazioni associate (FI03, UC3 flusso 3a);
 * - non esistono occorrenze future da cancellare in una serie (UC14 flusso 3a).
 */
public class ConflictException extends RuntimeException {

    /** Versione di serializzazione. */
    private static final long serialVersionUID = 1L;

    /**
     * @brief Crea l'eccezione.
     * @param messaggio spiegazione comprensibile all'utente del conflitto rilevato
     */
    public ConflictException(String messaggio) {
        super(messaggio);
    }
}