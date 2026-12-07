package com.gruppo18.prenotazioneaule.model;

/**
 * @brief Tipo di attività per cui un'aula viene prenotata.
 *
 * @details Corrisponde ai quattro valori previsti dall'esigenza di dati ED03.
 */
public enum TipoAttivita {
    /** Lezione di un corso. */
    LEZIONE("Lezione"),
    /** Sessione d'esame. */
    ESAME("Esame"),
    /** Seminario o evento formativo. */
    SEMINARIO("Seminario"),
    /** Qualsiasi altra attività. */
    ALTRO("Altro");

    /** Etichetta mostrata nell'interfaccia. */
    private final String etichetta;

    TipoAttivita(String etichetta) {
        this.etichetta = etichetta;
    }

    /**
     * @brief Restituisce l'etichetta da mostrare all'utente.
     * @return il nome leggibile del tipo di attività
     */
    @Override
    public String toString() {
        return etichetta;
    }
}