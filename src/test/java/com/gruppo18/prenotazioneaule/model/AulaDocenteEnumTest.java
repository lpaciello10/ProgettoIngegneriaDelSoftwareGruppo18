package com.gruppo18.prenotazioneaule.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * Test delle classi semplici del model: Aula, Docente e le due enumerazioni.
 */
public class AulaDocenteEnumTest {

    @Test
    public void aulaConservaIDatiDelCostruttore() {
        Aula a = new Aula("A1", "Aula Magna", "Edificio F", 2, 150);
        assertEquals("A1", a.getCodice());
        assertEquals("Aula Magna", a.getNome());
        assertEquals("Edificio F", a.getEdificio());
        assertEquals(2, a.getPiano());
        assertEquals(150, a.getCapienza());
    }

    @Test
    public void aulaSettersModificanoIDati() {
        Aula a = new Aula("A1", "Aula Magna", "Edificio F", 2, 150);
        a.setCodice("B7");
        a.setNome("Laboratorio");
        a.setEdificio("Edificio P");
        a.setPiano(-1);
        a.setCapienza(30);
        assertEquals("B7", a.getCodice());
        assertEquals("Laboratorio", a.getNome());
        assertEquals("Edificio P", a.getEdificio());
        assertEquals(-1, a.getPiano());
        assertEquals(30, a.getCapienza());
    }

    @Test
    public void aulaToStringMostraCodiceENome() {
        assertEquals("A1 - Aula Magna", new Aula("A1", "Aula Magna", "F", 0, 10).toString());
    }

    @Test
    public void docenteConservaIDatiDelCostruttore() {
        Docente d = new Docente("Mario", "Rossi", "mario.rossi@unisa.it");
        assertEquals("Mario", d.getNome());
        assertEquals("Rossi", d.getCognome());
        assertEquals("mario.rossi@unisa.it", d.getEmail());
    }

    @Test
    public void docenteSettersModificanoIDati() {
        Docente d = new Docente("Mario", "Rossi", "mario.rossi@unisa.it");
        d.setNome("Anna");
        d.setCognome("Bianchi");
        d.setEmail("anna.bianchi@unisa.it");
        assertEquals("Anna", d.getNome());
        assertEquals("Bianchi", d.getCognome());
        assertEquals("anna.bianchi@unisa.it", d.getEmail());
    }

    @Test
    public void docenteToStringMostraCognomeNomeEEmail() {
        assertEquals("Rossi Mario (mario.rossi@unisa.it)",
                new Docente("Mario", "Rossi", "mario.rossi@unisa.it").toString());
    }

    @Test
    public void tipoAttivitaHaEtichetteLeggibili() {
        assertEquals(4, TipoAttivita.values().length);
        assertEquals("Lezione", TipoAttivita.LEZIONE.toString());
        assertEquals("Esame", TipoAttivita.ESAME.toString());
        assertEquals("Seminario", TipoAttivita.SEMINARIO.toString());
        assertEquals("Altro", TipoAttivita.ALTRO.toString());
    }

    @Test
    public void periodoProgrammaHaEtichetteLeggibili() {
        assertEquals(2, PeriodoProgramma.values().length);
        assertEquals("Giornaliero", PeriodoProgramma.GIORNALIERO.toString());
        assertEquals("Settimanale", PeriodoProgramma.SETTIMANALE.toString());
    }
}