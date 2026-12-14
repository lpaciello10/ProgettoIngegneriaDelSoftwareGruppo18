package com.gruppo18.prenotazioneaule.persistence;

import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import com.gruppo18.prenotazioneaule.exceptions.PersistenceException;
import com.gruppo18.prenotazioneaule.model.Aula;
import com.gruppo18.prenotazioneaule.model.Docente;
import com.gruppo18.prenotazioneaule.model.Prenotazione;
import com.gruppo18.prenotazioneaule.model.TipoAttivita;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Test di Archivio: aggiunta, rimozione e ricerca dei dati, salvataggio e ricaricamento,
 * ripristino dei dati se il salvataggio fallisce (NF05).
 */
public class ArchivioTest {

    @TempDir
    Path cartellaTemporanea;

    private FileManager fileManager;
    private Archivio archivio;
    private Aula aula;
    private Docente docente;
    private Prenotazione p1;
    private Prenotazione p2;

    @BeforeEach
    public void setUp() throws IOException {
        fileManager = new FileManager(Files.createDirectory(cartellaTemporanea.resolve("dati")));
        archivio = new Archivio(fileManager);
        aula = new Aula("A1", "Aula 1", "Edificio F", 1, 100);
        docente = new Docente("Mario", "Rossi", "mario.rossi@unisa.it");
        p1 = new Prenotazione("id1", null, aula, docente, TipoAttivita.LEZIONE, "Analisi",
                LocalDate.of(2026, 12, 14), LocalTime.of(9, 0), LocalTime.of(11, 0));
        p2 = new Prenotazione("id2", null, aula, docente, TipoAttivita.ESAME, "Esame",
                LocalDate.of(2026, 12, 15), LocalTime.of(9, 0), LocalTime.of(11, 0));
    }

    @Test
    public void unArchivioNuovoEVuoto() {
        assertTrue(archivio.getAule().isEmpty());
        assertTrue(archivio.getDocenti().isEmpty());
        assertTrue(archivio.getPrenotazioni().isEmpty());
    }

    @Test
    public void aggiungiERimuoviAula() {
        archivio.aggiungiAula(aula);
        assertEquals(1, archivio.getAule().size());
        archivio.rimuoviAula(aula);
        assertTrue(archivio.getAule().isEmpty());
    }

    @Test
    public void aggiungiERimuoviDocente() {
        archivio.aggiungiDocente(docente);
        assertEquals(1, archivio.getDocenti().size());
        archivio.rimuoviDocente(docente);
        assertTrue(archivio.getDocenti().isEmpty());
    }

    @Test
    public void aggiungiERimuoviPrenotazioni() {
        archivio.aggiungiPrenotazioni(Arrays.asList(p1, p2));
        assertEquals(2, archivio.getPrenotazioni().size());
        archivio.rimuoviPrenotazioni(Arrays.asList(p1));
        assertEquals(1, archivio.getPrenotazioni().size());
        assertSame(p2, archivio.getPrenotazioni().get(0));
    }

    @Test
    public void rimuovereUnElementoNonPresenteNonFaNulla() {
        archivio.aggiungiAula(aula);
        archivio.rimuoviAula(new Aula("Z9", "Altra", "F", 0, 10));
        assertEquals(1, archivio.getAule().size());
    }

    @Test
    public void leListeRestituiteNonSonoModificabiliDallEsterno() {
        assertThrows(UnsupportedOperationException.class, () -> {
            archivio.getAule().add(aula);
        });
    }

    @Test
    public void trovaAulaPerCodice() {
        archivio.aggiungiAula(aula);
        assertSame(aula, archivio.trovaAula("A1").get());
    }

    @Test
    public void trovaAulaInesistenteRestituisceVuoto() {
        archivio.aggiungiAula(aula);
        assertFalse(archivio.trovaAula("B2").isPresent());
        assertFalse(archivio.trovaAula("a1").isPresent());
    }

    @Test
    public void trovaDocentePerEmail() {
        archivio.aggiungiDocente(docente);
        assertSame(docente, archivio.trovaDocente("mario.rossi@unisa.it").get());
    }

    @Test
    public void trovaDocenteInesistenteRestituisceVuoto() {
        archivio.aggiungiDocente(docente);
        assertFalse(archivio.trovaDocente("altro@unisa.it").isPresent());
    }

    @Test
    public void salvaERicaricaConUnNuovoArchivio() {
        archivio.aggiungiAula(aula);
        archivio.aggiungiDocente(docente);
        archivio.aggiungiPrenotazioni(Arrays.asList(p1, p2));
        archivio.salva();

        Archivio riaperto = new Archivio(fileManager);
        assertEquals(1, riaperto.getAule().size());
        assertEquals(1, riaperto.getDocenti().size());
        assertEquals(2, riaperto.getPrenotazioni().size());
        // le prenotazioni riferiscono ancora gli stessi oggetti Aula e Docente dell'elenco
        for (Prenotazione p : riaperto.getPrenotazioni()) {
            assertSame(riaperto.getAule().get(0), p.getAula());
            assertSame(riaperto.getDocenti().get(0), p.getDocente());
        }
    }

    @Test
    public void caricaScartaLeModificheNonSalvate() {
        archivio.aggiungiAula(aula);
        archivio.salva();
        archivio.aggiungiAula(new Aula("B2", "Aula 2", "F", 1, 50));
        archivio.carica();
        assertEquals(1, archivio.getAule().size());
    }

    @Test
    public void unSalvataggioFallitoRipristinaLUltimoStatoValidoESegnalaLErrore() throws IOException {
        archivio.aggiungiAula(aula);
        archivio.salva();
        // si rende impossibile la scrittura: il file temporaneo e' una cartella
        Files.createDirectory(cartellaTemporanea.resolve("dati").resolve("archivio.bin.tmp"));
        archivio.aggiungiAula(new Aula("B2", "Aula 2", "F", 1, 50));
        try {
            archivio.salva();
            fail("era attesa una PersistenceException");
        } catch (PersistenceException atteso) {
            // memoria e file sono di nuovo allineati: la modifica non salvata e' stata annullata
            assertEquals(1, archivio.getAule().size());
            assertEquals("A1", archivio.getAule().get(0).getCodice());
        }
    }

    @Test
    public void apriUnArchivioConFileDanneggiatoDaPersistenceException() throws IOException {
        assertThrows(PersistenceException.class, () -> {
            Files.write(cartellaTemporanea.resolve("dati").resolve("archivio.bin"),
                    new byte[] {1, 2, 3});
            new Archivio(fileManager);
        });
    }

    @Test
    public void datiArchivioCopiaLeListeEConservaGliOggetti() {
        List<Aula> aule = new ArrayList<>();
        aule.add(aula);
        List<Docente> docenti = new ArrayList<>();
        docenti.add(docente);
        List<Prenotazione> prenotazioni = new ArrayList<>();
        prenotazioni.add(p1);
        DatiArchivio dati = new DatiArchivio(aule, docenti, prenotazioni);
        assertSame(aula, dati.getAule().get(0));
        assertSame(docente, dati.getDocenti().get(0));
        assertSame(p1, dati.getPrenotazioni().get(0));
        // modificare le liste originali non cambia il contenitore: ne tiene una copia
        aule.clear();
        assertEquals(1, dati.getAule().size());
    }
}
