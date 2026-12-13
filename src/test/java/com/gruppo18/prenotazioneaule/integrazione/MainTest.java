package com.gruppo18.prenotazioneaule.integrazione;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import com.gruppo18.prenotazioneaule.exceptions.ConflictException;
import com.gruppo18.prenotazioneaule.model.Aula;
import com.gruppo18.prenotazioneaule.model.Docente;
import com.gruppo18.prenotazioneaule.model.PeriodoProgramma;
import com.gruppo18.prenotazioneaule.model.Prenotazione;
import com.gruppo18.prenotazioneaule.model.TipoAttivita;
import com.gruppo18.prenotazioneaule.persistence.Archivio;
import com.gruppo18.prenotazioneaule.persistence.FileManager;
import com.gruppo18.prenotazioneaule.service.AulaService;
import com.gruppo18.prenotazioneaule.service.DocenteService;
import com.gruppo18.prenotazioneaule.service.PrenotazioneService;
import com.gruppo18.prenotazioneaule.service.ProgrammaService;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Test di integrazione: i quattro service lavorano insieme su un unico Archivio che salva su un
 * file vero. Dopo ogni "chiusura" l'applicazione viene "riaperta" ricreando FileManager, Archivio e
 * service, come accade al riavvio (NF03).
 */
public class MainTest {

    private static final LocalTime H9 = LocalTime.of(9, 0);
    private static final LocalTime H11 = LocalTime.of(11, 0);
    private static final LocalDate LUN_14 = LocalDate.of(2026, 12, 14);
    private static final Clock OROLOGIO = Clock.fixed(Instant.parse("2026-12-10T10:00:00Z"), ZoneId.of("UTC"));

    @TempDir
    Path cartellaTemporanea;

    private Path cartella;
    private Archivio archivio;
    private AulaService aule;
    private DocenteService docenti;
    private PrenotazioneService prenotazioni;
    private ProgrammaService programma;

    @BeforeEach
    public void setUp() throws IOException {
        cartella = Files.createDirectory(cartellaTemporanea.resolve("dati"));
        avvia();
    }

    /** Crea da zero tutti gli oggetti, come fa MainApp all'avvio. */
    private void avvia() {
        FileManager fileManager = new FileManager(cartella);
        archivio = new Archivio(fileManager);
        aule = new AulaService(archivio);
        docenti = new DocenteService(archivio);
        prenotazioni = new PrenotazioneService(archivio, OROLOGIO);
        programma = new ProgrammaService(archivio, fileManager);
    }

    @Test
    public void alPrimoAvvioSenzaFileLArchivioEVuoto() {
        assertTrue(aule.getAule().isEmpty());
        assertEquals(0, docenti.contaDocenti());
        assertTrue(prenotazioni.getPrenotazioni(null, null, null).isEmpty());
    }

    @Test
    public void iDatiSopravvivonoAlRiavvioEIRiferimentiRestanoCondivisi() {
        Aula a = aule.registraAula("A1", "Aula Magna", "Edificio F", 2, 100);
        Docente d = docenti.registraDocente("Mario", "Rossi", "mario.rossi@unisa.it");
        prenotazioni.registraPrenotazioneSingola(a, d, TipoAttivita.LEZIONE, "Analisi", LUN_14, H9, H11);

        avvia();

        assertEquals(1, aule.getAule().size());
        assertEquals(1, docenti.contaDocenti());
        Prenotazione p = prenotazioni.getPrenotazioni(null, null, null).get(0);
        assertEquals("Analisi", p.getDenominazione());
        // la prenotazione riferisce gli stessi oggetti presenti negli elenchi
        assertSame(aule.getAule().get(0), p.getAula());
        assertSame(docenti.getDocenti().get(0), p.getDocente());
    }

    @Test
    public void ilControlloDeiConflittiVaAncheDopoIlRiavvio() {
        Aula a = aule.registraAula("A1", "Aula Magna", "Edificio F", 2, 100);
        Docente d = docenti.registraDocente("Mario", "Rossi", "mario.rossi@unisa.it");
        prenotazioni.registraPrenotazioneSingola(a, d, TipoAttivita.LEZIONE, "Analisi", LUN_14, H9, H11);

        avvia();

        Aula aRicaricata = aule.getAule().get(0);
        Docente altro = docenti.registraDocente("Anna", "Bianchi", "anna.bianchi@unisa.it");
        try {
            prenotazioni.registraPrenotazioneSingola(aRicaricata, altro, TipoAttivita.ESAME, "Esame",
                    LUN_14, LocalTime.of(10, 0), LocalTime.of(12, 0));
            fail("era attesa una ConflictException");
        } catch (ConflictException atteso) {
            assertEquals(1, prenotazioni.getPrenotazioni(null, null, null).size());
        }
    }

    @Test
    public void laModificaDiUnAulaSiVedeNellePrenotazioniAncheDopoIlRiavvio() {
        Aula a = aule.registraAula("A1", "Aula Magna", "Edificio F", 2, 100);
        Docente d = docenti.registraDocente("Mario", "Rossi", "mario.rossi@unisa.it");
        prenotazioni.registraPrenotazioneSingola(a, d, TipoAttivita.LEZIONE, "Analisi", LUN_14, H9, H11);
        aule.modificaAula(a, "A9", "Aula Rinnovata", "Edificio F", 2, 100);

        avvia();

        Prenotazione p = prenotazioni.getPrenotazioni(null, null, null).get(0);
        assertEquals("A9", p.getAula().getCodice());
        assertEquals("Aula Rinnovata", p.getAula().getNome());
    }

    @Test
    public void unAulaConPrenotazioniNonSiEliminaMaDopoLeEliminazioniSi() {
        Aula a = aule.registraAula("A1", "Aula Magna", "Edificio F", 2, 100);
        Docente d = docenti.registraDocente("Mario", "Rossi", "mario.rossi@unisa.it");
        Prenotazione p = prenotazioni.registraPrenotazioneSingola(a, d, TipoAttivita.LEZIONE, "Analisi",
                LUN_14, H9, H11);
        try {
            aule.eliminaAula(a);
            fail("era attesa una ConflictException");
        } catch (ConflictException atteso) {
            assertEquals(1, aule.getAule().size());
        }
        prenotazioni.eliminaPrenotazioneSingola(p);
        aule.eliminaAula(a);
        avvia();
        assertTrue(aule.getAule().isEmpty());
    }

    @Test
    public void eliminareUnDocenteEliminaLeSuePrenotazioniELiberaLeAuleAncheDopoIlRiavvio() {
        Aula a = aule.registraAula("A1", "Aula Magna", "Edificio F", 2, 100);
        Docente rossi = docenti.registraDocente("Mario", "Rossi", "mario.rossi@unisa.it");
        Docente bianchi = docenti.registraDocente("Anna", "Bianchi", "anna.bianchi@unisa.it");
        prenotazioni.registraPrenotazioneRicorrente(a, rossi, TipoAttivita.LEZIONE, "Corso",
                LUN_14, H9, H11, LUN_14.plusWeeks(3));
        prenotazioni.registraPrenotazioneSingola(a, bianchi, TipoAttivita.ESAME, "Esame",
                LUN_14, LocalTime.of(14, 0), LocalTime.of(16, 0));
        assertEquals(5, prenotazioni.getPrenotazioni(null, null, null).size());

        docenti.eliminaDocente(rossi);
        avvia();

        List<Prenotazione> rimaste = prenotazioni.getPrenotazioni(null, null, null);
        assertEquals(1, rimaste.size());
        assertEquals("Bianchi", rimaste.get(0).getDocente().getCognome());
        // le fasce del docente eliminato sono di nuovo libere
        assertEquals(1, prenotazioni.cercaAuleDisponibili(LUN_14, H9, H11, null).size());
    }

    @Test
    public void laSerieRifiutataPerConflittoNonLasciaNullaNemmenoSuFile() {
        Aula a = aule.registraAula("A1", "Aula Magna", "Edificio F", 2, 100);
        Docente rossi = docenti.registraDocente("Mario", "Rossi", "mario.rossi@unisa.it");
        Docente bianchi = docenti.registraDocente("Anna", "Bianchi", "anna.bianchi@unisa.it");
        prenotazioni.registraPrenotazioneSingola(a, bianchi, TipoAttivita.ESAME, "Esame",
                LUN_14.plusWeeks(2), H9, H11);
        try {
            prenotazioni.registraPrenotazioneRicorrente(a, rossi, TipoAttivita.LEZIONE, "Corso",
                    LUN_14, H9, H11, LUN_14.plusWeeks(4));
            fail("era attesa una ConflictException");
        } catch (ConflictException atteso) {
            // niente occorrenze parziali in memoria...
            assertEquals(1, prenotazioni.getPrenotazioni(null, null, null).size());
        }
        // ...e nemmeno nel file
        avvia();
        assertEquals(1, prenotazioni.getPrenotazioni(null, null, null).size());
    }

    @Test
    public void dallaSerieAlleEliminazioniELEsportazioneDelProgramma() throws IOException {
        Aula a = aule.registraAula("A1", "Aula Magna", "Edificio F", 2, 100);
        Docente d = docenti.registraDocente("Mario", "Rossi", "mario.rossi@unisa.it");
        // 26/11, 3/12, 10/12 (gia' iniziata), 17/12, 24/12
        List<Prenotazione> serie = prenotazioni.registraPrenotazioneRicorrente(a, d, TipoAttivita.LEZIONE,
                "Corso", LocalDate.of(2026, 11, 26), H9, H11, LocalDate.of(2026, 12, 24));
        assertEquals(5, serie.size());

        // una singola occorrenza
        prenotazioni.eliminaOccorrenza(serie.get(3));
        assertEquals(4, prenotazioni.getPrenotazioni(null, null, null).size());

        // le occorrenze future rimaste (solo il 24/12)
        assertEquals(1, prenotazioni.eliminaOccorrenzeFuture(serie.get(0)));
        avvia();
        assertEquals(3, prenotazioni.getPrenotazioni(null, null, null).size());

        // programma settimanale della settimana del 7-13/12 ed esportazione
        a = aule.getAule().get(0);
        List<Prenotazione> settimana = programma.getProgrammaAula(a, LocalDate.of(2026, 12, 9),
                PeriodoProgramma.SETTIMANALE);
        assertEquals(1, settimana.size());
        Path file = cartella.resolve("programma.txt");
        programma.esportaProgramma("Programma settimanale A1", settimana, file);
        List<String> righe = Files.readAllLines(file, StandardCharsets.UTF_8);
        assertEquals("Programma settimanale A1", righe.get(0));
        assertTrue(righe.get(2).contains("2026-12-10"));
        assertFalse(righe.get(2).contains("2026-12-03"));
    }
}
