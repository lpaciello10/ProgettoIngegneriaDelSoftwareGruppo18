package com.gruppo18.prenotazioneaule.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * @brief Prenotazione di un'aula, da parte di un docente, in una data e fascia oraria (ED03).
 *
 * @details Ogni prenotazione è un oggetto a sé stante, anche quando fa parte di una serie
 * ricorrente: le occorrenze di una stessa serie condividono lo stesso idSerie, mentre una
 * prenotazione singola ha idSerie uguale a null. In questo modo cancellare una sola
 * occorrenza (UC16) o modificare una prenotazione singola (UC15) non richiede logica speciale.
 *
 * Aula e docente sono referenziati per oggetto. Si assume sempre che l'ora di inizio preceda
 * l'ora di fine e che aula e docente esistano nell'archivio (VC04, VC07): i controlli sono
 * in PrenotazioneService.
 *
 * @invariant getOraInizio() è precedente a getOraFine()
 * @see com.gruppo18.prenotazioneaule.service.PrenotazioneService
 */
public class Prenotazione {

    /** Identificativo univoco della prenotazione. */
    private final String id;
    /** Identificativo della serie ricorrente, null se la prenotazione è singola. */
    private final String idSerie;
    /** Aula prenotata. */
    private Aula aula;
    /** Docente responsabile. */
    private Docente docente;
    /** Tipo di attività. */
    private TipoAttivita tipoAttivita;
    /** Denominazione dell'attività (nome del corso, titolo del seminario, ecc.). */
    private String denominazione;
    /** Data della prenotazione. */
    private LocalDate data;
    /** Ora di inizio. */
    private LocalTime oraInizio;
    /** Ora di fine. */
    private LocalTime oraFine;

    /**
     * @brief Costruisce una prenotazione.
     * @param id            identificativo univoco
     * @param idSerie       identificativo della serie, oppure null se la prenotazione è singola
     * @param aula          aula prenotata, non null
     * @param docente       docente responsabile, non null
     * @param tipoAttivita  tipo di attività, non null
     * @param denominazione denominazione dell'attività, non vuota
     * @param data          data della prenotazione, non null
     * @param oraInizio     ora di inizio, precedente a @p oraFine
     * @param oraFine       ora di fine, successiva a @p oraInizio
     * @pre I parametri sono già stati validati da PrenotazioneService.
     */
    public Prenotazione(String id, String idSerie, Aula aula, Docente docente,
                        TipoAttivita tipoAttivita, String denominazione,
                        LocalDate data, LocalTime oraInizio, LocalTime oraFine) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Restituisce l'identificativo della prenotazione.
     * @return l'id univoco
     */
    public String getId() {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Restituisce l'identificativo della serie ricorrente.
     * @return l'id della serie, oppure null se la prenotazione è singola
     */
    public String getIdSerie() {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Restituisce l'aula prenotata.
     * @return l'aula
     */
    public Aula getAula() {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Restituisce il docente responsabile.
     * @return il docente
     */
    public Docente getDocente() {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Restituisce il tipo di attività.
     * @return il tipo di attività
     */
    public TipoAttivita getTipoAttivita() {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Restituisce la denominazione dell'attività.
     * @return la denominazione
     */
    public String getDenominazione() {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Restituisce la data della prenotazione.
     * @return la data
     */
    public LocalDate getData() {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Restituisce l'ora di inizio.
     * @return l'ora di inizio
     */
    public LocalTime getOraInizio() {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Restituisce l'ora di fine.
     * @return l'ora di fine
     */
    public LocalTime getOraFine() {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Aggiorna in un'unica operazione tutti i dati modificabili (UC15).
     *
     * @details L'id e l'idSerie non cambiano. Un unico metodo, invece di un setter per campo,
     * garantisce che l'oggetto non resti mai in uno stato intermedio incoerente.
     *
     * @param aula          nuova aula
     * @param docente       nuovo docente responsabile
     * @param tipoAttivita  nuovo tipo di attività
     * @param denominazione nuova denominazione
     * @param data          nuova data
     * @param oraInizio     nuova ora di inizio
     * @param oraFine       nuova ora di fine
     * @pre I nuovi dati sono già stati validati e non causano conflitti (VC03, VC07, VC08).
     * @post I getter restituiscono i nuovi valori.
     */
    public void aggiorna(Aula aula, Docente docente, TipoAttivita tipoAttivita, String denominazione,
                         LocalDate data, LocalTime oraInizio, LocalTime oraFine) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Indica se la prenotazione fa parte di una serie ricorrente.
     * @return true se idSerie è diverso da null, false se la prenotazione è singola
     */
    public boolean isRicorrente() {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Restituisce l'istante di inizio della prenotazione.
     * @return data e ora di inizio combinate
     */
    public LocalDateTime getInizio() {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Indica se la prenotazione inizia dopo un istante dato.
     *
     * @details Serve a distinguere le occorrenze future, che UC14 cancella, da quelle già
     * svolte, che restano nello storico.
     *
     * @param adesso istante di riferimento
     * @return true se l'inizio della prenotazione è successivo a @p adesso
     */
    public boolean isFutura(LocalDateTime adesso) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Verifica se la prenotazione si sovrappone a una fascia oraria di un certo giorno.
     *
     * @details Due fasce che si toccano soltanto agli estremi (per esempio 10:00-12:00 e
     * 12:00-14:00) non si sovrappongono. È il criterio usato per i conflitti di aula e di
     * docente (VC03, VC08) e per la ricerca delle aule disponibili (UC9).
     *
     * @param giorno data della fascia da controllare
     * @param inizio ora di inizio della fascia
     * @param fine   ora di fine della fascia
     * @return true se il giorno coincide e le due fasce orarie si sovrappongono
     */
    public boolean siSovrappone(LocalDate giorno, LocalTime inizio, LocalTime fine) {
        throw new UnsupportedOperationException("TODO");
    }
}