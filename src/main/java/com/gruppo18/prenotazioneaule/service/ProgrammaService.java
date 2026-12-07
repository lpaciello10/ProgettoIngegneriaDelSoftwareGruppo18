package com.gruppo18.prenotazioneaule.service;

import com.gruppo18.prenotazioneaule.exceptions.PersistenceException;
import com.gruppo18.prenotazioneaule.exceptions.ValidationException;
import com.gruppo18.prenotazioneaule.model.Aula;
import com.gruppo18.prenotazioneaule.model.Docente;
import com.gruppo18.prenotazioneaule.model.PeriodoProgramma;
import com.gruppo18.prenotazioneaule.model.Prenotazione;
import com.gruppo18.prenotazioneaule.persistence.Archivio;
import com.gruppo18.prenotazioneaule.persistence.FileManager;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

/**
 * @brief Consultazione ed esportazione del programma giornaliero o settimanale (UC17, FI17).
 *
 * @details Il programma settimanale copre i sette giorni da lunedì a domenica della settimana
 * che contiene il giorno scelto. Il service è di sola lettura rispetto all'archivio: l'unico
 * effetto collaterale è la scrittura del file esportato.
 */
public class ProgrammaService {

    /** Archivio condiviso dei dati. */
    private final Archivio archivio;
    /** Gestore dei file, usato per l'esportazione. */
    private final FileManager fileManager;

    /**
     * @brief Crea il service.
     * @param archivio    archivio condiviso con gli altri service
     * @param fileManager gestore dei file usato per esportare il programma
     */
    public ProgrammaService(Archivio archivio, FileManager fileManager) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Restituisce il programma di un'aula (UC17).
     * @param aula    aula di cui costruire il programma
     * @param giorno  giorno di riferimento; per il programma settimanale è un giorno qualsiasi della settimana
     * @param periodo giornaliero o settimanale
     * @return le prenotazioni dell'aula nel periodo, ordinate per giorno e fascia oraria;
     *         lista vuota se non ce ne sono (UC17 2a)
     * @throws ValidationException se un parametro è null
     */
    public List<Prenotazione> getProgrammaAula(Aula aula, LocalDate giorno, PeriodoProgramma periodo) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Restituisce il programma di un docente (UC17).
     * @param docente docente di cui costruire il programma
     * @param giorno  giorno di riferimento; per il programma settimanale è un giorno qualsiasi della settimana
     * @param periodo giornaliero o settimanale
     * @return le prenotazioni di cui il docente è responsabile nel periodo, ordinate per giorno
     *         e fascia oraria; lista vuota se non ce ne sono (UC17 2a)
     * @throws ValidationException se un parametro è null
     */
    public List<Prenotazione> getProgrammaDocente(Docente docente, LocalDate giorno, PeriodoProgramma periodo) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Esporta su file locale un programma già costruito (UC17 flusso 3-4).
     * @param titolo    titolo del programma
     * @param programma prenotazioni da esportare
     * @param file      file di destinazione
     * @throws PersistenceException se l'esportazione fallisce (UC17 4a); l'archivio resta integro
     */
    public void esportaProgramma(String titolo, List<Prenotazione> programma, Path file) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Tiene solo le prenotazioni comprese nel periodo scelto, ordinate per giorno e ora.
     * @param prenotazioni prenotazioni già filtrate per aula o docente
     * @param giorno       giorno di riferimento
     * @param periodo      giornaliero o settimanale
     * @return le prenotazioni del periodo, ordinate
     */
    private List<Prenotazione> filtraPerPeriodo(List<Prenotazione> prenotazioni, LocalDate giorno,
                                                PeriodoProgramma periodo) {
        throw new UnsupportedOperationException("TODO");
    }
}
