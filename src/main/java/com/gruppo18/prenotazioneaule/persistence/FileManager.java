package com.gruppo18.prenotazioneaule.persistence;

import com.gruppo18.prenotazioneaule.exceptions.PersistenceException;
import com.gruppo18.prenotazioneaule.model.Prenotazione;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief Legge e scrive su file locale l'archivio dei dati e il programma esportato.
 *
 * @details L'archivio è salvato per serializzazione (ObjectOutputStream) in un unico file
 * binario, `archivio.bin`, dentro una cartella scelta alla creazione. Il file contiene un
 * oggetto DatiArchivio con aule, docenti e prenotazioni, così i riferimenti tra le
 * prenotazioni e le loro aule e docenti si ricostruiscono da soli alla lettura. Se il file non
 * esiste, il caricamento restituisce dati vuoti (NF03).
 *
 * La scrittura è prudente: i dati vanno prima in un file temporaneo che poi sostituisce
 * l'originale, così se la scrittura fallisce l'ultimo file valido resta integro (NF05).
 * Il programma esportato (UC17) è invece un normale file di testo leggibile.
 *
 * @par Requisiti coperti
 * NF03, NF04, NF05, UC17 (esportazione).
 */
public class FileManager {

    /** Nome del file dell'archivio nella cartella dei dati. */
    private static final String NOME_FILE = "archivio.bin";

    /** Cartella che contiene il file di archivio. */
    private final Path cartella;

    /**
     * @brief Crea un gestore che lavora nella cartella indicata.
     * @param cartella cartella del file di archivio; viene creata al primo salvataggio se manca
     */
    public FileManager(Path cartella) {
        this.cartella = cartella;
    }

    /**
     * @brief Carica aule, docenti e prenotazioni dal file `archivio.bin`.
     * @return i dati letti; dati vuoti se il file non esiste
     * @throws PersistenceException se il file esiste ma non è leggibile o non contiene un archivio valido
     */
    public DatiArchivio carica() {
        File file = cartella.resolve(NOME_FILE).toFile();
        if (!file.exists()) {
            return new DatiArchivio(new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
        }
        // il FileInputStream è una risorsa a sé: se l'intestazione del file non è valida il
        // costruttore di ObjectInputStream lancia un'eccezione e il file va chiuso comunque
        try (FileInputStream flusso = new FileInputStream(file);
             ObjectInputStream in = new ObjectInputStream(new BufferedInputStream(flusso))) {
            return (DatiArchivio) in.readObject();
        } catch (IOException | ClassNotFoundException | ClassCastException ex) {
            throw new PersistenceException("Impossibile leggere il file " + NOME_FILE
                    + ": non è un archivio valido.", ex);
        }
    }

    /**
     * @brief Salva aule, docenti e prenotazioni nel file `archivio.bin`.
     * @param dati dati da salvare
     * @throws PersistenceException se la scrittura fallisce; il file precedente resta integro
     */
    public void salva(DatiArchivio dati) {
        File temporaneo = cartella.resolve(NOME_FILE + ".tmp").toFile();
        try {
            Files.createDirectories(cartella);
            try (FileOutputStream flusso = new FileOutputStream(temporaneo);
                 ObjectOutputStream out = new ObjectOutputStream(new BufferedOutputStream(flusso))) {
                out.writeObject(dati);
            }
            Files.move(temporaneo.toPath(), cartella.resolve(NOME_FILE), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new PersistenceException("Impossibile salvare il file " + NOME_FILE + ".", ex);
        }
    }

    /**
     * @brief Esporta su un file di testo il programma di un'aula o di un docente (UC17).
     *
     * @details Dopo il titolo scrive una riga per ogni prenotazione, nell'ordine ricevuto (il
     * programma arriva già ordinato per giorno e fascia oraria da ProgrammaService), con data,
     * ora di inizio e fine, aula, docente, tipo e denominazione.
     *
     * @param file         file di destinazione scelto dall'Amministratore
     * @param titolo       titolo del programma (per esempio aula o docente e periodo)
     * @param prenotazioni prenotazioni da esportare
     * @throws PersistenceException se il file non può essere scritto
     */
    public void esportaProgramma(Path file, String titolo, List<Prenotazione> prenotazioni) {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file.toFile()), StandardCharsets.UTF_8))) {
            writer.write(titolo);
            writer.newLine();
            writer.newLine();
            for (Prenotazione p : prenotazioni) {
                writer.write(p.getData() + "  " + p.getOraInizio() + "-" + p.getOraFine()
                        + "  " + p.getAula() + "  " + p.getDocente()
                        + "  " + p.getTipoAttivita() + "  " + p.getDenominazione());
                writer.newLine();
            }
        } catch (IOException ex) {
            throw new PersistenceException("Impossibile scrivere il file " + file + ".", ex);
        }
    }
}
