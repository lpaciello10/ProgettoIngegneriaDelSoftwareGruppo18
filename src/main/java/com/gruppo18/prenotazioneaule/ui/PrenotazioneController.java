package com.gruppo18.prenotazioneaule.ui;

import com.gruppo18.prenotazioneaule.exceptions.ConflictException;
import com.gruppo18.prenotazioneaule.exceptions.PersistenceException;
import com.gruppo18.prenotazioneaule.exceptions.ValidationException;
import com.gruppo18.prenotazioneaule.model.Aula;
import com.gruppo18.prenotazioneaule.model.Docente;
import com.gruppo18.prenotazioneaule.model.Prenotazione;
import com.gruppo18.prenotazioneaule.model.TipoAttivita;
import com.gruppo18.prenotazioneaule.service.AulaService;
import com.gruppo18.prenotazioneaule.service.DocenteService;
import com.gruppo18.prenotazioneaule.service.PrenotazioneService;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * @brief Controller dell'area "Prenotazioni" (UC10-UC16).
 *
 * @details Collega PrenotazioneView ai service: legge i dati inseriti dall'Amministratore e
 * gestisce la registrazione singola o ricorrente, la modifica di una prenotazione singola, la
 * consultazione filtrata per aula, docente e data e l'eliminazione (prenotazione singola,
 * singola occorrenza o occorrenze future di una serie). Usa AulaService e DocenteService per
 * riempire le scelte di aula e docente. Ogni eliminazione chiede conferma. Dopo un errore di
 * salvataggio rilegge i dati, perché l'Archivio ha ripristinato quelli precedenti. La data
 * finale della serie è utilizzabile solo se è attiva la ricorrenza.
 *
 * @par Requisiti coperti
 * BF02, BF03, FI10-FI16, IU04.
 */
public class PrenotazioneController {

    /** Service della logica di business sulle prenotazioni. */
    private final PrenotazioneService prenotazioneService;
    /** Service delle aule, usato per riempire la scelta dell'aula. */
    private final AulaService aulaService;
    /** Service dei docenti, usato per riempire la scelta del docente. */
    private final DocenteService docenteService;
    /** Vista controllata. */
    private final PrenotazioneView view;

    /**
     * @brief Crea il controller, collega i comandi della vista e carica aule, docenti e prenotazioni.
     * @param prenotazioneService service delle prenotazioni
     * @param aulaService         service delle aule
     * @param docenteService      service dei docenti
     * @param view                vista dell'area Prenotazioni
     */
    public PrenotazioneController(PrenotazioneService prenotazioneService, AulaService aulaService,
                                  DocenteService docenteService, PrenotazioneView view) {
        this.prenotazioneService = prenotazioneService;
        this.aulaService = aulaService;
        this.docenteService = docenteService;
        this.view = view;

        view.dpFineSerie.disableProperty().bind(view.chkRicorrente.selectedProperty().not());
        view.btnModifica.disableProperty().bind(view.tabella.getSelectionModel().selectedItemProperty().isNull());
        view.btnEliminaSingola.disableProperty().bind(view.tabella.getSelectionModel().selectedItemProperty().isNull());
        view.btnEliminaOccorrenza.disableProperty().bind(view.tabella.getSelectionModel().selectedItemProperty().isNull());
        view.btnEliminaSerie.disableProperty().bind(view.tabella.getSelectionModel().selectedItemProperty().isNull());

        view.btnRegistra.setOnAction(event -> onRegistra());
        view.btnModifica.setOnAction(event -> onModifica());
        view.btnEliminaSingola.setOnAction(event -> onEliminaSingola());
        view.btnEliminaOccorrenza.setOnAction(event -> onEliminaOccorrenza());
        view.btnEliminaSerie.setOnAction(event -> onEliminaSerie());
        view.btnSvuota.setOnAction(event -> svuotaCampi());
        view.btnFiltra.setOnAction(event -> onFiltra());
        view.btnAzzeraFiltri.setOnAction(event -> onAzzeraFiltri());
        view.tabella.getSelectionModel().selectedItemProperty()
                .addListener((osservato, vecchia, nuova) -> mostraNeiCampi(nuova));

        aggiorna();
    }

    /**
     * @brief Rilegge aule, docenti e prenotazioni.
     * @details Chiamato quando l'Amministratore torna in quest'area, perché aule e docenti
     * possono essere cambiati nelle altre aree. Le scelte già fatte e i filtri vengono mantenuti
     * se esistono ancora.
     */
    public void aggiorna() {
        UiUtil.aggiornaElenco(view.cmbAula, aulaService.getAule());
        UiUtil.aggiornaElenco(view.cmbDocente, docenteService.getDocenti());
        UiUtil.aggiornaElenco(view.cmbFiltroAula, aulaService.getAule());
        UiUtil.aggiornaElenco(view.cmbFiltroDocente, docenteService.getDocenti());
        mostraFiltrate();
    }

    /**
     * @brief Gestisce la richiesta di registrare una prenotazione singola o, se è attiva la ricorrenza, una serie (UC10, UC11).
     * @details Per una serie comunica il numero di occorrenze registrate. Se c'è un conflitto
     * nessuna occorrenza viene registrata e il messaggio spiega quale (UC11 6a).
     */
    private void onRegistra() {
        try {
            Aula aula = view.cmbAula.getValue();
            Docente docente = view.cmbDocente.getValue();
            TipoAttivita tipo = view.cmbTipo.getValue();
            String denominazione = view.txtDenominazione.getText();
            LocalDate data = view.dpData.getValue();
            LocalTime oraInizio = UiUtil.leggiOra(view.txtOraInizio.getText(), "Ora di inizio");
            LocalTime oraFine = UiUtil.leggiOra(view.txtOraFine.getText(), "Ora di fine");
            if (view.chkRicorrente.isSelected()) {
                List<Prenotazione> occorrenze = prenotazioneService.registraPrenotazioneRicorrente(aula, docente,
                        tipo, denominazione, data, oraInizio, oraFine, view.dpFineSerie.getValue());
                UiUtil.mostraInformazione("Serie registrata: " + occorrenze.size() + " occorrenze.");
            } else {
                prenotazioneService.registraPrenotazioneSingola(aula, docente, tipo, denominazione,
                        data, oraInizio, oraFine);
            }
            svuotaCampi();
            aggiorna();
        } catch (ValidationException | ConflictException | PersistenceException ex) {
            gestisciErrore(ex);
        }
    }

    /** @brief Gestisce la richiesta di modificare la prenotazione singola selezionata con i dati dei campi (UC15). */
    private void onModifica() {
        Prenotazione prenotazione = view.tabella.getSelectionModel().getSelectedItem();
        try {
            LocalTime oraInizio = UiUtil.leggiOra(view.txtOraInizio.getText(), "Ora di inizio");
            LocalTime oraFine = UiUtil.leggiOra(view.txtOraFine.getText(), "Ora di fine");
            prenotazioneService.modificaPrenotazione(prenotazione, view.cmbAula.getValue(),
                    view.cmbDocente.getValue(), view.cmbTipo.getValue(), view.txtDenominazione.getText(),
                    view.dpData.getValue(), oraInizio, oraFine);
            svuotaCampi();
            aggiorna();
        } catch (ValidationException | ConflictException | PersistenceException ex) {
            gestisciErrore(ex);
        }
    }

    /** @brief Gestisce la richiesta di eliminare la prenotazione singola selezionata, dopo conferma (UC13). */
    private void onEliminaSingola() {
        Prenotazione prenotazione = view.tabella.getSelectionModel().getSelectedItem();
        if (!UiUtil.chiediConferma("Eliminare la prenotazione selezionata?")) {
            return;
        }
        try {
            prenotazioneService.eliminaPrenotazioneSingola(prenotazione);
            svuotaCampi();
            aggiorna();
        } catch (ValidationException | PersistenceException ex) {
            gestisciErrore(ex);
        }
    }

    /** @brief Gestisce la richiesta di eliminare la singola occorrenza selezionata di una serie, dopo conferma (UC16). */
    private void onEliminaOccorrenza() {
        Prenotazione occorrenza = view.tabella.getSelectionModel().getSelectedItem();
        if (!UiUtil.chiediConferma("Eliminare solo l'occorrenza selezionata? Le altre occorrenze della serie restano.")) {
            return;
        }
        try {
            prenotazioneService.eliminaOccorrenza(occorrenza);
            svuotaCampi();
            aggiorna();
        } catch (ValidationException | PersistenceException ex) {
            gestisciErrore(ex);
        }
    }

    /**
     * @brief Gestisce la richiesta di eliminare le occorrenze future della serie dell'occorrenza selezionata, dopo conferma (UC14).
     * @details Se la serie non ha occorrenze future il service lo segnala con un errore e
     * non cambia nulla (UC14 3a).
     */
    private void onEliminaSerie() {
        Prenotazione occorrenza = view.tabella.getSelectionModel().getSelectedItem();
        if (!UiUtil.chiediConferma("Eliminare tutte le occorrenze future della serie? Quelle già svolte restano.")) {
            return;
        }
        try {
            int eliminate = prenotazioneService.eliminaOccorrenzeFuture(occorrenza);
            UiUtil.mostraInformazione("Occorrenze eliminate: " + eliminate + ".");
            svuotaCampi();
            aggiorna();
        } catch (ValidationException | ConflictException | PersistenceException ex) {
            gestisciErrore(ex);
        }
    }

    /** @brief Applica i filtri per aula, docente e data e mostra le prenotazioni che li soddisfano (UC12). */
    private void onFiltra() {
        if (mostraFiltrate().isEmpty()) {
            UiUtil.mostraInformazione("Nessuna prenotazione corrisponde ai filtri.");
        }
    }

    /** @brief Toglie tutti i filtri e mostra tutte le prenotazioni. */
    private void onAzzeraFiltri() {
        view.cmbFiltroAula.setValue(null);
        view.cmbFiltroDocente.setValue(null);
        view.dpFiltroData.setValue(null);
        mostraFiltrate();
    }

    /**
     * @brief Mostra nella tabella le prenotazioni che soddisfano i filtri attuali.
     * @return le prenotazioni mostrate
     */
    private List<Prenotazione> mostraFiltrate() {
        List<Prenotazione> trovate = prenotazioneService.getPrenotazioni(view.cmbFiltroAula.getValue(),
                view.cmbFiltroDocente.getValue(), view.dpFiltroData.getValue());
        view.tabella.getItems().setAll(trovate);
        return trovate;
    }

    /**
     * @brief Copia nei campi i dati della prenotazione selezionata.
     * @param prenotazione prenotazione selezionata, null se la selezione è stata tolta
     */
    private void mostraNeiCampi(Prenotazione prenotazione) {
        if (prenotazione == null) {
            return;
        }
        view.cmbAula.setValue(prenotazione.getAula());
        view.cmbDocente.setValue(prenotazione.getDocente());
        view.cmbTipo.setValue(prenotazione.getTipoAttivita());
        view.txtDenominazione.setText(prenotazione.getDenominazione());
        view.dpData.setValue(prenotazione.getData());
        view.txtOraInizio.setText(prenotazione.getOraInizio().toString());
        view.txtOraFine.setText(prenotazione.getOraFine().toString());
    }

    /** @brief Svuota i campi dei dati, spegne la ricorrenza e toglie la selezione dalla tabella. */
    private void svuotaCampi() {
        view.cmbAula.setValue(null);
        view.cmbDocente.setValue(null);
        view.cmbTipo.setValue(null);
        view.txtDenominazione.clear();
        view.dpData.setValue(null);
        view.txtOraInizio.clear();
        view.txtOraFine.clear();
        view.chkRicorrente.setSelected(false);
        view.dpFineSerie.setValue(null);
        view.tabella.getSelectionModel().clearSelection();
    }

    /**
     * @brief Comunica un errore all'Amministratore.
     * @details Dopo un errore di salvataggio l'Archivio ha ripristinato i dati precedenti,
     * quindi i dati vengono riletti.
     * @param ex eccezione intercettata
     */
    private void gestisciErrore(RuntimeException ex) {
        UiUtil.mostraErrore(ex.getMessage());
        if (ex instanceof PersistenceException) {
            aggiorna();
        }
    }
}
