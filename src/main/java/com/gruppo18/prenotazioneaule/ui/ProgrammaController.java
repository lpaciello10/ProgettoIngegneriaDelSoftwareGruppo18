package com.gruppo18.prenotazioneaule.ui;

import com.gruppo18.prenotazioneaule.exceptions.PersistenceException;
import com.gruppo18.prenotazioneaule.exceptions.ValidationException;
import com.gruppo18.prenotazioneaule.model.Aula;
import com.gruppo18.prenotazioneaule.model.Docente;
import com.gruppo18.prenotazioneaule.model.PeriodoProgramma;
import com.gruppo18.prenotazioneaule.model.Prenotazione;
import com.gruppo18.prenotazioneaule.service.AulaService;
import com.gruppo18.prenotazioneaule.service.DocenteService;
import com.gruppo18.prenotazioneaule.service.ProgrammaService;
import java.io.File;
import java.time.LocalDate;
import java.util.List;
import javafx.stage.FileChooser;

/**
 * @brief Controller dell'area "Programma" (UC17).
 *
 * @details Collega ProgrammaView a ProgrammaService: permette di scegliere un'aula o un docente,
 * il periodo (giornaliero o settimanale) e il giorno di riferimento, di consultare il programma
 * e di esportarlo su un file scelto dall'Amministratore. Segnala se il programma è vuoto
 * (UC17 2a) o se l'esportazione fallisce (UC17 4a).
 *
 * @par Requisiti coperti
 * FI17.
 */
public class ProgrammaController {

    /** Service del programma. */
    private final ProgrammaService programmaService;
    /** Service delle aule, usato per riempire la scelta dell'aula. */
    private final AulaService aulaService;
    /** Service dei docenti, usato per riempire la scelta del docente. */
    private final DocenteService docenteService;
    /** Vista controllata. */
    private final ProgrammaView view;
    /** Titolo del programma mostrato, usato anche come intestazione del file esportato. */
    private String titoloCorrente;
    /** Programma attualmente mostrato, quello che verrà esportato. */
    private List<Prenotazione> programmaCorrente;

    /**
     * @brief Crea il controller, collega i comandi della vista e carica aule e docenti.
     * @param programmaService service del programma
     * @param aulaService      service delle aule
     * @param docenteService   service dei docenti
     * @param view             vista dell'area Programma
     */
    public ProgrammaController(ProgrammaService programmaService, AulaService aulaService,
                               DocenteService docenteService, ProgrammaView view) {
        this.programmaService = programmaService;
        this.aulaService = aulaService;
        this.docenteService = docenteService;
        this.view = view;

        view.dpGiorno.setValue(LocalDate.now());
        view.btnMostraAula.setOnAction(event -> onMostraAula());
        view.btnMostraDocente.setOnAction(event -> onMostraDocente());
        view.btnEsporta.setOnAction(event -> onEsporta());

        aggiorna();
    }

    /**
     * @brief Rilegge le aule e i docenti disponibili e toglie il programma mostrato.
     * @details Chiamato quando l'Amministratore torna in quest'area: le prenotazioni possono
     * essere cambiate altrove, quindi un programma già mostrato non sarebbe più aggiornato.
     */
    public void aggiorna() {
        UiUtil.aggiornaElenco(view.cmbAula, aulaService.getAule());
        UiUtil.aggiornaElenco(view.cmbDocente, docenteService.getDocenti());
        titoloCorrente = null;
        programmaCorrente = null;
        view.tabella.getItems().clear();
        view.lblTitolo.setText("");
    }

    /** @brief Gestisce la richiesta di mostrare il programma dell'aula scelta per il periodo scelto (UC17). */
    private void onMostraAula() {
        try {
            Aula aula = view.cmbAula.getValue();
            PeriodoProgramma periodo = view.cmbPeriodo.getValue();
            LocalDate giorno = view.dpGiorno.getValue();
            List<Prenotazione> programma = programmaService.getProgrammaAula(aula, giorno, periodo);
            mostra("Programma dell'aula " + aula + " - " + descriviPeriodo(periodo, giorno), programma);
        } catch (ValidationException ex) {
            UiUtil.mostraErrore(ex.getMessage());
        }
    }

    /** @brief Gestisce la richiesta di mostrare il programma del docente scelto per il periodo scelto (UC17). */
    private void onMostraDocente() {
        try {
            Docente docente = view.cmbDocente.getValue();
            PeriodoProgramma periodo = view.cmbPeriodo.getValue();
            LocalDate giorno = view.dpGiorno.getValue();
            List<Prenotazione> programma = programmaService.getProgrammaDocente(docente, giorno, periodo);
            mostra("Programma del docente " + docente + " - " + descriviPeriodo(periodo, giorno), programma);
        } catch (ValidationException ex) {
            UiUtil.mostraErrore(ex.getMessage());
        }
    }

    /**
     * @brief Gestisce la richiesta di esportare su file il programma mostrato, segnalando l'esito (UC17).
     * @details Il file è scelto dall'Amministratore. Se non c'è un programma con prenotazioni
     * lo segnala senza esportare nulla; se la scrittura fallisce mostra l'errore (UC17 4a).
     */
    private void onEsporta() {
        if (programmaCorrente == null || programmaCorrente.isEmpty()) {
            UiUtil.mostraErrore("Non c'è nessun programma da esportare: mostra prima un programma con almeno una prenotazione.");
            return;
        }
        FileChooser scelta = new FileChooser();
        scelta.setTitle("Esporta programma");
        scelta.setInitialFileName("programma.txt");
        File file = scelta.showSaveDialog(view.getScene().getWindow());
        if (file == null) {
            return;
        }
        try {
            programmaService.esportaProgramma(titoloCorrente, programmaCorrente, file.toPath());
            UiUtil.mostraInformazione("Programma esportato nel file " + file.getName() + ".");
        } catch (PersistenceException ex) {
            UiUtil.mostraErrore(ex.getMessage());
        }
    }

    /**
     * @brief Mostra un programma e lo memorizza per l'esportazione.
     * @param titolo    titolo del programma
     * @param programma prenotazioni del programma, già ordinate
     */
    private void mostra(String titolo, List<Prenotazione> programma) {
        titoloCorrente = titolo;
        programmaCorrente = programma;
        view.tabella.getItems().setAll(programma);
        if (programma.isEmpty()) {
            view.lblTitolo.setText(titolo + " - nessuna prenotazione nel periodo");
        } else {
            view.lblTitolo.setText(titolo);
        }
    }

    /**
     * @brief Descrive a parole il periodo scelto.
     * @param periodo giornaliero o settimanale
     * @param giorno  giorno di riferimento
     * @return il testo da inserire nel titolo del programma
     */
    private String descriviPeriodo(PeriodoProgramma periodo, LocalDate giorno) {
        if (periodo == PeriodoProgramma.SETTIMANALE) {
            return "settimana che contiene il giorno " + giorno;
        }
        return "giorno " + giorno;
    }
}
