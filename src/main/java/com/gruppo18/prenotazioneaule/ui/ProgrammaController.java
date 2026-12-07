package com.gruppo18.prenotazioneaule.ui;

import com.gruppo18.prenotazioneaule.model.Prenotazione;
import com.gruppo18.prenotazioneaule.service.AulaService;
import com.gruppo18.prenotazioneaule.service.DocenteService;
import com.gruppo18.prenotazioneaule.service.ProgrammaService;
import javafx.scene.Node;
import java.util.List;

/**
 * @brief Controller dell'area "Programma" (UC17).
 *
 * @details Permette di scegliere un'aula o un docente, il periodo (giornaliero o settimanale) e
 * il giorno di riferimento, di consultare il programma e di esportarlo su un file locale.
 * Segnala se il programma è vuoto (UC17 2a) o se l'esportazione fallisce (UC17 4a).
 *
 * @par Requisiti coperti
 * FI17.
 */
public class ProgrammaController {

    /** Service del programma. */
    private final ProgrammaService programmaService;
    /** Service delle aule, usato per ottenere le aule tra cui scegliere. */
    private final AulaService aulaService;
    /** Service dei docenti, usato per ottenere i docenti tra cui scegliere. */
    private final DocenteService docenteService;
    /** Titolo del programma mostrato, usato anche come intestazione del file esportato. */
    private String titoloCorrente;
    /** Programma attualmente mostrato, quello che verrà esportato. */
    private List<Prenotazione> programmaCorrente;

    /**
     * @brief Crea il controller.
     * @param programmaService service del programma
     * @param aulaService      service delle aule
     * @param docenteService   service dei docenti
     */
    public ProgrammaController(ProgrammaService programmaService, AulaService aulaService,
                               DocenteService docenteService) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Restituisce la vista dell'area Programma.
     * @return l'elemento radice della vista
     */
    public Node getView() {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @brief Rilegge le aule e i docenti disponibili.
     * @details Chiamato quando l'Amministratore torna in quest'area.
     */
    public void aggiorna() {
        throw new UnsupportedOperationException("TODO");
    }

    /** @brief Gestisce la richiesta di mostrare il programma dell'aula selezionata per il periodo scelto (UC17). */
    private void onMostraAula() {
        throw new UnsupportedOperationException("TODO");
    }

    /** @brief Gestisce la richiesta di mostrare il programma del docente selezionato per il periodo scelto (UC17). */
    private void onMostraDocente() {
        throw new UnsupportedOperationException("TODO");
    }

    /** @brief Gestisce la richiesta di esportare su file il programma mostrato, segnalando l'esito (UC17). */
    private void onEsporta() {
        throw new UnsupportedOperationException("TODO");
    }
}
