package com.gruppo18.prenotazioneaule.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.gruppo18.prenotazioneaule.exceptions.ConflictException;
import com.gruppo18.prenotazioneaule.exceptions.ValidationException;
import com.gruppo18.prenotazioneaule.model.Aula;
import com.gruppo18.prenotazioneaule.model.Docente;
import com.gruppo18.prenotazioneaule.model.Prenotazione;
import com.gruppo18.prenotazioneaule.model.TipoAttivita;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Test di AulaService (UC1-UC4): registrazione, modifica, eliminazione, elenco e ricerca delle aule.
 */
public class AulaServiceTest extends ServiceTestBase {

    private AulaService service;

    @BeforeEach
    public void setUp() {
        service = new AulaService(archivio);
    }

    // ---- registraAula (UC1) ----

    @Test
    public void registraAulaLaAggiungeEPersisteIDati() {
        Aula a = service.registraAula("A1", "Aula Magna", "Edificio F", 2, 150);
        assertEquals("A1", a.getCodice());
        assertEquals(1, service.getAule().size());
        // il salvataggio e' avvenuto: riaprendo il file l'aula c'e' ancora
        assertEquals("Aula Magna", riapri().trovaAula("A1").get().getNome());
    }

    @Test
    public void registraAulaRimuoveGliSpaziAiBordi() {
        Aula a = service.registraAula("  A1 ", " Aula Magna ", " Edificio F ", 0, 10);
        assertEquals("A1", a.getCodice());
        assertEquals("Aula Magna", a.getNome());
        assertEquals("Edificio F", a.getEdificio());
    }

    @Test
    public void registraAulaAccettaPianoZeroENegativo() {
        service.registraAula("S1", "Seminterrato", "Edificio F", -1, 20);
        service.registraAula("T1", "Terra", "Edificio F", 0, 20);
        assertEquals(2, service.getAule().size());
    }

    @Test
    public void registraAulaAccettaCapienzaUno() {
        // valore limite inferiore valido
        service.registraAula("A1", "Piccola", "Edificio F", 1, 1);
        assertEquals(1, service.getAule().get(0).getCapienza());
    }

    @Test
    public void registraAulaRifiutaCapienzaZero() {
        assertThrows(ValidationException.class, () -> {
            service.registraAula("A1", "Aula", "Edificio F", 1, 0);
        });
    }

    @Test
    public void registraAulaRifiutaCapienzaNegativa() {
        assertThrows(ValidationException.class, () -> {
            service.registraAula("A1", "Aula", "Edificio F", 1, -10);
        });
    }

    @Test
    public void registraAulaRifiutaCodiceVuoto() {
        assertThrows(ValidationException.class, () -> {
            service.registraAula("  ", "Aula", "Edificio F", 1, 10);
        });
    }

    @Test
    public void registraAulaRifiutaNomeVuoto() {
        assertThrows(ValidationException.class, () -> {
            service.registraAula("A1", "", "Edificio F", 1, 10);
        });
    }

    @Test
    public void registraAulaRifiutaEdificioMancante() {
        assertThrows(ValidationException.class, () -> {
            service.registraAula("A1", "Aula", null, 1, 10);
        });
    }

    @Test
    public void registraAulaConCodiceDuplicatoDaConflictEnonAggiungeNulla() {
        service.registraAula("A1", "Aula Magna", "Edificio F", 2, 150);
        try {
            service.registraAula("A1", "Altra", "Edificio P", 1, 30);
            throw new AssertionError("era attesa una ConflictException");
        } catch (ConflictException atteso) {
            assertEquals(1, service.getAule().size());
            assertEquals("Aula Magna", service.getAule().get(0).getNome());
        }
    }

    @Test
    public void ilCodiceDuplicatoVieneConfrontatoDopoAverToltoGliSpazi() {
        assertThrows(ConflictException.class, () -> {
            service.registraAula("A1", "Aula Magna", "Edificio F", 2, 150);
            service.registraAula(" A1 ", "Altra", "Edificio P", 1, 30);
        });
    }

    // ---- modificaAula (UC2) ----

    @Test
    public void modificaAulaAggiornaTuttiICampiEPersiste() {
        Aula a = service.registraAula("A1", "Aula Magna", "Edificio F", 2, 150);
        Aula risultato = service.modificaAula(a, "A2", "Aula Nuova", "Edificio P", 3, 90);
        assertSame(a, risultato);
        assertEquals("A2", a.getCodice());
        assertEquals("Aula Nuova", a.getNome());
        assertEquals("Edificio P", a.getEdificio());
        assertEquals(3, a.getPiano());
        assertEquals(90, a.getCapienza());
        assertEquals("Aula Nuova", riapri().trovaAula("A2").get().getNome());
    }

    @Test
    public void modificaAulaSenzaCambiareCodiceNonDaConflitto() {
        Aula a = service.registraAula("A1", "Aula Magna", "Edificio F", 2, 150);
        service.modificaAula(a, "A1", "Nome cambiato", "Edificio F", 2, 150);
        assertEquals("Nome cambiato", a.getNome());
    }

    @Test
    public void modificaAulaConCodiceDiUnAltraAulaDaConflictEMantieneIDati() {
        Aula a = service.registraAula("A1", "Aula Magna", "Edificio F", 2, 150);
        service.registraAula("B2", "Aula 2", "Edificio F", 1, 50);
        try {
            service.modificaAula(a, "B2", "Altro nome", "Edificio P", 5, 10);
            throw new AssertionError("era attesa una ConflictException");
        } catch (ConflictException atteso) {
            assertEquals("A1", a.getCodice());
            assertEquals("Aula Magna", a.getNome());
            assertEquals(150, a.getCapienza());
        }
    }

    @Test
    public void modificaAulaConDatiNonValidiMantieneIDatiPrecedenti() {
        Aula a = service.registraAula("A1", "Aula Magna", "Edificio F", 2, 150);
        try {
            service.modificaAula(a, "A1", "Aula Magna", "Edificio F", 2, 0);
            throw new AssertionError("era attesa una ValidationException");
        } catch (ValidationException atteso) {
            assertEquals(150, a.getCapienza());
        }
    }

    @Test
    public void modificaAulaNonSelezionataDaValidationException() {
        assertThrows(ValidationException.class, () -> {
            service.modificaAula(null, "A1", "Aula", "Edificio F", 1, 10);
        });
    }

    @Test
    public void modificaAulaCheNonEPiuInArchivioDaValidationException() {
        assertThrows(ValidationException.class, () -> {
            service.modificaAula(new Aula("X1", "Fantasma", "F", 1, 10), "X1", "Fantasma", "F", 1, 10);
        });
    }

    @Test
    public void leModificheDellAulaSiVedonoNellePrenotazioniCollegate() {
        Aula a = service.registraAula("A1", "Aula Magna", "Edificio F", 2, 150);
        Docente d = new Docente("Mario", "Rossi", "mario.rossi@unisa.it");
        archivio.aggiungiDocente(d);
        Prenotazione p = new Prenotazione("id1", null, a, d, TipoAttivita.LEZIONE, "Analisi",
                LocalDate.of(2026, 12, 14), LocalTime.of(9, 0), LocalTime.of(11, 0));
        archivio.aggiungiPrenotazioni(Arrays.asList(p));
        service.modificaAula(a, "A9", "Aula Magna", "Edificio F", 2, 150);
        assertEquals("A9", p.getAula().getCodice());
    }

    // ---- eliminaAula (UC3) ----

    @Test
    public void eliminaAulaSenzaPrenotazioniLaRimuoveEPersiste() {
        Aula a = service.registraAula("A1", "Aula Magna", "Edificio F", 2, 150);
        service.eliminaAula(a);
        assertTrue(service.getAule().isEmpty());
        assertTrue(riapri().getAule().isEmpty());
    }

    @Test
    public void eliminaAulaConPrenotazioniDaConflictEMantieneLAula() {
        Aula a = service.registraAula("A1", "Aula Magna", "Edificio F", 2, 150);
        Docente d = new Docente("Mario", "Rossi", "mario.rossi@unisa.it");
        archivio.aggiungiDocente(d);
        archivio.aggiungiPrenotazioni(Arrays.asList(new Prenotazione("id1", null, a, d,
                TipoAttivita.LEZIONE, "Analisi", LocalDate.of(2026, 12, 14),
                LocalTime.of(9, 0), LocalTime.of(11, 0))));
        try {
            service.eliminaAula(a);
            throw new AssertionError("era attesa una ConflictException");
        } catch (ConflictException atteso) {
            assertEquals(1, service.getAule().size());
        }
    }

    @Test
    public void eliminaAulaCuiNessunaPrenotazioneRiferisceSiEseguePureSeCiSonoAltrePrenotazioni() {
        Aula a = service.registraAula("A1", "Aula Magna", "Edificio F", 2, 150);
        Aula b = service.registraAula("B2", "Aula 2", "Edificio F", 1, 50);
        Docente d = new Docente("Mario", "Rossi", "mario.rossi@unisa.it");
        archivio.aggiungiDocente(d);
        archivio.aggiungiPrenotazioni(Arrays.asList(new Prenotazione("id1", null, a, d,
                TipoAttivita.LEZIONE, "Analisi", LocalDate.of(2026, 12, 14),
                LocalTime.of(9, 0), LocalTime.of(11, 0))));
        service.eliminaAula(b);
        assertEquals(1, service.getAule().size());
        assertSame(a, service.getAule().get(0));
    }

    @Test
    public void eliminaAulaNonSelezionataDaValidationException() {
        assertThrows(ValidationException.class, () -> {
            service.eliminaAula(null);
        });
    }

    @Test
    public void eliminaAulaGiaEliminataDaValidationException() {
        assertThrows(ValidationException.class, () -> {
            Aula a = service.registraAula("A1", "Aula Magna", "Edificio F", 2, 150);
            service.eliminaAula(a);
            service.eliminaAula(a);
        });
    }

    // ---- getAule / cercaAule (UC4) ----

    @Test
    public void getAuleSenzaAuleRestituisceListaVuota() {
        assertTrue(service.getAule().isEmpty());
    }

    @Test
    public void getAuleLeOrdinaPerCodiceSenzaDistinguereMaiuscole() {
        service.registraAula("c3", "Terza", "F", 1, 10);
        service.registraAula("A1", "Prima", "F", 1, 10);
        service.registraAula("B2", "Seconda", "F", 1, 10);
        List<Aula> aule = service.getAule();
        assertEquals("A1", aule.get(0).getCodice());
        assertEquals("B2", aule.get(1).getCodice());
        assertEquals("c3", aule.get(2).getCodice());
    }

    @Test
    public void getAuleNonCambiaLOrdineDellArchivio() {
        service.registraAula("B2", "Seconda", "F", 1, 10);
        service.registraAula("A1", "Prima", "F", 1, 10);
        service.getAule();
        assertEquals("B2", archivio.getAule().get(0).getCodice());
    }

    private void preparaPerRicerca() {
        service.registraAula("A1", "Aula Magna", "Edificio F", 2, 150);
        service.registraAula("B2", "Laboratorio Informatica", "Edificio P", 1, 30);
        service.registraAula("B3", "Aula Seminari", "Edificio P", 1, 60);
    }

    @Test
    public void cercaAuleSenzaCriteriRestituisceTutte() {
        preparaPerRicerca();
        assertEquals(3, service.cercaAule("", "", null).size());
        assertEquals(3, service.cercaAule(null, null, null).size());
    }

    @Test
    public void cercaAulePerNomeCercaUnaParteDelNomeSenzaDistinguereMaiuscole() {
        preparaPerRicerca();
        List<Aula> trovate = service.cercaAule("aula", "", null);
        assertEquals(2, trovate.size());
        assertEquals("A1", trovate.get(0).getCodice());
        assertEquals("B3", trovate.get(1).getCodice());
    }

    @Test
    public void cercaAulePerCodiceCercaUnaParteDelCodice() {
        preparaPerRicerca();
        assertEquals(2, service.cercaAule("", "b", null).size());
        assertEquals(1, service.cercaAule("", "B2", null).size());
    }

    @Test
    public void cercaAulePerCapienzaMinimaIncludeIlValoreLimite() {
        preparaPerRicerca();
        assertEquals(3, service.cercaAule("", "", 30).size());
        assertEquals(2, service.cercaAule("", "", 31).size());
        assertEquals(1, service.cercaAule("", "", 150).size());
        assertEquals(0, service.cercaAule("", "", 151).size());
    }

    @Test
    public void cercaAuleCombinaPiuCriteri() {
        preparaPerRicerca();
        List<Aula> trovate = service.cercaAule("aula", "b", 50);
        assertEquals(1, trovate.size());
        assertEquals("B3", trovate.get(0).getCodice());
    }

    @Test
    public void cercaAuleSenzaCorrispondenzeRestituisceListaVuota() {
        preparaPerRicerca();
        assertFalse(service.cercaAule("inesistente", "", null).iterator().hasNext());
    }

    @Test
    public void cercaAuleIgnoraGliSpaziAiBordiDeiCriteri() {
        preparaPerRicerca();
        assertEquals(1, service.cercaAule("  magna ", "", null).size());
    }
}
