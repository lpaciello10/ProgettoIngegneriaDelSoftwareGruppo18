package com.gruppo18.prenotazioneaule.ui;

import com.gruppo18.prenotazioneaule.exceptions.ConflictException;
import com.gruppo18.prenotazioneaule.exceptions.PersistenceException;
import com.gruppo18.prenotazioneaule.exceptions.ValidationException;
import com.gruppo18.prenotazioneaule.model.Docente;
import com.gruppo18.prenotazioneaule.service.DocenteService;
import java.util.List;

/**
 * @brief Controller dell'area "Docenti" (UC5, UC6, UC7, UC8).
 *
 * @details Collega DocenteView a DocenteService: legge i dati inseriti dall'Amministratore,
 * chiama il service e comunica l'esito. Mostra l'elenco ordinato per cognome e nome e il numero
 * totale dei docenti. Non contiene logica di business: mostra il messaggio delle eccezioni
 * (NF04). Prima di eliminare avvisa che verranno cancellate anche tutte le prenotazioni del
 * docente e chiede conferma (UC7 2a).
 *
 * @par Requisiti coperti
 * FI05-FI08, IU03.
 */
public class DocenteController {

    /** Service della logica di business sui docenti. */
    private final DocenteService docenteService;
    /** Vista controllata. */
    private final DocenteView view;

    /**
     * @brief Crea il controller, collega i comandi della vista e carica l'elenco dei docenti.
     * @param docenteService service dei docenti
     * @param view           vista dell'area Docenti
     */
    public DocenteController(DocenteService docenteService, DocenteView view) {
        this.docenteService = docenteService;
        this.view = view;

        view.btnModifica.disableProperty().bind(view.tabella.getSelectionModel().selectedItemProperty().isNull());
        view.btnElimina.disableProperty().bind(view.tabella.getSelectionModel().selectedItemProperty().isNull());

        view.btnRegistra.setOnAction(event -> onRegistra());
        view.btnModifica.setOnAction(event -> onModifica());
        view.btnElimina.setOnAction(event -> onElimina());
        view.btnSvuota.setOnAction(event -> svuotaCampi());
        view.btnCerca.setOnAction(event -> onCerca());
        view.btnMostraTutti.setOnAction(event -> aggiorna());
        view.tabella.getSelectionModel().selectedItemProperty()
                .addListener((osservato, vecchio, nuovo) -> mostraNeiCampi(nuovo));

        aggiorna();
    }

    /**
     * @brief Rilegge l'elenco ordinato dei docenti e il conteggio totale (UC8).
     * @details Chiamato dopo ogni modifica e quando l'Amministratore chiede di vedere tutti i docenti.
     */
    public void aggiorna() {
        mostra(docenteService.getDocenti());
    }

    /** @brief Gestisce la richiesta di registrare un nuovo docente (UC5). */
    private void onRegistra() {
        try {
            docenteService.registraDocente(view.txtNome.getText(), view.txtCognome.getText(),
                    view.txtEmail.getText());
            svuotaCampi();
            aggiorna();
        } catch (ValidationException | ConflictException | PersistenceException ex) {
            gestisciErrore(ex);
        }
    }

    /** @brief Gestisce la richiesta di modificare il docente selezionato con i dati dei campi (UC6). */
    private void onModifica() {
        Docente docente = view.tabella.getSelectionModel().getSelectedItem();
        try {
            docenteService.modificaDocente(docente, view.txtNome.getText(), view.txtCognome.getText(),
                    view.txtEmail.getText());
            svuotaCampi();
            aggiorna();
        } catch (ValidationException | ConflictException | PersistenceException ex) {
            gestisciErrore(ex);
        }
    }

    /**
     * @brief Gestisce la richiesta di eliminare il docente selezionato e le sue prenotazioni, dopo conferma (UC7).
     */
    private void onElimina() {
        Docente docente = view.tabella.getSelectionModel().getSelectedItem();
        if (!UiUtil.chiediConferma("Eliminare il docente " + docente
                + "?\nVerranno eliminate anche tutte le sue prenotazioni.")) {
            return;
        }
        try {
            docenteService.eliminaDocente(docente);
            svuotaCampi();
            aggiorna();
        } catch (ValidationException | PersistenceException ex) {
            gestisciErrore(ex);
        }
    }

    /**
     * @brief Gestisce la ricerca dei docenti per cognome o e-mail (UC8).
     * @details Se nessun docente corrisponde la tabella resta vuota e lo comunica (UC8 4a).
     */
    private void onCerca() {
        List<Docente> trovati = docenteService.cercaDocenti(view.txtCerca.getText());
        mostra(trovati);
        if (trovati.isEmpty()) {
            UiUtil.mostraInformazione("Nessun docente corrisponde alla ricerca.");
        }
    }

    /**
     * @brief Mostra nella tabella i docenti indicati e aggiorna il numero totale e quello dei risultati (UC8).
     * @param docenti docenti da mostrare
     */
    private void mostra(List<Docente> docenti) {
        view.tabella.getItems().setAll(docenti);
        view.lblTotale.setText("Docenti registrati: " + docenteService.contaDocenti()
                + " - mostrati: " + docenti.size());
    }

    /**
     * @brief Copia nei campi i dati del docente selezionato.
     * @param docente docente selezionato, null se la selezione è stata tolta
     */
    private void mostraNeiCampi(Docente docente) {
        if (docente == null) {
            return;
        }
        view.txtNome.setText(docente.getNome());
        view.txtCognome.setText(docente.getCognome());
        view.txtEmail.setText(docente.getEmail());
    }

    /** @brief Svuota i campi e toglie la selezione dalla tabella. */
    private void svuotaCampi() {
        view.txtNome.clear();
        view.txtCognome.clear();
        view.txtEmail.clear();
        view.tabella.getSelectionModel().clearSelection();
    }

    /**
     * @brief Comunica un errore all'Amministratore.
     * @details Dopo un errore di salvataggio l'Archivio ha ripristinato i dati precedenti,
     * quindi l'elenco viene riletto.
     * @param ex eccezione intercettata
     */
    private void gestisciErrore(RuntimeException ex) {
        UiUtil.mostraErrore(ex.getMessage());
        if (ex instanceof PersistenceException) {
            aggiorna();
        }
    }
}
