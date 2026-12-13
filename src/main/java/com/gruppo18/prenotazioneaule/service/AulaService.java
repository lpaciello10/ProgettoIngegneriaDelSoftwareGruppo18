package com.gruppo18.prenotazioneaule.service;

import com.gruppo18.prenotazioneaule.exceptions.ConflictException;
import com.gruppo18.prenotazioneaule.exceptions.PersistenceException;
import com.gruppo18.prenotazioneaule.exceptions.ValidationException;
import com.gruppo18.prenotazioneaule.model.Aula;
import com.gruppo18.prenotazioneaule.persistence.Archivio;
import java.util.List;

/**
 * @brief Logica di business per la gestione delle aule (UC1-UC4).
 *
 * @details Valida i dati (VC07), garantisce l'unicità del codice (VC01), vieta l'eliminazione
 * di aule con prenotazioni associate (FI03) e, dopo ogni modifica, salva l'archivio (NF03).
 * Per la modifica non serve aggiornare le prenotazioni: referenziano l'oggetto Aula.
 *
 * @par Requisiti coperti
 * FI01-FI04, IU01, IU02, VC01, VC07.
 */
public class AulaService {

    /** Archivio condiviso dei dati. */
    private final Archivio archivio;

    /**
     * @brief Crea il service.
     * @param archivio archivio condiviso con gli altri service
     */
    public AulaService(Archivio archivio) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Registra una nuova aula (UC1).
     *
     * @details Valida i campi obbligatori e la capienza, verifica che il codice non esista già
     * (VC01), aggiunge l'aula all'archivio e lo salva.
     *
     * @param codice   codice identificativo, non vuoto
     * @param nome     nome dell'aula, non vuoto
     * @param edificio edificio, non vuoto
     * @param piano    piano dell'edificio
     * @param capienza capienza, maggiore di zero
     * @return l'aula registrata
     * @throws ValidationException  se un campo è vuoto o la capienza non è positiva (UC1 4a)
     * @throws ConflictException    se esiste già un'aula con lo stesso codice (UC1 4b)
     * @throws PersistenceException se il salvataggio fallisce
     * @post l'aula è presente nell'archivio e su file
     */
    public Aula registraAula(String codice, String nome, String edificio, int piano, int capienza) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Modifica i dati di un'aula esistente (UC2).
     *
     * @details Tutti i controlli sono fatti prima di toccare l'oggetto: in caso di errore i dati
     * precedenti restano invariati. Il nuovo codice può coincidere con quello attuale.
     *
     * @param aula     aula da modificare, presente nell'archivio
     * @param codice   nuovo codice, non vuoto
     * @param nome     nuovo nome, non vuoto
     * @param edificio nuovo edificio, non vuoto
     * @param piano    nuovo piano
     * @param capienza nuova capienza, maggiore di zero
     * @return la stessa aula, aggiornata
     * @throws ValidationException  se un dato non è valido o l'aula non esiste (UC2 4a)
     * @throws ConflictException    se il nuovo codice appartiene a un'altra aula (UC2 4a)
     * @throws PersistenceException se il salvataggio fallisce
     * @post le prenotazioni già associate all'aula restano collegate ad essa
     */
    public Aula modificaAula(Aula aula, String codice, String nome, String edificio,
                             int piano, int capienza) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Elimina un'aula senza prenotazioni (UC3).
     *
     * @details La conferma dell'Amministratore (UC3 2a) è chiesta dall'interfaccia prima di
     * chiamare questo metodo.
     *
     * @param aula aula da eliminare
     * @throws ValidationException  se l'aula non esiste nell'archivio
     * @throws ConflictException    se l'aula ha prenotazioni associate (UC3 3a, FI03)
     * @throws PersistenceException se il salvataggio fallisce
     */
    public void eliminaAula(Aula aula) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Restituisce tutte le aule registrate (UC4, IU02).
     * @return le aule ordinate per codice, in una nuova lista
     */
    public List<Aula> getAule() {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Cerca le aule per nome, codice identificativo e capienza minima (UC4, IU01).
     *
     * @details I criteri null o vuoti sono ignorati. Nome e codice si cercano come testo
     * contenuto, senza distinguere maiuscole e minuscole. I criteri indicati si combinano in AND.
     * Se nessuna aula corrisponde il risultato è una lista vuota (UC4 4a).
     *
     * @param nome           testo contenuto nel nome, facoltativo
     * @param codice         testo contenuto nel codice, facoltativo
     * @param capienzaMinima capienza minima richiesta, facoltativa
     * @return le aule che soddisfano tutti i criteri indicati, ordinate per codice
     */
    public List<Aula> cercaAule(String nome, String codice, Integer capienzaMinima) {
        throw new UnsupportedOperationException("TODO");
    }
}
