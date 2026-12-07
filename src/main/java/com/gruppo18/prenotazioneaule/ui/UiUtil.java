package com.gruppo18.prenotazioneaule.ui;

import com.gruppo18.prenotazioneaule.exceptions.ValidationException;
import java.time.LocalTime;

/**
 * @brief Funzioni di utilità condivise dai controller.
 *
 * @details Raccoglie la comunicazione dei messaggi all'Amministratore (NF04) e la conversione
 * dei dati inseriti (ore e numeri), per non duplicare codice nei controller.
 */
public final class UiUtil {

    /** Classe di utilità: non istanziabile. */
    private UiUtil() {
    }

    /**
     * @brief Comunica all'Amministratore un messaggio di errore comprensibile (NF04).
     * @param messaggio testo da comunicare
     */
    public static void mostraErrore(String messaggio) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Comunica all'Amministratore un'informazione (per esempio l'esito di un'esportazione).
     * @param messaggio testo da comunicare
     */
    public static void mostraInformazione(String messaggio) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Chiede conferma all'Amministratore prima di un'operazione distruttiva.
     * @param domanda testo della domanda
     * @return true se l'Amministratore conferma, false se annulla (flussi 2a di UC3, UC7, UC13, UC14, UC16)
     */
    public static boolean chiediConferma(String domanda) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Converte un testo inserito in un'ora nel formato HH:mm.
     * @param testo testo inserito
     * @param nomeCampo nome del dato, usato nel messaggio d'errore
     * @return l'ora corrispondente
     * @throws ValidationException se il testo non è un'ora valida
     */
    public static LocalTime leggiOra(String testo, String nomeCampo) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Converte un testo inserito in un numero intero.
     * @param testo testo inserito
     * @param nomeCampo nome del dato, usato nel messaggio d'errore
     * @return il numero corrispondente
     * @throws ValidationException se il testo non è un intero
     */
    public static int leggiIntero(String testo, String nomeCampo) {
        throw new UnsupportedOperationException("TODO");
    }
}