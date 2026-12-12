package com.gruppo18.prenotazioneaule.persistence;

import com.gruppo18.prenotazioneaule.model.Aula;
import com.gruppo18.prenotazioneaule.model.Docente;
import com.gruppo18.prenotazioneaule.model.Prenotazione;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief Contenitore serializzabile di aule, docenti e prenotazioni, salvato su file in un colpo solo.
 *
 * @details Le tre liste vengono scritte insieme in un unico oggetto: in questo modo ogni
 * prenotazione, dopo la lettura, continua a riferirsi alla stessa aula e allo stesso docente
 * presenti nelle altre due liste (e non a copie). Non applica nessuna regola: serve solo a
 * trasportare i dati tra Archivio e FileManager.
 *
 * @see FileManager
 */
public class DatiArchivio implements Serializable {

    /** Versione di serializzazione, usata per salvare l'oggetto su file (NF03). */
    private static final long serialVersionUID = 1L;

    /** Aule da salvare o appena lette. */
    private final ArrayList<Aula> aule;
    /** Docenti da salvare o appena letti. */
    private final ArrayList<Docente> docenti;
    /** Prenotazioni da salvare o appena lette. */
    private final ArrayList<Prenotazione> prenotazioni;

    /**
     * @brief Crea il contenitore copiando le liste ricevute (gli elementi restano gli stessi oggetti).
     * @param aule         aule
     * @param docenti      docenti
     * @param prenotazioni prenotazioni
     */
    public DatiArchivio(List<Aula> aule, List<Docente> docenti, List<Prenotazione> prenotazioni) {
        this.aule = new ArrayList<>(aule);
        this.docenti = new ArrayList<>(docenti);
        this.prenotazioni = new ArrayList<>(prenotazioni);
    }

    /**
     * @brief Restituisce le aule contenute.
     * @return la lista delle aule
     */
    public List<Aula> getAule() {
        return aule;
    }

    /**
     * @brief Restituisce i docenti contenuti.
     * @return la lista dei docenti
     */
    public List<Docente> getDocenti() {
        return docenti;
    }

    /**
     * @brief Restituisce le prenotazioni contenute.
     * @return la lista delle prenotazioni
     */
    public List<Prenotazione> getPrenotazioni() {
        return prenotazioni;
    }
}
