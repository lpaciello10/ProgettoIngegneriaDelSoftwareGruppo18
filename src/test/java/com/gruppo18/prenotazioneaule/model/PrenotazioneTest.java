package com.gruppo18.prenotazioneaule.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Test della classe Prenotazione: accesso ai dati, ricorrenza, sovrapposizione di fasce orarie
 * (con i valori limite) e distinzione tra occorrenze future e svolte.
 */
public class PrenotazioneTest {

    private static final LocalDate GIORNO = LocalDate.of(2026, 12, 14);

    private Aula aula;
    private Docente docente;
    private Prenotazione p;

    @BeforeEach
    public void setUp() {
        aula = new Aula("A1", "Aula 1", "Edificio F", 1, 100);
        docente = new Docente("Mario", "Rossi", "mario.rossi@unisa.it");
        // prenotazione singola dalle 10:00 alle 12:00
        p = new Prenotazione("id1", null, aula, docente, TipoAttivita.LEZIONE, "Ingegneria del Software",
                GIORNO, LocalTime.of(10, 0), LocalTime.of(12, 0));
    }

    @Test
    public void ilCostruttoreConservaTuttiIDati() {
        assertEquals("id1", p.getId());
        assertNull(p.getIdSerie());
        assertSame(aula, p.getAula());
        assertSame(docente, p.getDocente());
        assertEquals(TipoAttivita.LEZIONE, p.getTipoAttivita());
        assertEquals("Ingegneria del Software", p.getDenominazione());
        assertEquals(GIORNO, p.getData());
        assertEquals(LocalTime.of(10, 0), p.getOraInizio());
        assertEquals(LocalTime.of(12, 0), p.getOraFine());
    }

    @Test
    public void unaPrenotazioneSenzaIdSerieNonERicorrente() {
        assertFalse(p.isRicorrente());
    }

    @Test
    public void unaPrenotazioneConIdSerieERicorrente() {
        Prenotazione r = new Prenotazione("id2", "serie1", aula, docente, TipoAttivita.ESAME, "Esame",
                GIORNO, LocalTime.of(10, 0), LocalTime.of(12, 0));
        assertTrue(r.isRicorrente());
        assertEquals("serie1", r.getIdSerie());
    }

    @Test
    public void aggiornaSostituisceTuttiICampiModificabili() {
        Aula altraAula = new Aula("B2", "Aula 2", "Edificio F", 2, 40);
        Docente altroDocente = new Docente("Anna", "Bianchi", "anna.bianchi@unisa.it");
        p.aggiorna(altraAula, altroDocente, TipoAttivita.SEMINARIO, "Seminario",
                GIORNO.plusDays(1), LocalTime.of(14, 0), LocalTime.of(16, 0));
        assertSame(altraAula, p.getAula());
        assertSame(altroDocente, p.getDocente());
        assertEquals(TipoAttivita.SEMINARIO, p.getTipoAttivita());
        assertEquals("Seminario", p.getDenominazione());
        assertEquals(GIORNO.plusDays(1), p.getData());
        assertEquals(LocalTime.of(14, 0), p.getOraInizio());
        assertEquals(LocalTime.of(16, 0), p.getOraFine());
        // identificativi non modificabili
        assertEquals("id1", p.getId());
        assertNull(p.getIdSerie());
    }

    @Test
    public void getInizioCombinaDataEOraDiInizio() {
        assertEquals(LocalDateTime.of(2026, 12, 14, 10, 0), p.getInizio());
    }

    // ---- siSovrappone: la prenotazione occupa 10:00-12:00 del 14/12/2026 ----

    @Test
    public void fasciaIdenticaSiSovrappone() {
        assertTrue(p.siSovrappone(GIORNO, LocalTime.of(10, 0), LocalTime.of(12, 0)));
    }

    @Test
    public void fasciaContenutaSiSovrappone() {
        assertTrue(p.siSovrappone(GIORNO, LocalTime.of(10, 30), LocalTime.of(11, 30)));
    }

    @Test
    public void fasciaCheContieneLaPrenotazioneSiSovrappone() {
        assertTrue(p.siSovrappone(GIORNO, LocalTime.of(8, 0), LocalTime.of(14, 0)));
    }

    @Test
    public void sovrapposizioneParzialeInizialeESinale() {
        assertTrue(p.siSovrappone(GIORNO, LocalTime.of(9, 0), LocalTime.of(10, 30)));
        assertTrue(p.siSovrappone(GIORNO, LocalTime.of(11, 30), LocalTime.of(13, 0)));
    }

    @Test
    public void unMinutoDiSovrapposizioneBasta() {
        assertTrue(p.siSovrappone(GIORNO, LocalTime.of(9, 0), LocalTime.of(10, 1)));
        assertTrue(p.siSovrappone(GIORNO, LocalTime.of(11, 59), LocalTime.of(13, 0)));
    }

    @Test
    public void fasceCheSiToccanoAgliEstremiNonSiSovrappongono() {
        // valori limite: 8-10 finisce quando comincia la prenotazione, 12-14 comincia quando finisce
        assertFalse(p.siSovrappone(GIORNO, LocalTime.of(8, 0), LocalTime.of(10, 0)));
        assertFalse(p.siSovrappone(GIORNO, LocalTime.of(12, 0), LocalTime.of(14, 0)));
    }

    @Test
    public void fasceDistantiNonSiSovrappongono() {
        assertFalse(p.siSovrappone(GIORNO, LocalTime.of(6, 0), LocalTime.of(8, 0)));
        assertFalse(p.siSovrappone(GIORNO, LocalTime.of(15, 0), LocalTime.of(17, 0)));
    }

    @Test
    public void giornoDiversoNonSiSovrappone() {
        assertFalse(p.siSovrappone(GIORNO.plusDays(1), LocalTime.of(10, 0), LocalTime.of(12, 0)));
        assertFalse(p.siSovrappone(GIORNO.minusDays(1), LocalTime.of(10, 0), LocalTime.of(12, 0)));
    }

    // ---- isFutura ----

    @Test
    public void isFuturaSeInizioDopoAdesso() {
        assertTrue(p.isFutura(LocalDateTime.of(2026, 12, 14, 9, 59)));
        assertTrue(p.isFutura(LocalDateTime.of(2026, 12, 1, 0, 0)));
    }

    @Test
    public void isFuturaEFalsaSeInizioUgualeAdesso() {
        // valore limite: un'attivita' che inizia esattamente adesso e' gia' in corso, non futura
        assertFalse(p.isFutura(LocalDateTime.of(2026, 12, 14, 10, 0)));
    }

    @Test
    public void isFuturaEFalsaSeInizioPrimaDsiAdesso() {
        assertFalse(p.isFutura(LocalDateTime.of(2026, 12, 14, 10, 1)));
        assertFalse(p.isFutura(LocalDateTime.of(2027, 1, 1, 0, 0)));
    }
}