package com.gruppo18.prenotazioneaule.model;

/**
 * @brief Periodo di riferimento del programma di un'aula o di un docente (UC17, FI17).
 */
public enum PeriodoProgramma {
    /** Programma di un solo giorno. */
    GIORNALIERO("Giornaliero"),
    /** Programma della settimana (da lunedì a domenica) che contiene il giorno scelto. */
    SETTIMANALE("Settimanale");

    /** Etichetta mostrata nell'interfaccia. */
    private final String etichetta;

    PeriodoProgramma(String etichetta) {
        this.etichetta = etichetta;
    }

    /**
     * @brief Restituisce l'etichetta da mostrare all'utente.
     * @return il nome leggibile del periodo
     */
    @Override
    public String toString() {
        return etichetta;
    }
}