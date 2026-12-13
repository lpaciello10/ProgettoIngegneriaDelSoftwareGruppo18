package com.gruppo18.prenotazioneaule.ui;

import com.gruppo18.prenotazioneaule.exceptions.ValidationException;
import com.gruppo18.prenotazioneaule.model.Aula;
import com.gruppo18.prenotazioneaule.service.PrenotazioneService;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * @brief Controller dell'area "Disponibilità" (UC9).
 *
 * @details Legge data, orario di inizio, orario di fine e capienza minima facoltativa, chiede a
 * PrenotazioneService le aule libere e le mostra. Se non c'è nessuna aula disponibile lo
 * segnala (UC9 5a). Operazione di sola lettura.
 *
 * @par Requisiti coperti
 * BF01, FI09.
 */
public class DisponibilitaController {

    /** Service che esegue la ricerca delle aule libere. */
    private final PrenotazioneService prenotazioneService;
    /** Vista controllata. */
    private final DisponibilitaView view;

    /**
     * @brief Crea il controller e collega il comando di ricerca della vista.
     * @param prenotazioneService service delle prenotazioni
     * @param view                vista dell'area Disponibilità
     */
    public DisponibilitaController(PrenotazioneService prenotazioneService, DisponibilitaView view) {
        this.prenotazioneService = prenotazioneService;
        this.view = view;
        view.btnCerca.setOnAction(event -> onCerca());
    }

    /**
     * @brief Gestisce la richiesta di ricerca: legge i criteri e mostra le aule disponibili (UC9).
     * @details Se un dato non è valido mostra il messaggio d'errore (UC9 4a); se non ci sono aule
     * libere lo scrive nell'etichetta dell'esito (UC9 5a).
     */
    private void onCerca() {
        try {
            LocalDate data = view.dpData.getValue();
            LocalTime oraInizio = UiUtil.leggiOra(view.txtOraInizio.getText(), "Ora di inizio");
            LocalTime oraFine = UiUtil.leggiOra(view.txtOraFine.getText(), "Ora di fine");
            Integer capienzaMinima = UiUtil.leggiInteroFacoltativo(view.txtCapienzaMinima.getText(), "Capienza minima");
            List<Aula> libere = prenotazioneService.cercaAuleDisponibili(data, oraInizio, oraFine, capienzaMinima);
            view.tabella.getItems().setAll(libere);
            if (libere.isEmpty()) {
                view.lblEsito.setText("Nessuna aula disponibile nella fascia richiesta.");
            } else {
                view.lblEsito.setText("Aule disponibili: " + libere.size());
            }
        } catch (ValidationException ex) {
            UiUtil.mostraErrore(ex.getMessage());
        }
    }
}
