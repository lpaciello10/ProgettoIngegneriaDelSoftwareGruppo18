package com.gruppo18.prenotazioneaule.ui;

import com.gruppo18.prenotazioneaule.service.PrenotazioneService;
import javafx.scene.Node;

/**
 * @brief Controller dell'area "Disponibilità" (UC9).
 *
 * @details Raccoglie data, orario di inizio, orario di fine e capienza minima facoltativa, chiede
 * a PrenotazioneService le aule libere e le comunica all'Amministratore. Se non c'è nessuna aula
 * disponibile lo segnala (UC9 5a). Operazione di sola lettura.
 *
 * @par Requisiti coperti
 * BF01, FI09.
 */
public class DisponibilitaController {

    /** Service che esegue la ricerca delle aule libere. */
    private final PrenotazioneService prenotazioneService;

    /**
     * @brief Crea il controller.
     * @param prenotazioneService service delle prenotazioni
     */
    public DisponibilitaController(PrenotazioneService prenotazioneService) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Restituisce la vista dell'area Disponibilità.
     * @return l'elemento radice della vista
     */
    public Node getView() {
        throw new UnsupportedOperationException("TODO");
    }

    /** @brief Gestisce la richiesta di ricerca: legge i criteri e comunica le aule disponibili (UC9). */
    private void onCerca() {
        throw new UnsupportedOperationException("TODO");
    }
}
