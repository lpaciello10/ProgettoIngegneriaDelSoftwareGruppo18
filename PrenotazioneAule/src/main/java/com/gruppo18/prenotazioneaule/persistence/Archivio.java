package com.gruppo18.prenotazioneaule.persistence;

import com.gruppo18.prenotazioneaule.exceptions.PersistenceException;
import com.gruppo18.prenotazioneaule.model.Aula;
import com.gruppo18.prenotazioneaule.model.Docente;
import com.gruppo18.prenotazioneaule.model.Prenotazione;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * @brief Archivio in memoria di aule, docenti e prenotazioni, con salvataggio su file.
 *
 * @details È l'unico punto in cui vivono i dati dell'applicazione: i service lo ricevono nel
 * costruttore e lo condividono, così per esempio l'eliminazione di un docente può rimuovere
 * anche le sue prenotazioni senza che i service si conoscano tra loro. Sostituisce i
 * repository separati: per un archivio con tre sole collezioni e un solo utente sono
 * superflui.
 *
 * Archivio non applica regole di business (unicità, conflitti, validazione): quelle sono
 * nei service. Dopo ogni modifica il service chiama salva() (NF03). Le liste restituite dai
 * getter sono viste in sola lettura: per modificare l'archivio si usano i metodi
 * aggiungi/rimuovi.
 *
 */
public class Archivio {

    /** Gestore dei file usato per caricare e salvare. */
    private final FileManager fileManager;
    /** Aule presenti in memoria. */
    private List<Aula> aule;
    /** Docenti presenti in memoria. */
    private List<Docente> docenti;
    /** Prenotazioni presenti in memoria. */
    private List<Prenotazione> prenotazioni;

    /**
     * @brief Crea un archivio e lo riempie con i dati salvati.
     * @param fileManager gestore dei file da usare
     * @throws PersistenceException se i file esistono ma non sono leggibili
     * @post i dati in memoria coincidono con quelli su file; se i file non esistono l'archivio è vuoto (NF03)
     */
    public Archivio(FileManager fileManager) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Ricarica da file aule, docenti e prenotazioni, scartando lo stato in memoria.
     * @throws PersistenceException se un file esiste ma non è leggibile o è malformato
     */
    public void carica() {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Salva su file aule, docenti e prenotazioni.
     *
     * @details Ogni file è scritto in modo atomico. Se la scrittura fallisce, lo stato in
     * memoria viene riportato all'ultimo stato valido salvato (ricaricandolo da file) e viene
     * lanciata l'eccezione, così l'Amministratore non lavora su dati che non sono stati
     * salvati (NF05). Dopo un errore gli oggetti ottenuti prima del salvataggio non sono più
     * quelli dell'archivio: l'interfaccia deve rileggere gli elenchi.
     *
     * @throws PersistenceException se il salvataggio fallisce
     */
    public void salva() {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Restituisce le aule registrate.
     * @return vista in sola lettura delle aule
     */
    public List<Aula> getAule() {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Restituisce i docenti registrati.
     * @return vista in sola lettura dei docenti
     */
    public List<Docente> getDocenti() {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Restituisce le prenotazioni registrate, in ordine di inserimento.
     * @return vista in sola lettura delle prenotazioni
     */
    public List<Prenotazione> getPrenotazioni() {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Cerca un'aula tramite il codice identificativo.
     * @param codice codice da cercare (confronto esatto)
     * @return l'aula, oppure Optional vuoto se non esiste
     */
    public Optional<Aula> trovaAula(String codice) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Cerca un docente tramite l'e-mail istituzionale.
     * @param email e-mail da cercare (confronto esatto)
     * @return il docente, oppure Optional vuoto se non esiste
     */
    public Optional<Docente> trovaDocente(String email) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Aggiunge un'aula all'archivio (solo in memoria).
     * @param aula aula da aggiungere
     */
    public void aggiungiAula(Aula aula) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Rimuove un'aula dall'archivio (solo in memoria).
     * @param aula aula da rimuovere
     * @pre l'aula non ha prenotazioni associate (FI03), verificato da AulaService
     */
    public void rimuoviAula(Aula aula) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Aggiunge un docente all'archivio (solo in memoria).
     * @param docente docente da aggiungere
     */
    public void aggiungiDocente(Docente docente) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Rimuove un docente dall'archivio (solo in memoria).
     * @param docente docente da rimuovere
     * @pre le prenotazioni del docente sono già state rimosse (VC06), a cura di DocenteService
     */
    public void rimuoviDocente(Docente docente) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Aggiunge una o più prenotazioni all'archivio (solo in memoria).
     * @param nuove prenotazioni da aggiungere, tutte insieme (per le serie ricorrenti, VC05)
     */
    public void aggiungiPrenotazioni(Collection<Prenotazione> nuove) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Rimuove una o più prenotazioni dall'archivio (solo in memoria).
     * @param daRimuovere prenotazioni da rimuovere
     */
    public void rimuoviPrenotazioni(Collection<Prenotazione> daRimuovere) {
        throw new UnsupportedOperationException("TODO");
    }
}
