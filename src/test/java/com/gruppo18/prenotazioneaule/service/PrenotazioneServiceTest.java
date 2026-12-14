package com.gruppo18.prenotazioneaule.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import com.gruppo18.prenotazioneaule.exceptions.ConflictException;
import com.gruppo18.prenotazioneaule.exceptions.ValidationException;
import com.gruppo18.prenotazioneaule.model.Aula;
import com.gruppo18.prenotazioneaule.model.Docente;
import com.gruppo18.prenotazioneaule.model.Prenotazione;
import com.gruppo18.prenotazioneaule.model.TipoAttivita;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Test di PrenotazioneService (UC9-UC16): ricerca delle aule libere, registrazione di prenotazioni
 * singole e ricorrenti, modifica, tre tipi di eliminazione ed elenco filtrato.
 *
 * L'orologio e' fisso al 10/12/2026 alle 10:00, cosi' i test sulle occorrenze future
 * non dipendono dal giorno in cui vengono eseguiti.
 */
public class PrenotazioneServiceTest extends ServiceTestBase {

    private static final LocalTime H9 = LocalTime.of(9, 0);
    private static final LocalTime H10 = LocalTime.of(10, 0);
    private static final LocalTime H11 = LocalTime.of(11, 0);
    private static final LocalTime H12 = LocalTime.of(12, 0);
    private static final LocalTime H13 = LocalTime.of(13, 0);
    private static final LocalDate LUN_14 = LocalDate.of(2026, 12, 14);

    private PrenotazioneService service;
    private Aula grande;     // A1, 100 posti
    private Aula piccola;    // B2, 30 posti
    private Docente rossi;
    private Docente bianchi;

    @BeforeEach
    public void setUp() {
        Clock orologio = Clock.fixed(Instant.parse("2026-12-10T10:00:00Z"), ZoneId.of("UTC"));
        service = new PrenotazioneService(archivio, orologio);
        grande = new Aula("A1", "Aula Magna", "Edificio F", 2, 100);
        piccola = new Aula("B2", "Laboratorio", "Edificio P", 1, 30);
        rossi = new Docente("Mario", "Rossi", "mario.rossi@unisa.it");
        bianchi = new Docente("Anna", "Bianchi", "anna.bianchi@unisa.it");
        archivio.aggiungiAula(piccola);   // inserite fuori ordine di proposito
        archivio.aggiungiAula(grande);
        archivio.aggiungiDocente(rossi);
        archivio.aggiungiDocente(bianchi);
    }

    private Prenotazione singola(Aula aula, Docente docente, LocalDate data, LocalTime da, LocalTime a) {
        return service.registraPrenotazioneSingola(aula, docente, TipoAttivita.LEZIONE, "Corso", data, da, a);
    }

    // =====================================================================
    // cercaAuleDisponibili (UC9)
    // =====================================================================

    @Test
    public void senzaPrenotazioniTutteLeAuleSonoLibereOrdinatePerCodice() {
        List<Aula> libere = service.cercaAuleDisponibili(LUN_14, H9, H11, null);
        assertEquals(2, libere.size());
        assertSame(grande, libere.get(0));
        assertSame(piccola, libere.get(1));
    }

    @Test
    public void unAulaPrenotataNellaStessaFasciaNonELibera() {
        singola(grande, rossi, LUN_14, H9, H11);
        List<Aula> libere = service.cercaAuleDisponibili(LUN_14, H9, H11, null);
        assertEquals(1, libere.size());
        assertSame(piccola, libere.get(0));
    }

    @Test
    public void unaSovrapposizioneParzialeRendeLAulaNonLibera() {
        singola(grande, rossi, LUN_14, H10, H12);
        assertEquals(1, service.cercaAuleDisponibili(LUN_14, H9, H11, null).size());
        assertEquals(1, service.cercaAuleDisponibili(LUN_14, H11, H13, null).size());
        assertEquals(1, service.cercaAuleDisponibili(LUN_14, H9, H13, null).size());
    }

    @Test
    public void unaFasciaAdiacenteNonRendeLAulaOccupata() {
        singola(grande, rossi, LUN_14, H10, H12);
        assertEquals(2, service.cercaAuleDisponibili(LUN_14, H9, H10, null).size());
        assertEquals(2, service.cercaAuleDisponibili(LUN_14, H12, H13, null).size());
    }

    @Test
    public void unaPrenotazioneInUnAltroGiornoNonRendeLAulaOccupata() {
        singola(grande, rossi, LUN_14, H9, H11);
        assertEquals(2, service.cercaAuleDisponibili(LUN_14.plusDays(1), H9, H11, null).size());
    }

    @Test
    public void leOccorrenzeDelleSerieRicorrentiRendonoLAulaOccupata() {
        service.registraPrenotazioneRicorrente(grande, rossi, TipoAttivita.LEZIONE, "Corso",
                LUN_14, H9, H11, LUN_14.plusWeeks(3));
        // la terza occorrenza cade il 28/12
        List<Aula> libere = service.cercaAuleDisponibili(LUN_14.plusWeeks(2), H9, H11, null);
        assertEquals(1, libere.size());
        assertSame(piccola, libere.get(0));
        // una settimana dopo la fine della serie l'aula e' di nuovo libera
        assertEquals(2, service.cercaAuleDisponibili(LUN_14.plusWeeks(4), H9, H11, null).size());
    }

    @Test
    public void laCapienzaMinimaEscludeLeAuleTroppoPiccole() {
        List<Aula> libere = service.cercaAuleDisponibili(LUN_14, H9, H11, 50);
        assertEquals(1, libere.size());
        assertSame(grande, libere.get(0));
    }

    @Test
    public void laCapienzaMinimaUgualeAllaCapienzaDellAulaLaIncludeEUnPostoInPiuLEscludeValoriLimite() {
        assertEquals(2, service.cercaAuleDisponibili(LUN_14, H9, H11, 30).size());
        assertEquals(1, service.cercaAuleDisponibili(LUN_14, H9, H11, 31).size());
        assertEquals(1, service.cercaAuleDisponibili(LUN_14, H9, H11, 100).size());
        assertEquals(0, service.cercaAuleDisponibili(LUN_14, H9, H11, 101).size());
    }

    @Test
    public void senzaAuleLibereLaListaEVuotaENonEUnErrore() {
        singola(grande, rossi, LUN_14, H9, H11);
        singola(piccola, bianchi, LUN_14, H9, H11);
        assertTrue(service.cercaAuleDisponibili(LUN_14, H10, H11, null).isEmpty());
    }

    @Test
    public void laRicercaNonModificaLArchivio() {
        singola(grande, rossi, LUN_14, H9, H11);
        service.cercaAuleDisponibili(LUN_14, H9, H11, 10);
        assertEquals(1, archivio.getPrenotazioni().size());
        assertEquals(2, archivio.getAule().size());
    }

    @Test
    public void laRicercaRifiutaLaDataMancante() {
        assertThrows(ValidationException.class, () -> {
            service.cercaAuleDisponibili(null, H9, H11, null);
        });
    }

    @Test
    public void laRicercaRifiutaOrarioMancante() {
        assertThrows(ValidationException.class, () -> {
            service.cercaAuleDisponibili(LUN_14, null, H11, null);
        });
    }

    @Test
    public void laRicercaRifiutaInizioUgualeAllaFine() {
        assertThrows(ValidationException.class, () -> {
            service.cercaAuleDisponibili(LUN_14, H9, H9, null);
        });
    }

    @Test
    public void laRicercaRifiutaInizioDopoLaFine() {
        assertThrows(ValidationException.class, () -> {
            service.cercaAuleDisponibili(LUN_14, H11, H9, null);
        });
    }

    @Test
    public void laRicercaRifiutaCapienzaMinimaZero() {
        assertThrows(ValidationException.class, () -> {
            service.cercaAuleDisponibili(LUN_14, H9, H11, 0);
        });
    }

    @Test
    public void laRicercaRifiutaCapienzaMinimaNegativa() {
        assertThrows(ValidationException.class, () -> {
            service.cercaAuleDisponibili(LUN_14, H9, H11, -1);
        });
    }

    // =====================================================================
    // registraPrenotazioneSingola (UC10)
    // =====================================================================

    @Test
    public void registraUnaPrenotazioneSingolaConTuttiIDati() {
        Prenotazione p = service.registraPrenotazioneSingola(grande, rossi, TipoAttivita.ESAME,
                "  Analisi 1  ", LUN_14, H9, H11);
        assertSame(grande, p.getAula());
        assertSame(rossi, p.getDocente());
        assertEquals(TipoAttivita.ESAME, p.getTipoAttivita());
        assertEquals("Analisi 1", p.getDenominazione());
        assertEquals(LUN_14, p.getData());
        assertEquals(H9, p.getOraInizio());
        assertEquals(H11, p.getOraFine());
        assertNull(p.getIdSerie());
        assertFalse(p.isRicorrente());
        assertTrue(archivio.getPrenotazioni().contains(p));
    }

    @Test
    public void laPrenotazioneSingolaVieneSalvataSuFile() {
        singola(grande, rossi, LUN_14, H9, H11);
        assertEquals(1, riapri().getPrenotazioni().size());
    }

    @Test
    public void ogniPrenotazioneHaUnIdentificativoDiverso() {
        Prenotazione a = singola(grande, rossi, LUN_14, H9, H11);
        Prenotazione b = singola(grande, rossi, LUN_14, H11, H13);
        assertNotEquals(a.getId(), b.getId());
    }

    @Test
    public void duePrenotazioniAdiacentiNellaStessaAulaSonoAmmesse() {
        singola(grande, rossi, LUN_14, H9, H11);
        singola(grande, rossi, LUN_14, H11, H13);
        assertEquals(2, archivio.getPrenotazioni().size());
    }

    @Test
    public void conAulaEOrarioDiversiLoStessoDocentePuoPrenotare() {
        singola(grande, rossi, LUN_14, H9, H11);
        singola(piccola, rossi, LUN_14, H11, H13);
        assertEquals(2, archivio.getPrenotazioni().size());
    }

    @Test
    public void laStessaAulaNellaStessaFasciaDaConflittoEMessaggioNominaLAula() {
        singola(grande, rossi, LUN_14, H9, H11);
        try {
            singola(grande, bianchi, LUN_14, H10, H12);
            fail("era attesa una ConflictException");
        } catch (ConflictException ex) {
            assertTrue(ex.getMessage().contains("A1"));
            assertEquals(1, archivio.getPrenotazioni().size());
        }
    }

    @Test
    public void ilDocenteGiaImpegnatoInUnAltraAulaDaConflittoEMessaggioNominaIlDocente() {
        singola(grande, rossi, LUN_14, H9, H11);
        try {
            singola(piccola, rossi, LUN_14, H10, H12);
            fail("era attesa una ConflictException");
        } catch (ConflictException ex) {
            assertTrue(ex.getMessage().contains("Rossi"));
            assertEquals(1, archivio.getPrenotazioni().size());
        }
    }

    @Test
    public void rifiutaAulaMancante() {
        assertThrows(ValidationException.class, () -> {
            singola(null, rossi, LUN_14, H9, H11);
        });
    }

    @Test
    public void rifiutaDocenteMancante() {
        assertThrows(ValidationException.class, () -> {
            singola(grande, null, LUN_14, H9, H11);
        });
    }

    @Test
    public void rifiutaTipoDiAttivitaMancante() {
        assertThrows(ValidationException.class, () -> {
            service.registraPrenotazioneSingola(grande, rossi, null, "Corso", LUN_14, H9, H11);
        });
    }

    @Test
    public void rifiutaDenominazioneVuota() {
        assertThrows(ValidationException.class, () -> {
            service.registraPrenotazioneSingola(grande, rossi, TipoAttivita.LEZIONE, "   ", LUN_14, H9, H11);
        });
    }

    @Test
    public void rifiutaDataMancante() {
        assertThrows(ValidationException.class, () -> {
            singola(grande, rossi, null, H9, H11);
        });
    }

    @Test
    public void rifiutaIntervalloConInizioDopoLaFine() {
        assertThrows(ValidationException.class, () -> {
            singola(grande, rossi, LUN_14, H11, H9);
        });
    }

    @Test
    public void rifiutaIntervalloConInizioUgualeAllaFine() {
        assertThrows(ValidationException.class, () -> {
            singola(grande, rossi, LUN_14, H9, H9);
        });
    }

    @Test
    public void rifiutaUnAulaCheNonEInArchivio() {
        assertThrows(ValidationException.class, () -> {
            singola(new Aula("Z9", "Fantasma", "F", 0, 10), rossi, LUN_14, H9, H11);
        });
    }

    @Test
    public void rifiutaUnDocenteCheNonEInArchivio() {
        assertThrows(ValidationException.class, () -> {
            singola(grande, new Docente("Fan", "Tasma", "f@unisa.it"), LUN_14, H9, H11);
        });
    }

    @Test
    public void unaRichiestaRifiutataNonLasciaTracceNellArchivioNeNelFile() {
        try {
            singola(grande, rossi, LUN_14, H11, H9);
        } catch (ValidationException atteso) {
            assertTrue(archivio.getPrenotazioni().isEmpty());
            assertTrue(riapri().getPrenotazioni().isEmpty());
        }
    }

    // =====================================================================
    // registraPrenotazioneRicorrente (UC11)
    // =====================================================================

    @Test
    public void laSerieHaUnOccorrenzaOgniSettimanaFinoAllaDataFinaleInclusa() {
        // 14/12, 21/12, 28/12, 4/1: la data finale e' inclusa
        List<Prenotazione> serie = service.registraPrenotazioneRicorrente(grande, rossi,
                TipoAttivita.LEZIONE, "Corso", LUN_14, H9, H11, LocalDate.of(2027, 1, 4));
        assertEquals(4, serie.size());
        assertEquals(LUN_14, serie.get(0).getData());
        assertEquals(LUN_14.plusWeeks(1), serie.get(1).getData());
        assertEquals(LUN_14.plusWeeks(2), serie.get(2).getData());
        assertEquals(LocalDate.of(2027, 1, 4), serie.get(3).getData());
        assertEquals(4, archivio.getPrenotazioni().size());
    }

    @Test
    public void tutteLeOccorrenzeCondividonoLoStessoIdSerieEHannoIdDiversi() {
        List<Prenotazione> serie = service.registraPrenotazioneRicorrente(grande, rossi,
                TipoAttivita.LEZIONE, "Corso", LUN_14, H9, H11, LUN_14.plusWeeks(3));
        Set<String> idSerie = new HashSet<>();
        Set<String> id = new HashSet<>();
        for (Prenotazione p : serie) {
            idSerie.add(p.getIdSerie());
            id.add(p.getId());
            assertTrue(p.isRicorrente());
            assertSame(grande, p.getAula());
            assertSame(rossi, p.getDocente());
            assertEquals(H9, p.getOraInizio());
            assertEquals(H11, p.getOraFine());
        }
        assertEquals(1, idSerie.size());
        assertEquals(4, id.size());
    }

    @Test
    public void conDataFinaleUgualeAllaInizialeLaSerieHaUnaSolaOccorrenza() {
        List<Prenotazione> serie = service.registraPrenotazioneRicorrente(grande, rossi,
                TipoAttivita.LEZIONE, "Corso", LUN_14, H9, H11, LUN_14);
        assertEquals(1, serie.size());
        assertTrue(serie.get(0).isRicorrente());
    }

    @Test
    public void conDataFinaleCheNonCadeInUnaSettimanaPienaSiFermaAllUltimaOccorrenzaUtile() {
        // 14/12 e 21/12; il 28/12 e' dopo la data finale del 27/12
        List<Prenotazione> serie = service.registraPrenotazioneRicorrente(grande, rossi,
                TipoAttivita.LEZIONE, "Corso", LUN_14, H9, H11, LocalDate.of(2026, 12, 27));
        assertEquals(2, serie.size());
    }

    @Test
    public void laSerieVieneSalvataSuFile() {
        service.registraPrenotazioneRicorrente(grande, rossi, TipoAttivita.LEZIONE, "Corso",
                LUN_14, H9, H11, LUN_14.plusWeeks(2));
        assertEquals(3, riapri().getPrenotazioni().size());
    }

    @Test
    public void seUnaSolaOccorrenzaEInConflittoLIntieraSerieVieneRifiutata() {
        // l'ultima occorrenza (28/12) e' in conflitto con una prenotazione esistente dell'aula
        singola(grande, bianchi, LUN_14.plusWeeks(2), H10, H12);
        try {
            service.registraPrenotazioneRicorrente(grande, rossi, TipoAttivita.LEZIONE, "Corso",
                    LUN_14, H9, H11, LUN_14.plusWeeks(3));
            fail("era attesa una ConflictException");
        } catch (ConflictException atteso) {
            assertEquals(1, archivio.getPrenotazioni().size());
            assertEquals(1, riapri().getPrenotazioni().size());
        }
    }

    @Test
    public void ilConflittoDelDocenteSuUnaOccorrenzaRifiutaLaSerie() {
        singola(piccola, rossi, LUN_14.plusWeeks(1), H9, H11);
        try {
            service.registraPrenotazioneRicorrente(grande, rossi, TipoAttivita.LEZIONE, "Corso",
                    LUN_14, H9, H11, LUN_14.plusWeeks(3));
            fail("era attesa una ConflictException");
        } catch (ConflictException atteso) {
            assertEquals(1, archivio.getPrenotazioni().size());
        }
    }

    @Test
    public void laDataFinaleNonPuoPrecedereLaDataIniziale() {
        assertThrows(ValidationException.class, () -> {
            service.registraPrenotazioneRicorrente(grande, rossi, TipoAttivita.LEZIONE, "Corso",
                    LUN_14, H9, H11, LUN_14.minusDays(1));
        });
    }

    @Test
    public void laSerieRichiedeLaDataFinale() {
        assertThrows(ValidationException.class, () -> {
            service.registraPrenotazioneRicorrente(grande, rossi, TipoAttivita.LEZIONE, "Corso",
                    LUN_14, H9, H11, null);
        });
    }

    @Test
    public void laSerieRifiutaUnIntervalloOrarioNonValido() {
        assertThrows(ValidationException.class, () -> {
            service.registraPrenotazioneRicorrente(grande, rossi, TipoAttivita.LEZIONE, "Corso",
                    LUN_14, H11, H9, LUN_14.plusWeeks(2));
        });
    }

    @Test
    public void laSerieRifiutaUnaDenominazioneVuota() {
        assertThrows(ValidationException.class, () -> {
            service.registraPrenotazioneRicorrente(grande, rossi, TipoAttivita.LEZIONE, "",
                    LUN_14, H9, H11, LUN_14.plusWeeks(2));
        });
    }

    @Test
    public void laSerieRifiutaUnAulaNonInArchivio() {
        assertThrows(ValidationException.class, () -> {
            service.registraPrenotazioneRicorrente(new Aula("Z9", "Fantasma", "F", 0, 10), rossi,
                    TipoAttivita.LEZIONE, "Corso", LUN_14, H9, H11, LUN_14.plusWeeks(2));
        });
    }

    // =====================================================================
    // modificaPrenotazione (UC15)
    // =====================================================================

    @Test
    public void modificaCambiaTuttiICampiEPersiste() {
        Prenotazione p = singola(grande, rossi, LUN_14, H9, H11);
        Prenotazione risultato = service.modificaPrenotazione(p, piccola, bianchi, TipoAttivita.SEMINARIO,
                "  Nuovo titolo ", LUN_14.plusDays(1), H10, H12);
        assertSame(p, risultato);
        assertSame(piccola, p.getAula());
        assertSame(bianchi, p.getDocente());
        assertEquals(TipoAttivita.SEMINARIO, p.getTipoAttivita());
        assertEquals("Nuovo titolo", p.getDenominazione());
        assertEquals(LUN_14.plusDays(1), p.getData());
        assertEquals(H10, p.getOraInizio());
        assertEquals(H12, p.getOraFine());
        assertEquals(1, archivio.getPrenotazioni().size());
        assertEquals("Nuovo titolo", riapri().getPrenotazioni().get(0).getDenominazione());
    }

    @Test
    public void unaPrenotazioneNonEInConflittoConSeStessa() {
        Prenotazione p = singola(grande, rossi, LUN_14, H9, H11);
        // si cambia solo la denominazione e si restringe la fascia: nessun conflitto con se stessa
        service.modificaPrenotazione(p, grande, rossi, TipoAttivita.LEZIONE, "Altro titolo", LUN_14, H9, H10);
        assertEquals("Altro titolo", p.getDenominazione());
        assertEquals(H10, p.getOraFine());
    }

    @Test
    public void laModificaInConflittoConUnAltraPrenotazioneDellAulaVieneRifiutataEMantieneIDati() {
        Prenotazione p = singola(grande, rossi, LUN_14, H9, H11);
        singola(grande, bianchi, LUN_14, H12, H13);
        try {
            service.modificaPrenotazione(p, grande, rossi, TipoAttivita.LEZIONE, "Corso", LUN_14, H11, H13);
            fail("era attesa una ConflictException");
        } catch (ConflictException atteso) {
            assertEquals(H9, p.getOraInizio());
            assertEquals(H11, p.getOraFine());
        }
    }

    @Test
    public void laModificaInConflittoConUnAltraPrenotazioneDelDocenteVieneRifiutata() {
        Prenotazione p = singola(grande, rossi, LUN_14, H9, H11);
        singola(piccola, bianchi, LUN_14, H12, H13);
        try {
            service.modificaPrenotazione(p, grande, bianchi, TipoAttivita.LEZIONE, "Corso", LUN_14, H12, H13);
            fail("era attesa una ConflictException");
        } catch (ConflictException atteso) {
            assertSame(rossi, p.getDocente());
        }
    }

    @Test
    public void laModificaConDatiNonValidiMantieneIDatiPrecedenti() {
        Prenotazione p = singola(grande, rossi, LUN_14, H9, H11);
        try {
            service.modificaPrenotazione(p, grande, rossi, TipoAttivita.LEZIONE, "", LUN_14, H9, H11);
            fail("era attesa una ValidationException");
        } catch (ValidationException atteso) {
            assertEquals("Corso", p.getDenominazione());
        }
    }

    @Test
    public void laModificaConIntervalloNonValidoMantieneIDatiPrecedenti() {
        Prenotazione p = singola(grande, rossi, LUN_14, H9, H11);
        try {
            service.modificaPrenotazione(p, grande, rossi, TipoAttivita.LEZIONE, "Corso", LUN_14, H11, H9);
            fail("era attesa una ValidationException");
        } catch (ValidationException atteso) {
            assertEquals(H9, p.getOraInizio());
        }
    }

    @Test
    public void nonSiPuoModificareUnaOccorrenzaDiUnaSerie() {
        assertThrows(ValidationException.class, () -> {
            List<Prenotazione> serie = service.registraPrenotazioneRicorrente(grande, rossi,
                    TipoAttivita.LEZIONE, "Corso", LUN_14, H9, H11, LUN_14.plusWeeks(1));
            service.modificaPrenotazione(serie.get(0), grande, rossi, TipoAttivita.LEZIONE, "Nuovo", LUN_14, H9, H11);
        });
    }

    @Test
    public void nonSiPuoModificareUnaPrenotazioneNonSelezionata() {
        assertThrows(ValidationException.class, () -> {
            service.modificaPrenotazione(null, grande, rossi, TipoAttivita.LEZIONE, "Corso", LUN_14, H9, H11);
        });
    }

    @Test
    public void nonSiPuoModificareUnaPrenotazioneNonPiuInArchivio() {
        assertThrows(ValidationException.class, () -> {
            Prenotazione estranea = new Prenotazione("x", null, grande, rossi, TipoAttivita.LEZIONE, "Corso",
                    LUN_14, H9, H11);
            service.modificaPrenotazione(estranea, grande, rossi, TipoAttivita.LEZIONE, "Corso", LUN_14, H9, H11);
        });
    }

    @Test
    public void laModificaRifiutaUnAulaNonInArchivio() {
        assertThrows(ValidationException.class, () -> {
            Prenotazione p = singola(grande, rossi, LUN_14, H9, H11);
            service.modificaPrenotazione(p, new Aula("Z9", "Fantasma", "F", 0, 10), rossi,
                    TipoAttivita.LEZIONE, "Corso", LUN_14, H9, H11);
        });
    }

    // =====================================================================
    // eliminaPrenotazioneSingola (UC13)
    // =====================================================================

    @Test
    public void eliminaUnaPrenotazioneSingolaEPersiste() {
        Prenotazione p = singola(grande, rossi, LUN_14, H9, H11);
        service.eliminaPrenotazioneSingola(p);
        assertTrue(archivio.getPrenotazioni().isEmpty());
        assertTrue(riapri().getPrenotazioni().isEmpty());
    }

    @Test
    public void dopoLEliminazioneLIntervalloTornaDisponibile() {
        Prenotazione p = singola(grande, rossi, LUN_14, H9, H11);
        assertEquals(1, service.cercaAuleDisponibili(LUN_14, H9, H11, null).size());
        service.eliminaPrenotazioneSingola(p);
        assertEquals(2, service.cercaAuleDisponibili(LUN_14, H9, H11, null).size());
        singola(grande, bianchi, LUN_14, H9, H11); // ora si puo' riprenotare
    }

    @Test
    public void eliminaUnaSolaPrenotazioneLasciaLeAltre() {
        Prenotazione p1 = singola(grande, rossi, LUN_14, H9, H11);
        Prenotazione p2 = singola(grande, rossi, LUN_14, H11, H13);
        service.eliminaPrenotazioneSingola(p1);
        assertEquals(1, archivio.getPrenotazioni().size());
        assertSame(p2, archivio.getPrenotazioni().get(0));
    }

    @Test
    public void eliminaSingolaRifiutaUnOccorrenzaDiUnaSerie() {
        assertThrows(ValidationException.class, () -> {
            List<Prenotazione> serie = service.registraPrenotazioneRicorrente(grande, rossi,
                    TipoAttivita.LEZIONE, "Corso", LUN_14, H9, H11, LUN_14.plusWeeks(1));
            service.eliminaPrenotazioneSingola(serie.get(0));
        });
    }

    @Test
    public void eliminaSingolaRifiutaPrenotazioneNonSelezionata() {
        assertThrows(ValidationException.class, () -> {
            service.eliminaPrenotazioneSingola(null);
        });
    }

    @Test
    public void eliminaSingolaRifiutaPrenotazioneGiaEliminata() {
        assertThrows(ValidationException.class, () -> {
            Prenotazione p = singola(grande, rossi, LUN_14, H9, H11);
            service.eliminaPrenotazioneSingola(p);
            service.eliminaPrenotazioneSingola(p);
        });
    }

    // =====================================================================
    // eliminaOccorrenza (UC16)
    // =====================================================================

    @Test
    public void eliminaUnaOccorrenzaLasciaInvariateLeAltreDellaSerie() {
        List<Prenotazione> serie = service.registraPrenotazioneRicorrente(grande, rossi,
                TipoAttivita.LEZIONE, "Corso", LUN_14, H9, H11, LUN_14.plusWeeks(3));
        service.eliminaOccorrenza(serie.get(1));
        assertEquals(3, archivio.getPrenotazioni().size());
        assertFalse(archivio.getPrenotazioni().contains(serie.get(1)));
        assertTrue(archivio.getPrenotazioni().contains(serie.get(0)));
        assertTrue(archivio.getPrenotazioni().contains(serie.get(2)));
        assertTrue(archivio.getPrenotazioni().contains(serie.get(3)));
        assertEquals(3, riapri().getPrenotazioni().size());
    }

    @Test
    public void dopoLEliminazioneDiUnaOccorrenzaSoloQuellIntervalloTornaLibero() {
        List<Prenotazione> serie = service.registraPrenotazioneRicorrente(grande, rossi,
                TipoAttivita.LEZIONE, "Corso", LUN_14, H9, H11, LUN_14.plusWeeks(2));
        service.eliminaOccorrenza(serie.get(1));
        assertEquals(2, service.cercaAuleDisponibili(LUN_14.plusWeeks(1), H9, H11, null).size());
        assertEquals(1, service.cercaAuleDisponibili(LUN_14, H9, H11, null).size());
        assertEquals(1, service.cercaAuleDisponibili(LUN_14.plusWeeks(2), H9, H11, null).size());
    }

    @Test
    public void eliminaOccorrenzaRifiutaUnaPrenotazioneSingola() {
        assertThrows(ValidationException.class, () -> {
            Prenotazione p = singola(grande, rossi, LUN_14, H9, H11);
            service.eliminaOccorrenza(p);
        });
    }

    @Test
    public void eliminaOccorrenzaRifiutaSelezioneMancante() {
        assertThrows(ValidationException.class, () -> {
            service.eliminaOccorrenza(null);
        });
    }

    @Test
    public void eliminaOccorrenzaGiaEliminataDaValidationException() {
        assertThrows(ValidationException.class, () -> {
            List<Prenotazione> serie = service.registraPrenotazioneRicorrente(grande, rossi,
                    TipoAttivita.LEZIONE, "Corso", LUN_14, H9, H11, LUN_14.plusWeeks(1));
            service.eliminaOccorrenza(serie.get(0));
            service.eliminaOccorrenza(serie.get(0));
        });
    }

    // =====================================================================
    // eliminaOccorrenzeFuture (UC14), orologio fisso: 10/12/2026 ore 10:00
    // =====================================================================

    /** Serie settimanale alle 9-11 dal 26/11 al 24/12: 26/11, 3/12, 10/12 (gia' iniziata), 17/12, 24/12. */
    private List<Prenotazione> serieAttraversoOggi() {
        return service.registraPrenotazioneRicorrente(grande, rossi, TipoAttivita.LEZIONE, "Corso",
                LocalDate.of(2026, 11, 26), H9, H11, LocalDate.of(2026, 12, 24));
    }

    @Test
    public void eliminaSoloLeOccorrenzeFutureEConservaQuelleGiaSvolte() {
        List<Prenotazione> serie = serieAttraversoOggi();
        assertEquals(5, serie.size());
        int eliminate = service.eliminaOccorrenzeFuture(serie.get(0));
        assertEquals(2, eliminate);
        assertEquals(3, archivio.getPrenotazioni().size());
        assertTrue(archivio.getPrenotazioni().contains(serie.get(0)));
        assertTrue(archivio.getPrenotazioni().contains(serie.get(1)));
        assertTrue(archivio.getPrenotazioni().contains(serie.get(2)));
        assertEquals(3, riapri().getPrenotazioni().size());
    }

    @Test
    public void siPuoPartireDaUnaQualunqueOccorrenzaAncheFutura() {
        List<Prenotazione> serie = serieAttraversoOggi();
        assertEquals(2, service.eliminaOccorrenzeFuture(serie.get(4)));
    }

    @Test
    public void unOccorrenzaCheInizioPrimaDiAdessoNonEFutura() {
        // 10/12 alle 9:00 < 10:00 dell'orologio fisso: gia' iniziata, resta nello storico
        List<Prenotazione> serie = serieAttraversoOggi();
        service.eliminaOccorrenzeFuture(serie.get(0));
        assertTrue(archivio.getPrenotazioni().contains(serie.get(2)));
    }

    @Test
    public void unOccorrenzaCheInizioEsattamenteAdessoNonEFutura() {
        // valore limite: serie dalle 10:00, l'occorrenza del 10/12 inizia esattamente adesso
        List<Prenotazione> serie = service.registraPrenotazioneRicorrente(grande, rossi,
                TipoAttivita.LEZIONE, "Corso", LocalDate.of(2026, 12, 3), H10, H12, LocalDate.of(2026, 12, 17));
        assertEquals(3, serie.size());
        assertEquals(1, service.eliminaOccorrenzeFuture(serie.get(0)));
        assertTrue(archivio.getPrenotazioni().contains(serie.get(1)));
    }

    @Test
    public void eliminaSoloLeOccorrenzeFutureDellaSerieIndicataNonDelleAltre() {
        List<Prenotazione> serie = serieAttraversoOggi();
        List<Prenotazione> altra = service.registraPrenotazioneRicorrente(piccola, bianchi,
                TipoAttivita.ESAME, "Altro", LocalDate.of(2026, 12, 17), H9, H11, LocalDate.of(2026, 12, 24));
        service.eliminaOccorrenzeFuture(serie.get(0));
        for (Prenotazione p : altra) {
            assertTrue(archivio.getPrenotazioni().contains(p));
        }
    }

    @Test
    public void leOccorrenzeFutureEliminateTornanoDisponibili() {
        List<Prenotazione> serie = serieAttraversoOggi();
        service.eliminaOccorrenzeFuture(serie.get(0));
        assertEquals(2, service.cercaAuleDisponibili(LocalDate.of(2026, 12, 17), H9, H11, null).size());
        assertEquals(1, service.cercaAuleDisponibili(LocalDate.of(2026, 12, 3), H9, H11, null).size());
    }

    @Test
    public void unaSerieGiaInteramenteSvoltaDaConflictENonModificaLArchivio() {
        List<Prenotazione> serie = service.registraPrenotazioneRicorrente(grande, rossi,
                TipoAttivita.LEZIONE, "Corso", LocalDate.of(2026, 11, 5), H9, H11, LocalDate.of(2026, 11, 26));
        try {
            service.eliminaOccorrenzeFuture(serie.get(0));
            fail("era attesa una ConflictException");
        } catch (ConflictException atteso) {
            assertEquals(4, archivio.getPrenotazioni().size());
        }
    }

    @Test
    public void eliminaFutureRifiutaUnaPrenotazioneSingola() {
        assertThrows(ValidationException.class, () -> {
            service.eliminaOccorrenzeFuture(singola(grande, rossi, LUN_14, H9, H11));
        });
    }

    @Test
    public void eliminaFutureRifiutaSelezioneMancante() {
        assertThrows(ValidationException.class, () -> {
            service.eliminaOccorrenzeFuture(null);
        });
    }

    // =====================================================================
    // getPrenotazioni (UC12)
    // =====================================================================

    private void preparaElenco() {
        singola(grande, rossi, LUN_14.plusDays(1), H9, H11);     // 15/12 9-11  A1 Rossi
        singola(piccola, bianchi, LUN_14, H11, H13);             // 14/12 11-13 B2 Bianchi
        singola(grande, rossi, LUN_14, H9, H11);                 // 14/12 9-11  A1 Rossi
    }

    @Test
    public void senzaPrenotazioniLElencoEVuoto() {
        assertTrue(service.getPrenotazioni(null, null, null).isEmpty());
    }

    @Test
    public void senzaFiltriRestituisceTutteOrdinatePerDataEOraDiInizio() {
        preparaElenco();
        List<Prenotazione> elenco = service.getPrenotazioni(null, null, null);
        assertEquals(3, elenco.size());
        assertEquals(LUN_14, elenco.get(0).getData());
        assertEquals(H9, elenco.get(0).getOraInizio());
        assertEquals(LUN_14, elenco.get(1).getData());
        assertEquals(H11, elenco.get(1).getOraInizio());
        assertEquals(LUN_14.plusDays(1), elenco.get(2).getData());
    }

    @Test
    public void filtraPerAula() {
        preparaElenco();
        assertEquals(2, service.getPrenotazioni(grande, null, null).size());
        assertEquals(1, service.getPrenotazioni(piccola, null, null).size());
    }

    @Test
    public void filtraPerDocente() {
        preparaElenco();
        assertEquals(2, service.getPrenotazioni(null, rossi, null).size());
        assertEquals(1, service.getPrenotazioni(null, bianchi, null).size());
    }

    @Test
    public void filtraPerData() {
        preparaElenco();
        assertEquals(2, service.getPrenotazioni(null, null, LUN_14).size());
        assertEquals(1, service.getPrenotazioni(null, null, LUN_14.plusDays(1)).size());
    }

    @Test
    public void iFiltriSiCombinanoConUnaE() {
        preparaElenco();
        assertEquals(1, service.getPrenotazioni(grande, rossi, LUN_14).size());
        assertEquals(0, service.getPrenotazioni(piccola, rossi, null).size());
    }

    @Test
    public void unFiltroSenzaRisultatiRestituisceListaVuota() {
        preparaElenco();
        assertTrue(service.getPrenotazioni(null, null, LUN_14.plusDays(30)).isEmpty());
    }

    @Test
    public void ilFiltroPerAulaRestituisceSoloPrenotazioniDiQuellAula() {
        preparaElenco();
        for (Prenotazione p : service.getPrenotazioni(piccola, null, null)) {
            assertSame(piccola, p.getAula());
        }
    }
}
