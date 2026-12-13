package com.gruppo18.prenotazioneaule.service;

import com.gruppo18.prenotazioneaule.exceptions.ConflictException;
import com.gruppo18.prenotazioneaule.exceptions.PersistenceException;
import com.gruppo18.prenotazioneaule.exceptions.ValidationException;
import com.gruppo18.prenotazioneaule.model.Aula;
import com.gruppo18.prenotazioneaule.model.Docente;
import com.gruppo18.prenotazioneaule.model.Prenotazione;
import com.gruppo18.prenotazioneaule.model.TipoAttivita;
import com.gruppo18.prenotazioneaule.persistence.Archivio;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * @brief Logica di business per ricerca disponibilità e gestione delle prenotazioni (UC9-UC16).
 *
 * @details Prima di ogni registrazione o modifica verifica che i dati siano validi (VC07), che
 * aula e docente esistano nell'archivio (VC04) e che non ci siano sovrapposizioni per aula
 * (VC08) o per docente (VC03). Una serie ricorrente è registrata solo se tutte le sue
 * occorrenze sono prive di conflitti: altrimenti viene rifiutata per intero (VC05).
 * Dopo ogni modifica salva l'archivio (NF03).
 *
 * Il Clock serve a stabilire quali occorrenze sono future (UC14) e permette ai test JUnit di
 * simulare la data corrente.
 *
 * @par Requisiti coperti
 * BF01-BF03, FI09-FI16, IU04, VC03-VC05, VC07, VC08.
 */
public class PrenotazioneService {

    /** Archivio condiviso dei dati. */
    private final Archivio archivio;
    /** Orologio di riferimento per distinguere le occorrenze future da quelle svolte. */
    private final Clock clock;

    /**
     * @brief Crea il service.
     * @param archivio archivio condiviso con gli altri service
     * @param clock    orologio di riferimento (Clock.systemDefaultZone() nell'applicazione)
     */
    public PrenotazioneService(Archivio archivio, Clock clock) {
        this.archivio = archivio;
        this.clock = clock;
    }

    /**
     * @brief Cerca le aule libere per tutto l'intervallo richiesto (UC9, BF01, FI09).
     *
     * @details Un'aula è libera se nessuna prenotazione, comprese le occorrenze delle serie
     * ricorrenti, si sovrappone alla fascia richiesta nella data indicata. Se è indicata la
     * capienza minima, le aule più piccole sono escluse. L'archivio non viene modificato.
     *
     * @param data           data richiesta
     * @param oraInizio      ora di inizio della fascia
     * @param oraFine        ora di fine della fascia
     * @param capienzaMinima capienza minima, null per non filtrare
     * @return le aule disponibili, ordinate per codice; lista vuota se non ce ne sono (UC9 5a)
     * @throws ValidationException se data o orari mancano, l'intervallo non è valido o la
     *         capienza minima non è positiva (UC9 4a)
     */
    public List<Aula> cercaAuleDisponibili(LocalDate data, LocalTime oraInizio, LocalTime oraFine,
                                           Integer capienzaMinima) {
        Validatore.richiediPresente(data, "Data");
        Validatore.richiediIntervallo(oraInizio, oraFine);
        if (capienzaMinima != null && capienzaMinima <= 0) {
            throw new ValidationException("La capienza minima deve essere maggiore di zero.");
        }
        List<Aula> libere = new ArrayList<>();
        for (Aula aula : archivio.getAule()) {
            if (capienzaMinima != null && aula.getCapienza() < capienzaMinima) {
                continue;
            }
            boolean occupata = false;
            for (Prenotazione p : archivio.getPrenotazioni()) {
                if (p.getAula() == aula && p.siSovrappone(data, oraInizio, oraFine)) {
                    occupata = true;
                    break;
                }
            }
            if (!occupata) {
                libere.add(aula);
            }
        }
        Collections.sort(libere, (a, b) -> a.getCodice().compareToIgnoreCase(b.getCodice()));
        return libere;
    }

    /**
     * @brief Registra una prenotazione singola (UC10, BF02, FI10).
     *
     * @param aula          aula da prenotare, presente nell'archivio
     * @param docente       docente responsabile, presente nell'archivio
     * @param tipo          tipo di attività
     * @param denominazione denominazione dell'attività, non vuota
     * @param data          data della prenotazione
     * @param oraInizio     ora di inizio
     * @param oraFine       ora di fine, successiva all'inizio
     * @return la prenotazione registrata, con idSerie null
     * @throws ValidationException  se un dato manca o non è valido, l'intervallo è errato
     *         (UC10 4a) o aula/docente non esistono (UC10 4b)
     * @throws ConflictException    se aula o docente sono già occupati nella fascia (UC10 4b)
     * @throws PersistenceException se il salvataggio fallisce
     */
    public Prenotazione registraPrenotazioneSingola(Aula aula, Docente docente, TipoAttivita tipo,
                                                    String denominazione, LocalDate data,
                                                    LocalTime oraInizio, LocalTime oraFine) {
        denominazione = validaDati(aula, docente, tipo, denominazione, data, oraInizio, oraFine);
        verificaConflitti(aula, docente, data, oraInizio, oraFine, null);
        Prenotazione p = new Prenotazione(UUID.randomUUID().toString(), null, aula, docente, tipo,
                denominazione, data, oraInizio, oraFine);
        List<Prenotazione> nuove = new ArrayList<>();
        nuove.add(p);
        archivio.aggiungiPrenotazioni(nuove);
        archivio.salva();
        return p;
    }

    /**
     * @brief Registra una serie di prenotazioni con ricorrenza settimanale (UC11, BF02, FI11).
     *
     * @details Genera un'occorrenza ogni sette giorni dalla data di inizio fino alla data finale
     * inclusa; tutte condividono lo stesso idSerie. Controlla i conflitti su tutte le
     * occorrenze prima di aggiungerne anche una sola: se almeno una è in conflitto non viene
     * registrato nulla (VC05).
     *
     * @param aula          aula da prenotare
     * @param docente       docente responsabile
     * @param tipo          tipo di attività
     * @param denominazione denominazione dell'attività
     * @param dataInizio    data della prima occorrenza
     * @param oraInizio     ora di inizio
     * @param oraFine       ora di fine
     * @param dataFineSerie data finale della serie (inclusa), non precedente a @p dataInizio
     * @return le occorrenze registrate, in ordine di data
     * @throws ValidationException  se un dato non è valido, l'intervallo è errato o la data
     *         finale precede quella iniziale (UC11 4a, 4b)
     * @throws ConflictException    se almeno un'occorrenza è in conflitto (UC11 6a)
     * @throws PersistenceException se il salvataggio fallisce
     */
    public List<Prenotazione> registraPrenotazioneRicorrente(Aula aula, Docente docente,
                                                             TipoAttivita tipo, String denominazione,
                                                             LocalDate dataInizio, LocalTime oraInizio,
                                                             LocalTime oraFine, LocalDate dataFineSerie) {
        Validatore.richiediPresente(dataFineSerie, "Data fine serie");
        denominazione = validaDati(aula, docente, tipo, denominazione, dataInizio, oraInizio, oraFine);
        if (dataFineSerie.isBefore(dataInizio)) {
            throw new ValidationException("La data finale della serie non può precedere la data di inizio.");
        }
        String idSerie = UUID.randomUUID().toString();
        List<Prenotazione> occorrenze = new ArrayList<>();
        for (LocalDate giorno = dataInizio; !giorno.isAfter(dataFineSerie); giorno = giorno.plusWeeks(1)) {
            verificaConflitti(aula, docente, giorno, oraInizio, oraFine, null);
            occorrenze.add(new Prenotazione(UUID.randomUUID().toString(), idSerie, aula, docente, tipo,
                    denominazione, giorno, oraInizio, oraFine));
        }
        archivio.aggiungiPrenotazioni(occorrenze);
        archivio.salva();
        return occorrenze;
    }

    /**
     * @brief Modifica una prenotazione singola non appartenente a una serie (UC15, FI15).
     *
     * @details Nel controllo dei conflitti la prenotazione che si sta modificando non viene
     * confrontata con se stessa. I controlli precedono la modifica: in caso di errore i dati
     * precedenti restano invariati.
     *
     * @param prenotazione  prenotazione da modificare, singola e presente nell'archivio
     * @param aula          nuova aula
     * @param docente       nuovo docente responsabile
     * @param tipo          nuovo tipo di attività
     * @param denominazione nuova denominazione
     * @param data          nuova data
     * @param oraInizio     nuova ora di inizio
     * @param oraFine       nuova ora di fine
     * @return la stessa prenotazione, aggiornata
     * @throws ValidationException  se i dati non sono validi, aula/docente non esistono o la
     *         prenotazione appartiene a una serie (UC15 4a)
     * @throws ConflictException    se c'è sovrapposizione con altre prenotazioni (UC15 4b)
     * @throws PersistenceException se il salvataggio fallisce
     */
    public Prenotazione modificaPrenotazione(Prenotazione prenotazione, Aula aula, Docente docente,
                                             TipoAttivita tipo, String denominazione, LocalDate data,
                                             LocalTime oraInizio, LocalTime oraFine) {
        Validatore.richiediPresente(prenotazione, "Prenotazione");
        if (!archivio.getPrenotazioni().contains(prenotazione)) {
            throw new ValidationException("La prenotazione selezionata non esiste più nell'archivio.");
        }
        if (prenotazione.isRicorrente()) {
            throw new ValidationException("Una prenotazione appartenente a una serie ricorrente non può essere modificata.");
        }
        denominazione = validaDati(aula, docente, tipo, denominazione, data, oraInizio, oraFine);
        verificaConflitti(aula, docente, data, oraInizio, oraFine, prenotazione);
        prenotazione.aggiorna(aula, docente, tipo, denominazione, data, oraInizio, oraFine);
        archivio.salva();
        return prenotazione;
    }

    /**
     * @brief Elimina una prenotazione singola non ricorrente (UC13, BF03, FI13).
     * @param prenotazione prenotazione da eliminare
     * @throws ValidationException  se non esiste nell'archivio o appartiene a una serie
     * @throws PersistenceException se il salvataggio fallisce
     * @post l'intervallo orario dell'aula torna disponibile
     */
    public void eliminaPrenotazioneSingola(Prenotazione prenotazione) {
        Validatore.richiediPresente(prenotazione, "Prenotazione");
        if (!archivio.getPrenotazioni().contains(prenotazione)) {
            throw new ValidationException("La prenotazione selezionata non esiste più nell'archivio.");
        }
        if (prenotazione.isRicorrente()) {
            throw new ValidationException("La prenotazione appartiene a una serie: elimina l'occorrenza o le occorrenze future.");
        }
        List<Prenotazione> daRimuovere = new ArrayList<>();
        daRimuovere.add(prenotazione);
        archivio.rimuoviPrenotazioni(daRimuovere);
        archivio.salva();
    }

    /**
     * @brief Elimina una singola occorrenza di una serie ricorrente (UC16, BF03, FI16).
     * @param occorrenza occorrenza da eliminare
     * @throws ValidationException  se non esiste nell'archivio o non appartiene a una serie
     * @throws PersistenceException se il salvataggio fallisce
     * @post le altre occorrenze della serie restano invariate; l'intervallo dell'aula torna disponibile
     */
    public void eliminaOccorrenza(Prenotazione occorrenza) {
        Validatore.richiediPresente(occorrenza, "Occorrenza");
        if (!archivio.getPrenotazioni().contains(occorrenza)) {
            throw new ValidationException("L'occorrenza selezionata non esiste più nell'archivio.");
        }
        if (!occorrenza.isRicorrente()) {
            throw new ValidationException("La prenotazione selezionata non appartiene a una serie ricorrente.");
        }
        List<Prenotazione> daRimuovere = new ArrayList<>();
        daRimuovere.add(occorrenza);
        archivio.rimuoviPrenotazioni(daRimuovere);
        archivio.salva();
    }

    /**
     * @brief Elimina tutte le occorrenze future della serie a cui appartiene un'occorrenza (UC14, FI14).
     *
     * @details Sono future le occorrenze che iniziano dopo l'istante del Clock; quelle già
     * svolte restano nello storico.
     *
     * @param occorrenza una qualunque occorrenza della serie
     * @return il numero di occorrenze eliminate
     * @throws ValidationException  se l'occorrenza non esiste o non appartiene a una serie
     * @throws ConflictException    se la serie non ha occorrenze future da eliminare (UC14 3a);
     *         in questo caso i dati non sono modificati
     * @throws PersistenceException se il salvataggio fallisce
     */
    public int eliminaOccorrenzeFuture(Prenotazione occorrenza) {
        Validatore.richiediPresente(occorrenza, "Occorrenza");
        if (!archivio.getPrenotazioni().contains(occorrenza)) {
            throw new ValidationException("L'occorrenza selezionata non esiste più nell'archivio.");
        }
        if (!occorrenza.isRicorrente()) {
            throw new ValidationException("La prenotazione selezionata non appartiene a una serie ricorrente.");
        }
        LocalDateTime adesso = LocalDateTime.now(clock);
        List<Prenotazione> future = new ArrayList<>();
        for (Prenotazione p : archivio.getPrenotazioni()) {
            if (occorrenza.getIdSerie().equals(p.getIdSerie()) && p.isFutura(adesso)) {
                future.add(p);
            }
        }
        if (future.isEmpty()) {
            throw new ConflictException("La serie non ha occorrenze future da eliminare: è già interamente svolta.");
        }
        archivio.rimuoviPrenotazioni(future);
        archivio.salva();
        return future.size();
    }

    /**
     * @brief Restituisce le prenotazioni ordinate per data e ora di inizio, con filtri facoltativi (UC12, FI12, IU04).
     *
     * @param aula    filtro per aula, null per non filtrare
     * @param docente filtro per docente, null per non filtrare
     * @param data    filtro per data, null per non filtrare
     * @return le prenotazioni che soddisfano tutti i filtri indicati; lista vuota se nessuna (UC12 4a)
     */
    public List<Prenotazione> getPrenotazioni(Aula aula, Docente docente, LocalDate data) {
        List<Prenotazione> risultato = new ArrayList<>();
        for (Prenotazione p : archivio.getPrenotazioni()) {
            boolean corrisponde = (aula == null || p.getAula() == aula)
                    && (docente == null || p.getDocente() == docente)
                    && (data == null || p.getData().equals(data));
            if (corrisponde) {
                risultato.add(p);
            }
        }
        Collections.sort(risultato, (a, b) -> {
            int confronto = a.getData().compareTo(b.getData());
            if (confronto != 0) {
                return confronto;
            }
            return a.getOraInizio().compareTo(b.getOraInizio());
        });
        return risultato;
    }

    /**
     * @brief Valida i dati comuni di una prenotazione (VC04, VC07).
     * @param aula          aula scelta
     * @param docente       docente scelto
     * @param tipo          tipo di attività
     * @param denominazione denominazione dell'attività
     * @param data          data
     * @param oraInizio     ora di inizio
     * @param oraFine       ora di fine
     * @return la denominazione senza spazi iniziali e finali
     * @throws ValidationException se un dato manca o non è valido, o aula/docente non sono nell'archivio
     */
    private String validaDati(Aula aula, Docente docente, TipoAttivita tipo, String denominazione,
                              LocalDate data, LocalTime oraInizio, LocalTime oraFine) {
        Validatore.richiediPresente(aula, "Aula");
        Validatore.richiediPresente(docente, "Docente");
        Validatore.richiediPresente(tipo, "Tipo di attività");
        String den = Validatore.richiediTesto(denominazione, "Denominazione");
        Validatore.richiediPresente(data, "Data");
        Validatore.richiediIntervallo(oraInizio, oraFine);
        if (!archivio.getAule().contains(aula)) {
            throw new ValidationException("L'aula selezionata non esiste nell'archivio.");
        }
        if (!archivio.getDocenti().contains(docente)) {
            throw new ValidationException("Il docente selezionato non esiste nell'archivio.");
        }
        return den;
    }

    /**
     * @brief Verifica che una fascia oraria non si sovrapponga ad altre prenotazioni (VC03, VC08).
     * @param aula        aula richiesta
     * @param docente     docente richiesto
     * @param data        data della fascia
     * @param oraInizio   ora di inizio della fascia
     * @param oraFine     ora di fine della fascia
     * @param daEscludere prenotazione da ignorare nel confronto (quella in modifica), null se nessuna
     * @throws ConflictException se l'aula o il docente sono già occupati nella fascia
     */
    private void verificaConflitti(Aula aula, Docente docente, LocalDate data, LocalTime oraInizio,
                                   LocalTime oraFine, Prenotazione daEscludere) {
        for (Prenotazione p : archivio.getPrenotazioni()) {
            if (p == daEscludere || !p.siSovrappone(data, oraInizio, oraFine)) {
                continue;
            }
            String fascia = " il " + data + " (" + p.getOraInizio() + "-" + p.getOraFine() + ").";
            if (p.getAula() == aula) {
                throw new ConflictException("L'aula \"" + aula.getCodice() + "\" è già prenotata" + fascia);
            }
            if (p.getDocente() == docente) {
                throw new ConflictException("Il docente " + docente.getCognome() + " " + docente.getNome()
                        + " è già responsabile di un'altra prenotazione" + fascia);
            }
        }
    }
}
