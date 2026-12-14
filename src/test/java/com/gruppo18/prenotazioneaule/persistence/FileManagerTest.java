package com.gruppo18.prenotazioneaule.persistence;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.gruppo18.prenotazioneaule.exceptions.PersistenceException;
import com.gruppo18.prenotazioneaule.model.Aula;
import com.gruppo18.prenotazioneaule.model.Docente;
import com.gruppo18.prenotazioneaule.model.Prenotazione;
import com.gruppo18.prenotazioneaule.model.TipoAttivita;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Test di FileManager e DatiArchivio: salvataggio, caricamento, file mancante o danneggiato,
 * scrittura tramite file temporaneo ed esportazione del programma.
 */
public class FileManagerTest {

    @TempDir
    Path cartellaTemporanea;

    private Path cartella;
    private FileManager fileManager;

    @BeforeEach
    public void setUp() throws IOException {
        cartella = Files.createDirectory(cartellaTemporanea.resolve("dati"));
        fileManager = new FileManager(cartella);
    }

    private DatiArchivio datiDiEsempio() {
        Aula aula = new Aula("A1", "Aula 1", "Edificio F", 1, 100);
        Docente docente = new Docente("Mario", "Rossi", "mario.rossi@unisa.it");
        Prenotazione p = new Prenotazione("id1", null, aula, docente, TipoAttivita.LEZIONE, "Analisi",
                LocalDate.of(2026, 12, 14), LocalTime.of(9, 0), LocalTime.of(11, 0));
        List<Aula> aule = new ArrayList<>();
        aule.add(aula);
        List<Docente> docenti = new ArrayList<>();
        docenti.add(docente);
        List<Prenotazione> prenotazioni = new ArrayList<>();
        prenotazioni.add(p);
        return new DatiArchivio(aule, docenti, prenotazioni);
    }

    @Test
    public void senzaFileCaricaUnArchivioVuoto() {
        DatiArchivio dati = fileManager.carica();
        assertTrue(dati.getAule().isEmpty());
        assertTrue(dati.getDocenti().isEmpty());
        assertTrue(dati.getPrenotazioni().isEmpty());
    }

    @Test
    public void iDatiSalvatiVengonoRicaricatiUguali() {
        fileManager.salva(datiDiEsempio());
        DatiArchivio dati = fileManager.carica();
        assertEquals(1, dati.getAule().size());
        assertEquals(1, dati.getDocenti().size());
        assertEquals(1, dati.getPrenotazioni().size());
        assertEquals("A1", dati.getAule().get(0).getCodice());
        assertEquals("mario.rossi@unisa.it", dati.getDocenti().get(0).getEmail());
        Prenotazione p = dati.getPrenotazioni().get(0);
        assertEquals("id1", p.getId());
        assertEquals("Analisi", p.getDenominazione());
        assertEquals(LocalDate.of(2026, 12, 14), p.getData());
        assertEquals(LocalTime.of(9, 0), p.getOraInizio());
        assertEquals(TipoAttivita.LEZIONE, p.getTipoAttivita());
    }

    @Test
    public void dopoIlCaricamentoLePrenotazioniRiferisconoGliStessiOggettiDelleListe() {
        // salvando un unico oggetto DatiArchivio, i riferimenti condivisi restano condivisi
        fileManager.salva(datiDiEsempio());
        DatiArchivio dati = fileManager.carica();
        Prenotazione p = dati.getPrenotazioni().get(0);
        assertSame(dati.getAule().get(0), p.getAula());
        assertSame(dati.getDocenti().get(0), p.getDocente());
    }

    @Test
    public void salvareDueVolteSostituisceIlFile() {
        fileManager.salva(datiDiEsempio());
        fileManager.salva(new DatiArchivio(new ArrayList<Aula>(), new ArrayList<Docente>(),
                new ArrayList<Prenotazione>()));
        assertTrue(fileManager.carica().getAule().isEmpty());
    }

    @Test
    public void dopoIlSalvataggioNonRestaUnFileTemporaneo() {
        fileManager.salva(datiDiEsempio());
        assertTrue(cartella.resolve("archivio.bin").toFile().exists());
        assertFalse(cartella.resolve("archivio.bin.tmp").toFile().exists());
    }

    @Test
    public void salvaCreaLaCartellaSeNonEsiste() {
        Path nuova = cartella.resolve("sotto").resolve("cartella");
        new FileManager(nuova).salva(datiDiEsempio());
        assertTrue(nuova.resolve("archivio.bin").toFile().exists());
    }

    @Test
    public void unFileDanneggiatoDaPersistenceException() throws IOException {
        assertThrows(PersistenceException.class, () -> {
            Files.write(cartella.resolve("archivio.bin"), "non sono dati validi".getBytes(StandardCharsets.UTF_8));
            fileManager.carica();
        });
    }

    @Test
    public void unFileVuotoDaPersistenceException() throws IOException {
        assertThrows(PersistenceException.class, () -> {
            Files.write(cartella.resolve("archivio.bin"), new byte[0]);
            fileManager.carica();
        });
    }

    @Test
    public void salvareDoveLaCartellaEUnFileDaPersistenceException() throws IOException {
        assertThrows(PersistenceException.class, () -> {
            File unFile = Files.createFile(cartellaTemporanea.resolve("occupato")).toFile();
            new FileManager(unFile.toPath()).salva(datiDiEsempio());
        });
    }

    @Test
    public void unSalvataggioFallitoNonDanneggiaIlFileValido() throws IOException {
        fileManager.salva(datiDiEsempio());
        // il file temporaneo e' una cartella: la scrittura fallisce prima della sostituzione
        Files.createDirectory(cartella.resolve("archivio.bin.tmp"));
        try {
            fileManager.salva(new DatiArchivio(new ArrayList<Aula>(), new ArrayList<Docente>(),
                    new ArrayList<Prenotazione>()));
            org.junit.jupiter.api.Assertions.fail("era attesa una PersistenceException");
        } catch (PersistenceException atteso) {
            // l'ultimo archivio valido e' ancora quello di prima
            assertEquals(1, fileManager.carica().getAule().size());
        }
    }

    @Test
    public void esportaProgrammaScriveTitoloEUnaRigaPerPrenotazione() throws IOException {
        DatiArchivio dati = datiDiEsempio();
        Path file = cartella.resolve("programma.txt");
        fileManager.esportaProgramma(file, "Programma dell'aula A1", dati.getPrenotazioni());
        List<String> righe = Files.readAllLines(file, StandardCharsets.UTF_8);
        assertEquals("Programma dell'aula A1", righe.get(0));
        assertEquals("", righe.get(1));
        assertEquals(3, righe.size());
        String riga = righe.get(2);
        assertTrue(riga.contains("2026-12-14"));
        assertTrue(riga.contains("09:00-11:00"));
        assertTrue(riga.contains("A1 - Aula 1"));
        assertTrue(riga.contains("Rossi Mario"));
        assertTrue(riga.contains("Lezione"));
        assertTrue(riga.contains("Analisi"));
    }

    @Test
    public void esportaProgrammaVuotoScriveSoloIlTitolo() throws IOException {
        Path file = cartella.resolve("vuoto.txt");
        fileManager.esportaProgramma(file, "Titolo", Collections.<Prenotazione>emptyList());
        List<String> righe = Files.readAllLines(file, StandardCharsets.UTF_8);
        assertEquals("Titolo", righe.get(0));
        assertEquals(2, righe.size());
    }

    @Test
    public void esportaProgrammaConservaLeLettereAccentate() throws IOException {
        Path file = cartella.resolve("accenti.txt");
        fileManager.esportaProgramma(file, "Disponibilità e più", Collections.<Prenotazione>emptyList());
        assertEquals("Disponibilità e più", Files.readAllLines(file, StandardCharsets.UTF_8).get(0));
    }

    @Test
    public void esportareInUnaCartellaInesistenteDaPersistenceException() {
        assertThrows(PersistenceException.class, () -> {
            Path file = cartella.resolve("non").resolve("esiste").resolve("programma.txt");
            fileManager.esportaProgramma(file, "Titolo", Collections.<Prenotazione>emptyList());
        });
    }
}
