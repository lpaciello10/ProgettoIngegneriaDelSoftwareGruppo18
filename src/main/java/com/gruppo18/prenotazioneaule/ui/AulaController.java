package com.gruppo18.prenotazioneaule.ui;

import com.gruppo18.prenotazioneaule.exceptions.ConflictException;
import com.gruppo18.prenotazioneaule.exceptions.PersistenceException;
import com.gruppo18.prenotazioneaule.exceptions.ValidationException;
import com.gruppo18.prenotazioneaule.model.Aula;
import com.gruppo18.prenotazioneaule.service.AulaService;
import java.util.List;

/**
 * @brief Controller dell'area "Aule" (UC1, UC2, UC3, UC4).
 *
 * @details Collega AulaView ad AulaService: legge i dati inseriti dall'Amministratore, chiama il
 * service e comunica l'esito. Non contiene logica di business: intercetta ValidationException,
 * ConflictException e PersistenceException e ne mostra il messaggio (NF04). Prima di eliminare
 * chiede conferma (UC3 2a). Quando si seleziona un'aula nell'elenco i suoi dati compaiono nei
 * campi, e i comandi di modifica ed eliminazione sono abilitati solo se c'è una selezione.
 *
 * @par Requisiti coperti
 * FI01-FI04, IU01 (ricerca per codice), IU02 (elenco aule).
 */
public class AulaController {

    /** Service della logica di business sulle aule. */
    private final AulaService aulaService;
    /** Vista controllata. */
    private final AulaView view;

    /**
     * @brief Crea il controller, collega i comandi della vista e carica l'elenco delle aule.
     * @param aulaService service delle aule
     * @param view        vista dell'area Aule
     */
    public AulaController(AulaService aulaService, AulaView view) {
        this.aulaService = aulaService;
        this.view = view;

        view.btnModifica.disableProperty().bind(view.tabella.getSelectionModel().selectedItemProperty().isNull());
        view.btnElimina.disableProperty().bind(view.tabella.getSelectionModel().selectedItemProperty().isNull());

        view.btnRegistra.setOnAction(event -> onRegistra());
        view.btnModifica.setOnAction(event -> onModifica());
        view.btnElimina.setOnAction(event -> onElimina());
        view.btnSvuota.setOnAction(event -> svuotaCampi());
        view.btnCerca.setOnAction(event -> onCerca());
        view.btnMostraTutte.setOnAction(event -> aggiorna());
        view.tabella.getSelectionModel().selectedItemProperty()
                .addListener((osservato, vecchia, nuova) -> mostraNeiCampi(nuova));

        aggiorna();
    }

    /**
     * @brief Rilegge l'elenco completo delle aule dal service e lo mostra.
     * @details Chiamato dopo ogni modifica e quando l'Amministratore chiede di vedere tutte le aule.
     */
    public void aggiorna() {
        mostra(aulaService.getAule());
    }

    /**
     * @brief Gestisce la richiesta di registrare una nuova aula (UC1).
     * @details Legge i campi, chiama AulaService e, se va a buon fine, svuota i campi e aggiorna l'elenco.
     */
    private void onRegistra() {
        try {
            int piano = UiUtil.leggiIntero(view.txtPiano.getText(), "Piano");
            int capienza = UiUtil.leggiIntero(view.txtCapienza.getText(), "Capienza");
            aulaService.registraAula(view.txtCodice.getText(), view.txtNome.getText(),
                    view.txtEdificio.getText(), piano, capienza);
            svuotaCampi();
            aggiorna();
        } catch (ValidationException | ConflictException | PersistenceException ex) {
            gestisciErrore(ex);
        }
    }

    /**
     * @brief Gestisce la richiesta di modificare l'aula selezionata con i dati dei campi (UC2).
     */
    private void onModifica() {
        Aula aula = view.tabella.getSelectionModel().getSelectedItem();
        try {
            int piano = UiUtil.leggiIntero(view.txtPiano.getText(), "Piano");
            int capienza = UiUtil.leggiIntero(view.txtCapienza.getText(), "Capienza");
            aulaService.modificaAula(aula, view.txtCodice.getText(), view.txtNome.getText(),
                    view.txtEdificio.getText(), piano, capienza);
            svuotaCampi();
            aggiorna();
        } catch (ValidationException | ConflictException | PersistenceException ex) {
            gestisciErrore(ex);
        }
    }

    /**
     * @brief Gestisce la richiesta di eliminare l'aula selezionata, dopo conferma (UC3).
     * @details Se l'aula ha prenotazioni il service rifiuta l'eliminazione e il messaggio viene mostrato (UC3 3a).
     */
    private void onElimina() {
        Aula aula = view.tabella.getSelectionModel().getSelectedItem();
        if (!UiUtil.chiediConferma("Eliminare l'aula " + aula + "?")) {
            return;
        }
        try {
            aulaService.eliminaAula(aula);
            svuotaCampi();
            aggiorna();
        } catch (ValidationException | ConflictException | PersistenceException ex) {
            gestisciErrore(ex);
        }
    }

    /**
     * @brief Gestisce la ricerca delle aule per nome, codice e capienza minima (UC4).
     * @details Se nessuna aula corrisponde la tabella resta vuota e lo comunica (UC4 4a).
     */
    private void onCerca() {
        try {
            Integer capienzaMinima = UiUtil.leggiInteroFacoltativo(view.txtCercaCapienza.getText(), "Capienza minima");
            List<Aula> trovate = aulaService.cercaAule(view.txtCercaNome.getText(),
                    view.txtCercaCodice.getText(), capienzaMinima);
            mostra(trovate);
            if (trovate.isEmpty()) {
                UiUtil.mostraInformazione("Nessuna aula corrisponde ai criteri di ricerca.");
            }
        } catch (ValidationException ex) {
            gestisciErrore(ex);
        }
    }

    /**
     * @brief Mostra nella tabella le aule indicate.
     * @param aule aule da mostrare
     */
    private void mostra(List<Aula> aule) {
        view.tabella.getItems().setAll(aule);
    }

    /**
     * @brief Copia nei campi i dati dell'aula selezionata.
     * @param aula aula selezionata, null se la selezione è stata tolta
     */
    private void mostraNeiCampi(Aula aula) {
        if (aula == null) {
            return;
        }
        view.txtCodice.setText(aula.getCodice());
        view.txtNome.setText(aula.getNome());
        view.txtEdificio.setText(aula.getEdificio());
        view.txtPiano.setText(String.valueOf(aula.getPiano()));
        view.txtCapienza.setText(String.valueOf(aula.getCapienza()));
    }

    /** @brief Svuota i campi e toglie la selezione dalla tabella. */
    private void svuotaCampi() {
        view.txtCodice.clear();
        view.txtNome.clear();
        view.txtEdificio.clear();
        view.txtPiano.clear();
        view.txtCapienza.clear();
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
