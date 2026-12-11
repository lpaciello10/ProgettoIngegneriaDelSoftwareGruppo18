
package com.gruppo18.prenotazioneaule.exceptions;

/**
 * @brief Segnala un problema di lettura o scrittura dei file (NF04, NF05).
 *
 * @details Viene lanciata quando un file di archivio non è leggibile o è malformato, quando il
 * salvataggio fallisce o quando l'esportazione del programma non riesce (UC17 flusso 4a).
 * L'ultimo stato valido dell'archivio su file resta integro.
 */
public class PersistenceException extends RuntimeException {

    /** Versione di serializzazione. */
    private static final long serialVersionUID = 1L;

    /**
     * @brief Crea l'eccezione con la causa originale.
     * @param messaggio descrizione comprensibile all'utente del problema di accesso al file
     * @param causa     eccezione di basso livello che ha provocato l'errore, può essere null
     */
    public PersistenceException(String messaggio, Throwable causa) {
        super(messaggio, causa);
    }
}