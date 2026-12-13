package com.gruppo18.prenotazioneaule.service;

import com.gruppo18.prenotazioneaule.exceptions.ConflictException;
import com.gruppo18.prenotazioneaule.exceptions.PersistenceException;
import com.gruppo18.prenotazioneaule.exceptions.ValidationException;
import com.gruppo18.prenotazioneaule.model.Docente;
import com.gruppo18.prenotazioneaule.persistence.Archivio;
import java.util.List;

/**
 * @brief Logica di business per la gestione dei docenti (UC5-UC8).
 *
 * @details Valida i dati (VC07), garantisce l'unicità dell'e-mail istituzionale (VC02),
 * elimina a cascata le prenotazioni di un docente cancellato (VC06) e salva l'archivio dopo
 * ogni modifica (NF03). Come per le aule, la modifica non richiede di aggiornare le prenotazioni.
 *
 * @par Requisiti coperti
 * FI05-FI08, IU03, VC02, VC06, VC07.
 */
public class DocenteService {

    /** Archivio condiviso dei dati. */
    private final Archivio archivio;

    /**
     * @brief Crea il service.
     * @param archivio archivio condiviso con gli altri service
     */
    public DocenteService(Archivio archivio) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Registra un nuovo docente (UC5).
     * @param nome    nome, non vuoto
     * @param cognome cognome, non vuoto
     * @param email   e-mail istituzionale, non vuota
     * @return il docente registrato
     * @throws ValidationException  se un campo è vuoto o composto da soli spazi (UC5 4a)
     * @throws ConflictException    se l'e-mail è già assegnata a un altro docente (UC5 4a)
     * @throws PersistenceException se il salvataggio fallisce
     * @post il docente è presente nell'archivio e su file, selezionabile per le prenotazioni
     */
    public Docente registraDocente(String nome, String cognome, String email) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Modifica i dati di un docente esistente (UC6).
     *
     * @details Tutti i controlli sono fatti prima di toccare l'oggetto: in caso di errore i dati
     * precedenti restano invariati. La nuova e-mail può coincidere con quella attuale.
     *
     * @param docente docente da modificare, presente nell'archivio
     * @param nome    nuovo nome, non vuoto
     * @param cognome nuovo cognome, non vuoto
     * @param email   nuova e-mail istituzionale, non vuota
     * @return lo stesso docente, aggiornato
     * @throws ValidationException  se un dato non è valido o il docente non esiste (UC6 4a)
     * @throws ConflictException    se la nuova e-mail appartiene a un altro docente (UC6 4a)
     * @throws PersistenceException se il salvataggio fallisce
     * @post le prenotazioni già associate al docente restano collegate ad esso
     */
    public Docente modificaDocente(Docente docente, String nome, String cognome, String email) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Elimina un docente insieme a tutte le sue prenotazioni (UC7, VC06).
     *
     * @details Rimuove tutte le prenotazioni del docente, singole e ricorrenti, passate e
     * future, poi il docente. Gli intervalli delle prenotazioni future eliminate tornano
     * disponibili. La conferma dell'Amministratore (UC7 2a) è chiesta dall'interfaccia.
     *
     * @param docente docente da eliminare
     * @throws ValidationException  se il docente non esiste nell'archivio
     * @throws PersistenceException se il salvataggio fallisce
     * @post né il docente né le sue prenotazioni sono più nell'archivio
     */
    public void eliminaDocente(Docente docente) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Restituisce i docenti ordinati per cognome e poi per nome (UC8, IU03).
     * @return i docenti ordinati alfabeticamente, in una nuova lista
     */
    public List<Docente> getDocenti() {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Restituisce il numero totale di docenti registrati (UC8).
     * @return il conteggio dei docenti
     */
    public int contaDocenti() {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Cerca i docenti per cognome o e-mail istituzionale (UC8).
     *
     * @details La ricerca è per testo contenuto, senza distinguere maiuscole e minuscole. Se il
     * testo è null o vuoto restituisce tutti i docenti. Se nessun docente corrisponde il
     * risultato è una lista vuota (UC8 4a).
     *
     * @param testo testo da cercare
     * @return i docenti corrispondenti, ordinati per cognome e nome
     */
    public List<Docente> cercaDocenti(String testo) {
        throw new UnsupportedOperationException("TODO");
    }
}
