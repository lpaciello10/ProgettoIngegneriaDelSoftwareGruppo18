package com.gruppo18.prenotazioneaule.model;

import java.io.Serializable;

/**
 * @brief Aula universitaria che può essere prenotata (ED02).
 *
 * @details Un'aula è descritta da codice identificativo, nome, edificio, piano e capienza.
 * Il codice deve essere univoco nell'archivio (VC01): questo controllo non è fatto dalla
 * classe ma da AulaService, che è l'unico a modificare il codice (UC2).
 *
 * Le prenotazioni referenziano direttamente l'oggetto Aula, quindi quando l'aula viene
 * modificata (anche nel codice) le prenotazioni restano collegate ad essa senza ulteriori
 * aggiornamenti (postcondizione di UC2).
 *
 * Non viene ridefinito equals(): due aule sono la stessa aula solo se sono lo stesso oggetto.
 *
 * @see com.gruppo18.prenotazioneaule.service.AulaService
 */
public class Aula implements Serializable {

    /** Versione di serializzazione, usata per salvare l'oggetto su file (NF03). */
    private static final long serialVersionUID = 1L;

    /** Codice identificativo univoco dell'aula. */
    private String codice;
    /** Nome dell'aula. */
    private String nome;
    /** Edificio in cui si trova l'aula. */
    private String edificio;
    /** Piano dell'edificio. */
    private int piano;
    /** Capienza massima, in numero di posti (positiva). */
    private int capienza;

    /**
     * @brief Costruisce un'aula con i dati indicati.
     * @param codice   codice identificativo, già validato e univoco
     * @param nome     nome dell'aula, non vuoto
     * @param edificio edificio che ospita l'aula, non vuoto
     * @param piano    piano dell'edificio
     * @param capienza capienza massima, maggiore di zero
     * @pre I parametri sono già stati validati da AulaService (VC07).
     */
    public Aula(String codice, String nome, String edificio, int piano, int capienza) {
        this.codice = codice;
        this.nome = nome;
        this.edificio = edificio;
        this.piano = piano;
        this.capienza = capienza;
    }

    /**
     * @brief Restituisce il codice identificativo dell'aula.
     * @return il codice dell'aula
     */
    public String getCodice() {
        return codice;
    }

    /**
     * @brief Restituisce il nome dell'aula.
     * @return il nome dell'aula
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Restituisce l'edificio in cui si trova l'aula.
     * @return il nome dell'edificio
     */
    public String getEdificio() {
        return edificio;
    }

    /**
     * @brief Restituisce il piano in cui si trova l'aula.
     * @return il piano
     */
    public int getPiano() {
        return piano;
    }

    /**
     * @brief Restituisce la capienza dell'aula.
     * @return il numero massimo di posti
     */
    public int getCapienza() {
        return capienza;
    }

    /**
     * @brief Modifica il codice identificativo dell'aula.
     * @param codice nuovo codice
     * @pre L'unicità del codice (VC01) è stata verificata da AulaService.
     * @post getCodice() restituisce @p codice; le prenotazioni dell'aula restano collegate.
     */
    public void setCodice(String codice) {
        this.codice = codice;
    }

    /**
     * @brief Modifica il nome dell'aula.
     * @param nome nuovo nome, non vuoto
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * @brief Modifica l'edificio dell'aula.
     * @param edificio nuovo edificio, non vuoto
     */
    public void setEdificio(String edificio) {
        this.edificio = edificio;
    }

    /**
     * @brief Modifica il piano dell'aula.
     * @param piano nuovo piano
     */
    public void setPiano(int piano) {
        this.piano = piano;
    }

    /**
     * @brief Modifica la capienza dell'aula.
     * @param capienza nuova capienza, maggiore di zero
     */
    public void setCapienza(int capienza) {
        this.capienza = capienza;
    }

    /**
     * @brief Restituisce una descrizione breve, usata per presentare l'elemento all'Amministratore.
     * @return una stringa nel formato "codice - nome"
     */
    @Override
    public String toString() {
        return codice + " - " + nome;
    }
}