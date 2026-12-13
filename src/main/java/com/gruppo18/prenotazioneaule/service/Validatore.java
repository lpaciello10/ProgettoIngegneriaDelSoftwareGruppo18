package com.gruppo18.prenotazioneaule.service;

import com.gruppo18.prenotazioneaule.exceptions.ValidationException;
import java.time.LocalTime;

/**
 * @brief Controlli di validazione dei dati condivisi dai service (VC07).
 *
 * @details Raccoglie in un solo punto i controlli ripetuti in più casi d'uso, evitando
 * duplicazioni. Tutti i metodi lanciano ValidationException con un messaggio che indica
 * il campo da correggere.
 */
public final class Validatore {

    /** Classe di utilità: non istanziabile. */
    private Validatore() {
    }

    /**
     * @brief Controlla che un testo obbligatorio non sia vuoto né composto da soli spazi.
     * @param valore    testo da controllare
     * @param nomeCampo nome del campo, usato nel messaggio d'errore
     * @return il testo senza spazi iniziali e finali
     * @throws ValidationException se il testo è null, vuoto o composto da soli spazi
     */
    public static String richiediTesto(String valore, String nomeCampo) {
        if (valore == null || valore.trim().isEmpty()) {
            throw new ValidationException("Il campo \"" + nomeCampo + "\" è obbligatorio. ");
        }
        return valore.trim();
    }

    /**
     * @brief Controlla che un numero sia maggiore di zero (per esempio la capienza).
     * @param valore    numero da controllare
     * @param nomeCampo nome del campo, usato nel messaggio d'errore
     * @throws ValidationException se @p valore è minore o uguale a zero
     */
    public static void richiediPositivo(int valore, String nomeCampo) {
        if (valore <= 0) {
            throw new ValidationException("Il campo \"" + nomeCampo + "\" deve essere maggiore di zero. ");
        }
    }

    /**
     * @brief Controlla che un oggetto obbligatorio sia stato selezionato o inserito.
     * @param valore    oggetto da controllare (aula, docente, data, tipo di attività...)
     * @param nomeCampo nome del campo, usato nel messaggio d'errore
     * @throws ValidationException se @p valore è null
     */
    public static void richiediPresente(Object valore, String nomeCampo) {
        if (valore == null) {
            throw new ValidationException("Il campo \"" + nomeCampo + "\" è obbligatorio. ");
        }
    }

    /**
     * @brief Controlla che l'ora di inizio preceda strettamente l'ora di fine.
     * @param inizio ora di inizio
     * @param fine   ora di fine
     * @throws ValidationException se un'ora è null oppure @p inizio non precede @p fine
     */
    public static void richiediIntervallo(LocalTime inizio, LocalTime fine) {
        richiediPresente(inizio, "Ora di inizio");
        richiediPresente(fine, "Ora di fine");
        if(inizio.isBefore(fine)) {
            throw new ValidationException("L'ora di inizio deve precedere l'ora di fine.");
        }
    }
}
