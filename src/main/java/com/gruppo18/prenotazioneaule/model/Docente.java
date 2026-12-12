package com.gruppo18.prenotazioneaule.model;

import java.io.Serializable;

/**
 * @brief Docente responsabile di una o più prenotazioni (ED01).
 *
 * @details Un docente è descritto da nome, cognome ed e-mail istituzionale. L'e-mail deve
 * essere univoca nell'archivio (VC02): il controllo è fatto da DocenteService, che è l'unico
 * a modificarla (UC6).
 *
 * Come per Aula, le prenotazioni referenziano direttamente l'oggetto Docente, quindi restano
 * collegate anche se nome, cognome o e-mail cambiano (postcondizione di UC6).
 * Non viene ridefinito equals().
 *
 * @see com.gruppo18.prenotazioneaule.service.DocenteService
 */
public class Docente implements Serializable {

    /** Versione di serializzazione, usata per salvare l'oggetto su file (NF03). */
    private static final long serialVersionUID = 1L;

    /** Nome del docente. */
    private String nome;
    /** Cognome del docente. */
    private String cognome;
    /** E-mail istituzionale univoca. */
    private String email;

    /**
     * @brief Costruisce un docente con i dati indicati.
     * @param nome    nome, non vuoto
     * @param cognome cognome, non vuoto
     * @param email   e-mail istituzionale, non vuota e univoca
     * @pre I parametri sono già stati validati da DocenteService (VC07).
     */
    public Docente(String nome, String cognome, String email) {
        this.nome = nome;
        this.cognome = cognome;
        this.email = email;
    }

    /**
     * @brief Restituisce il nome del docente.
     * @return il nome
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Restituisce il cognome del docente.
     * @return il cognome
     */
    public String getCognome() {
        return cognome;
    }

    /**
     * @brief Restituisce l'e-mail istituzionale del docente.
     * @return l'e-mail
     */
    public String getEmail() {
        return email;
    }

    /**
     * @brief Modifica il nome del docente.
     * @param nome nuovo nome, non vuoto
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * @brief Modifica il cognome del docente.
     * @param cognome nuovo cognome, non vuoto
     */
    public void setCognome(String cognome) {
        this.cognome = cognome;
    }

    /**
     * @brief Modifica l'e-mail istituzionale del docente.
     * @param email nuova e-mail
     * @pre L'unicità dell'e-mail (VC02) è stata verificata da DocenteService.
     * @post getEmail() restituisce @p email; le prenotazioni del docente restano collegate.
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * @brief Restituisce una descrizione breve, usata per presentare l'elemento all'Amministratore.
     * @return una stringa nel formato "cognome nome (email)"
     */
    @Override
    public String toString() {
        return cognome + " " + nome + " (" + email + ")";
    }
}