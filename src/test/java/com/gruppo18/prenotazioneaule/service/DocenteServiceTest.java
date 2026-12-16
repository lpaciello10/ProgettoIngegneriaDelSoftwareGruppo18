package com.gruppo18.prenotazioneaule.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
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
 * Test di DocenteService (UC5-UC8): registrazione, modifica, eliminazione a cascata, elenco,
 * conteggio e ricerca dei docenti.
 */
public class DocenteServiceTest extends ServiceTestBase {

    private DocenteService service;

    @BeforeEach
    public void setUp() {
        service = new DocenteService(archivio);
    }

    private Prenotazione prenotazione(String id, String idSerie, Aula aula, Docente docente, int giorno) {
        return new Prenotazione(id, idSerie, aula, docente, TipoAttivita.LEZIONE, "Corso",
                LocalDate.of(2026, 12, giorno), LocalTime.of(9, 0), LocalTime.of(11, 0));
    }

    // ---- registraDocente (UC5) ----

    @Test
    public void registraDocenteLoAggiungeEPersisteIDati() {
        Docente d = service.registraDocente("Mario", "Rossi", "mario.rossi@unisa.it");
        assertEquals("Rossi", d.getCognome());
        assertEquals(1, service.contaDocenti());
        assertEquals("Mario", riapri().trovaDocente("mario.rossi@unisa.it").get().getNome());
    }

    @Test
    public void registraDocenteRimuoveGliSpaziAiBordi() {
        Docente d = service.registraDocente(" Mario ", " Rossi ", " mario.rossi@unisa.it ");
        assertEquals("Mario", d.getNome());
        assertEquals("Rossi", d.getCognome());
        assertEquals("mario.rossi@unisa.it", d.getEmail());
    }

    @Test
    public void registraDocenteRifiutaNomeVuoto() {
        assertThrows(ValidationException.class, () -> {
            service.registraDocente("", "Rossi", "mario.rossi@unisa.it");
        });
    }

    @Test
    public void registraDocenteRifiutaCognomeSoloSpazi() {
        assertThrows(ValidationException.class, () -> {
            service.registraDocente("Mario", "   ", "mario.rossi@unisa.it");
        });
    }

    @Test
    public void registraDocenteRifiutaEmailConFormatoNonValido() {
        assertThrows(ValidationException.class, () -> {
            service.registraDocente("Mario", "Rossi", "mario.rossi");
        });
    }

    @Test
    public void modificaDocenteRifiutaEmailConFormatoNonValido() {
        Docente d = service.registraDocente("Mario", "Rossi", "mario.rossi@unisa.it");
        assertThrows(ValidationException.class, () -> {
            service.modificaDocente(d, "Mario", "Rossi", "mario.rossi@");
        });
    }

    @Test
    public void registraDocenteRifiutaEmailMancante() {
        assertThrows(ValidationException.class, () -> {
            service.registraDocente("Mario", "Rossi", null);
        });
    }

    @Test
    public void registraDocenteConEmailDuplicataDaConflictEnonAggiungeNulla() {
        service.registraDocente("Mario", "Rossi", "mario.rossi@unisa.it");
        try {
            service.registraDocente("Marco", "Verdi", "mario.rossi@unisa.it");
            throw new AssertionError("era attesa una ConflictException");
        } catch (ConflictException atteso) {
            assertEquals(1, service.contaDocenti());
        }
    }

    @Test
    public void dueDocentiConLoStessoNomeEmailDiverseSonoAmmessi() {
        service.registraDocente("Mario", "Rossi", "mario.rossi@unisa.it");
        service.registraDocente("Mario", "Rossi", "m.rossi2@unisa.it");
        assertEquals(2, service.contaDocenti());
    }

    // ---- modificaDocente (UC6) ----

    @Test
    public void modificaDocenteAggiornaICampiEPersiste() {
        Docente d = service.registraDocente("Mario", "Rossi", "mario.rossi@unisa.it");
        Docente risultato = service.modificaDocente(d, "Marco", "Verdi", "marco.verdi@unisa.it");
        assertSame(d, risultato);
        assertEquals("Marco", d.getNome());
        assertEquals("Verdi", d.getCognome());
        assertEquals("marco.verdi@unisa.it", d.getEmail());
        assertTrue(riapri().trovaDocente("marco.verdi@unisa.it").isPresent());
    }

    @Test
    public void modificaDocenteSenzaCambiareEmailNonDaConflitto() {
        Docente d = service.registraDocente("Mario", "Rossi", "mario.rossi@unisa.it");
        service.modificaDocente(d, "Mario Luigi", "Rossi", "mario.rossi@unisa.it");
        assertEquals("Mario Luigi", d.getNome());
    }

    @Test
    public void modificaDocenteConEmailDiUnAltroDaConflictEMantieneIDati() {
        Docente d = service.registraDocente("Mario", "Rossi", "mario.rossi@unisa.it");
        service.registraDocente("Anna", "Bianchi", "anna.bianchi@unisa.it");
        try {
            service.modificaDocente(d, "Mario", "Rossi", "anna.bianchi@unisa.it");
            throw new AssertionError("era attesa una ConflictException");
        } catch (ConflictException atteso) {
            assertEquals("mario.rossi@unisa.it", d.getEmail());
        }
    }

    @Test
    public void modificaDocenteConDatiNonValidiMantieneIDatiPrecedenti() {
        Docente d = service.registraDocente("Mario", "Rossi", "mario.rossi@unisa.it");
        try {
            service.modificaDocente(d, "", "Rossi", "mario.rossi@unisa.it");
            throw new AssertionError("era attesa una ValidationException");
        } catch (ValidationException atteso) {
            assertEquals("Mario", d.getNome());
        }
    }

    @Test
    public void modificaDocenteNonSelezionatoDaValidationException() {
        assertThrows(ValidationException.class, () -> {
            service.modificaDocente(null, "Mario", "Rossi", "mario.rossi@unisa.it");
        });
    }

    @Test
    public void modificaDocenteCheNonEPiuInArchivioDaValidationException() {
        assertThrows(ValidationException.class, () -> {
            service.modificaDocente(new Docente("X", "Y", "x@unisa.it"), "X", "Y", "x@unisa.it");
        });
    }

    // ---- eliminaDocente (UC7, VC06) ----

    @Test
    public void eliminaDocenteSenzaPrenotazioniLoRimuoveEPersiste() {
        Docente d = service.registraDocente("Mario", "Rossi", "mario.rossi@unisa.it");
        service.eliminaDocente(d);
        assertEquals(0, service.contaDocenti());
        assertEquals(0, riapri().getDocenti().size());
    }

    @Test
    public void eliminaDocenteEliminaTutteLeSuePrenotazioniSingoleERicorrenti() {
        Aula aula = new Aula("A1", "Aula", "F", 1, 100);
        archivio.aggiungiAula(aula);
        Docente d = service.registraDocente("Mario", "Rossi", "mario.rossi@unisa.it");
        archivio.aggiungiPrenotazioni(Arrays.asList(
                prenotazione("s1", null, aula, d, 1),       // singola gia' svolta
                prenotazione("s2", null, aula, d, 20),      // singola futura
                prenotazione("r1", "serie", aula, d, 7),    // occorrenze di una serie
                prenotazione("r2", "serie", aula, d, 14),
                prenotazione("r3", "serie", aula, d, 21)));
        service.eliminaDocente(d);
        assertTrue(archivio.getPrenotazioni().isEmpty());
        assertTrue(riapri().getPrenotazioni().isEmpty());
    }

    @Test
    public void eliminaDocenteLasciaLePrenotazioniDeglialtriDocenti() {
        Aula aula = new Aula("A1", "Aula", "F", 1, 100);
        archivio.aggiungiAula(aula);
        Docente d1 = service.registraDocente("Mario", "Rossi", "mario.rossi@unisa.it");
        Docente d2 = service.registraDocente("Anna", "Bianchi", "anna.bianchi@unisa.it");
        Prenotazione sua = prenotazione("p1", null, aula, d1, 14);
        Prenotazione altrui = prenotazione("p2", null, aula, d2, 15);
        archivio.aggiungiPrenotazioni(Arrays.asList(sua, altrui));
        service.eliminaDocente(d1);
        assertEquals(1, archivio.getPrenotazioni().size());
        assertSame(altrui, archivio.getPrenotazioni().get(0));
        assertEquals(1, service.contaDocenti());
    }

    @Test
    public void eliminaDocenteNonSelezionatoDaValidationException() {
        assertThrows(ValidationException.class, () -> {
            service.eliminaDocente(null);
        });
    }

    @Test
    public void eliminaDocenteGiaEliminatoDaValidationException() {
        assertThrows(ValidationException.class, () -> {
            Docente d = service.registraDocente("Mario", "Rossi", "mario.rossi@unisa.it");
            service.eliminaDocente(d);
            service.eliminaDocente(d);
        });
    }

    // ---- getDocenti / contaDocenti / cercaDocenti (UC8) ----

    @Test
    public void senzaDocentiElencoVuotoEConteggioZero() {
        assertTrue(service.getDocenti().isEmpty());
        assertEquals(0, service.contaDocenti());
    }

    @Test
    public void getDocentiOrdinaPerCognomeEPoiPerNome() {
        service.registraDocente("Mario", "Rossi", "mario.rossi@unisa.it");
        service.registraDocente("Anna", "Rossi", "anna.rossi@unisa.it");
        service.registraDocente("Luca", "bianchi", "luca.bianchi@unisa.it");
        List<Docente> elenco = service.getDocenti();
        assertEquals("bianchi", elenco.get(0).getCognome());
        assertEquals("Anna", elenco.get(1).getNome());
        assertEquals("Mario", elenco.get(2).getNome());
    }

    @Test
    public void getDocentiNonCambiaLOrdineDellArchivio() {
        service.registraDocente("Mario", "Rossi", "mario.rossi@unisa.it");
        service.registraDocente("Anna", "Bianchi", "anna.bianchi@unisa.it");
        service.getDocenti();
        assertEquals("Rossi", archivio.getDocenti().get(0).getCognome());
    }

    @Test
    public void contaDocentiCountaTuttiIDocentiRegistrati() {
        service.registraDocente("Mario", "Rossi", "mario.rossi@unisa.it");
        service.registraDocente("Anna", "Bianchi", "anna.bianchi@unisa.it");
        assertEquals(2, service.contaDocenti());
    }

    private void preparaPerRicerca() {
        service.registraDocente("Mario", "Rossi", "mario.rossi@unisa.it");
        service.registraDocente("Anna", "Bianchi", "anna.bianchi@unisa.it");
        service.registraDocente("Luca", "Rossini", "l.rossini@unisa.it");
    }

    @Test
    public void cercaDocentiSenzaTestoRestituisceTutti() {
        preparaPerRicerca();
        assertEquals(3, service.cercaDocenti("").size());
        assertEquals(3, service.cercaDocenti("   ").size());
        assertEquals(3, service.cercaDocenti(null).size());
    }

    @Test
    public void cercaDocentiPerCognomeTrovaUnaParteDelCognomeSenzaDistinguereMaiuscole() {
        preparaPerRicerca();
        List<Docente> trovati = service.cercaDocenti("ROSS");
        assertEquals(2, trovati.size());
        assertEquals("Rossi", trovati.get(0).getCognome());
        assertEquals("Rossini", trovati.get(1).getCognome());
    }

    @Test
    public void cercaDocentiPerEmail() {
        preparaPerRicerca();
        List<Docente> trovati = service.cercaDocenti("anna.bianchi@");
        assertEquals(1, trovati.size());
        assertEquals("Bianchi", trovati.get(0).getCognome());
    }

    @Test
    public void cercaDocentiNonCercaNelNome() {
        preparaPerRicerca();
        assertEquals(1, service.cercaDocenti("Mario").size()); // trovato solo perche' compare nell'e-mail
        assertTrue(service.cercaDocenti("Luca").isEmpty());    // compare solo nel nome
    }

    @Test
    public void cercaDocentiSenzaCorrispondenzeRestituisceListaVuota() {
        preparaPerRicerca();
        assertTrue(service.cercaDocenti("zzz").isEmpty());
    }
}