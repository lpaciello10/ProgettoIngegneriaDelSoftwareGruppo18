package com.gruppo18.prenotazioneaule.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.gruppo18.prenotazioneaule.exceptions.PersistenceException;
import com.gruppo18.prenotazioneaule.exceptions.ValidationException;
import com.gruppo18.prenotazioneaule.model.Aula;
import com.gruppo18.prenotazioneaule.model.Docente;
import com.gruppo18.prenotazioneaule.model.PeriodoProgramma;
import com.gruppo18.prenotazioneaule.model.Prenotazione;
import com.gruppo18.prenotazioneaule.model.TipoAttivita;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Test di ProgrammaService (UC17): programma giornaliero e settimanale (lunedi'-domenica) di
 * un'aula o di un docente, con i valori limite della settimana, ed esportazione su file.
 *
 * Calendario usato: mercoledi' 9/12/2026; la settimana va da lunedi' 7/12 a domenica 13/12.
 */
public class ProgrammaServiceTest extends ServiceTestBase {

    private static final LocalDate LUN_7 = LocalDate.of(2026, 12, 7);
    private static final LocalDate MER_9 = LocalDate.of(2026, 12, 9);
    private static final LocalDate DOM_13 = LocalDate.of(2026, 12, 13);

    private ProgrammaService service;
    private Aula a1;
    private Aula b2;
    private Docente rossi;
    private Docente bianchi;

    @BeforeEach
    public void setUp() {
        service = new ProgrammaService(archivio, fileManager);
        a1 = new Aula("A1", "Aula Magna", "Edificio F", 2, 100);
        b2 = new Aula("B2", "Laboratorio", "Edificio P", 1, 30);
        rossi = new Docente("Mario", "Rossi", "mario.rossi@unisa.it");
        bianchi = new Docente("Anna", "Bianchi", "anna.bianchi@unisa.it");
        archivio.aggiungiAula(a1);
        archivio.aggiungiAula(b2);
        archivio.aggiungiDocente(rossi);
        archivio.aggiungiDocente(bianchi);
    }

    private Prenotazione aggiungi(String id, Aula aula, Docente docente, LocalDate data, int oraInizio) {
        Prenotazione p = new Prenotazione(id, null, aula, docente, TipoAttivita.LEZIONE, "Corso " + id,
                data, LocalTime.of(oraInizio, 0), LocalTime.of(oraInizio + 1, 0));
        archivio.aggiungiPrenotazioni(Arrays.asList(p));
        return p;
    }

    // ---- programma giornaliero ----

    @Test
    public void ilProgrammaGiornalieroDellAulaContieneSoloQuelGiorno() {
        Prenotazione oggi = aggiungi("p1", a1, rossi, MER_9, 9);
        aggiungi("p2", a1, rossi, MER_9.plusDays(1), 9);
        aggiungi("p3", a1, rossi, MER_9.minusDays(1), 9);
        List<Prenotazione> programma = service.getProgrammaAula(a1, MER_9, PeriodoProgramma.GIORNALIERO);
        assertEquals(1, programma.size());
        assertSame(oggi, programma.get(0));
    }

    @Test
    public void ilProgrammaDellAulaNonContieneLePrenotazioniDelleAltreAule() {
        aggiungi("p1", a1, rossi, MER_9, 9);
        aggiungi("p2", b2, bianchi, MER_9, 9);
        List<Prenotazione> programma = service.getProgrammaAula(b2, MER_9, PeriodoProgramma.GIORNALIERO);
        assertEquals(1, programma.size());
        assertSame(b2, programma.get(0).getAula());
    }

    @Test
    public void ilProgrammaDelDocenteNonContieneLePrenotazioniDegliAltriDocenti() {
        aggiungi("p1", a1, rossi, MER_9, 9);
        aggiungi("p2", b2, bianchi, MER_9, 9);
        List<Prenotazione> programma = service.getProgrammaDocente(bianchi, MER_9, PeriodoProgramma.GIORNALIERO);
        assertEquals(1, programma.size());
        assertSame(bianchi, programma.get(0).getDocente());
    }

    @Test
    public void ilProgrammaDelDocenteComprendeAuleDiverse() {
        aggiungi("p1", a1, rossi, MER_9, 9);
        aggiungi("p2", b2, rossi, MER_9, 11);
        assertEquals(2, service.getProgrammaDocente(rossi, MER_9, PeriodoProgramma.GIORNALIERO).size());
    }

    @Test
    public void senzaPrenotazioniNelPeriodoIlProgrammaEVuoto() {
        aggiungi("p1", a1, rossi, MER_9.plusDays(20), 9);
        assertTrue(service.getProgrammaAula(a1, MER_9, PeriodoProgramma.GIORNALIERO).isEmpty());
        assertTrue(service.getProgrammaDocente(rossi, MER_9, PeriodoProgramma.SETTIMANALE).isEmpty());
    }

    @Test
    public void ilProgrammaEOrdinatoPerOraDiInizio() {
        aggiungi("tardi", a1, rossi, MER_9, 15);
        aggiungi("presto", a1, bianchi, MER_9, 8);
        aggiungi("meta", a1, rossi, MER_9, 11);
        List<Prenotazione> programma = service.getProgrammaAula(a1, MER_9, PeriodoProgramma.GIORNALIERO);
        assertEquals("presto", programma.get(0).getId());
        assertEquals("meta", programma.get(1).getId());
        assertEquals("tardi", programma.get(2).getId());
    }

    // ---- programma settimanale: valori limite ----

    @Test
    public void ilProgrammaSettimanaleVaDaLunediADomenicaIndipendentementeDalGiornoDiRiferimento() {
        aggiungi("lun", a1, rossi, LUN_7, 9);
        aggiungi("mer", a1, rossi, MER_9, 9);
        aggiungi("dom", a1, rossi, DOM_13, 9);
        // qualunque giorno della settimana come riferimento da' lo stesso risultato
        for (LocalDate riferimento : new LocalDate[] {LUN_7, MER_9, DOM_13}) {
            assertEquals(3, service.getProgrammaAula(a1, riferimento, PeriodoProgramma.SETTIMANALE).size());
        }
    }

    @Test
    public void ilLunediPrecedenteEIlLunediSuccessivoSonoEsclusi() {
        aggiungi("domPrima", a1, rossi, LUN_7.minusDays(1), 9);
        aggiungi("lunDopo", a1, rossi, DOM_13.plusDays(1), 9);
        aggiungi("dentro", a1, rossi, MER_9, 9);
        List<Prenotazione> programma = service.getProgrammaAula(a1, MER_9, PeriodoProgramma.SETTIMANALE);
        assertEquals(1, programma.size());
        assertEquals("dentro", programma.get(0).getId());
    }

    @Test
    public void ilProgrammaSettimanaleEOrdinatoPerDataEPoiPerOra() {
        aggiungi("gio-10", a1, rossi, MER_9.plusDays(1), 10);
        aggiungi("mer-15", a1, rossi, MER_9, 15);
        aggiungi("mer-08", a1, bianchi, MER_9, 8);
        List<Prenotazione> programma = service.getProgrammaAula(a1, MER_9, PeriodoProgramma.SETTIMANALE);
        assertEquals("mer-08", programma.get(0).getId());
        assertEquals("mer-15", programma.get(1).getId());
        assertEquals("gio-10", programma.get(2).getId());
    }

    @Test
    public void ilProgrammaGiornalieroNonEIlSettimanale() {
        aggiungi("mer", a1, rossi, MER_9, 9);
        aggiungi("gio", a1, rossi, MER_9.plusDays(1), 9);
        assertEquals(1, service.getProgrammaAula(a1, MER_9, PeriodoProgramma.GIORNALIERO).size());
        assertEquals(2, service.getProgrammaAula(a1, MER_9, PeriodoProgramma.SETTIMANALE).size());
    }

    // ---- parametri mancanti ----

    @Test
    public void ilProgrammaDellAulaRichiedeLAula() {
        assertThrows(ValidationException.class, () -> {
            service.getProgrammaAula(null, MER_9, PeriodoProgramma.GIORNALIERO);
        });
    }

    @Test
    public void ilProgrammaDelDocenteRichiedeIlDocente() {
        assertThrows(ValidationException.class, () -> {
            service.getProgrammaDocente(null, MER_9, PeriodoProgramma.GIORNALIERO);
        });
    }

    @Test
    public void ilProgrammaRichiedeIlGiorno() {
        assertThrows(ValidationException.class, () -> {
            service.getProgrammaAula(a1, null, PeriodoProgramma.GIORNALIERO);
        });
    }

    @Test
    public void ilProgrammaRichiedeIlPeriodo() {
        assertThrows(ValidationException.class, () -> {
            service.getProgrammaDocente(rossi, MER_9, null);
        });
    }

    // ---- esportazione ----

    @Test
    public void esportaProgrammaScriveIlFileConTitoloEPrenotazioni() throws IOException {
        aggiungi("p1", a1, rossi, MER_9, 9);
        List<Prenotazione> programma = service.getProgrammaAula(a1, MER_9, PeriodoProgramma.GIORNALIERO);
        Path file = cartella.resolve("programma.txt");
        service.esportaProgramma("Programma dell'aula A1", programma, file);
        List<String> righe = Files.readAllLines(file, StandardCharsets.UTF_8);
        assertEquals("Programma dell'aula A1", righe.get(0));
        assertTrue(righe.get(2).contains("2026-12-09"));
        assertTrue(righe.get(2).contains("09:00-10:00"));
        assertTrue(righe.get(2).contains("Corso p1"));
    }

    @Test
    public void esportareNonModificaLArchivio() throws IOException {
        aggiungi("p1", a1, rossi, MER_9, 9);
        service.esportaProgramma("Titolo", service.getProgrammaAula(a1, MER_9, PeriodoProgramma.GIORNALIERO),
                cartella.resolve("programma.txt"));
        assertEquals(1, archivio.getPrenotazioni().size());
    }

    @Test
    public void unErroreDiEsportazioneDaPersistenceExceptionEManteneIntegroLArchivio() {
        aggiungi("p1", a1, rossi, MER_9, 9);
        Path fileImpossibile = cartella.resolve("non").resolve("esiste").resolve("programma.txt");
        try {
            service.esportaProgramma("Titolo",
                    service.getProgrammaAula(a1, MER_9, PeriodoProgramma.GIORNALIERO), fileImpossibile);
            throw new AssertionError("era attesa una PersistenceException");
        } catch (PersistenceException atteso) {
            assertEquals(1, archivio.getPrenotazioni().size());
        }
    }
}
