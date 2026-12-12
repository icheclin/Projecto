package edu.upc.prop.cluster43_2.domain;

import edu.upc.prop.cluster43_2.domain.exceptions.InvalidDataException;
import edu.upc.prop.cluster43_2.domain.model.Role;
import org.junit.Test;

import static org.junit.Assert.*;


/**
 * @author Wanghan Marc Cui
 */
public class RoleTest {

    @Test
    public void testCorrectCuts() {
        assertEquals(0.15, Role.getShare(Role.DRIVER), 0.0);
        assertEquals(0.2, Role.getShare(Role.GUNNER), 0.0);
        assertEquals(0.03, Role.getShare(Role.HACKER), 0.0);
        assertEquals(0.05, Role.getShare(Role.LOCKPICKER), 0.0);
        assertEquals(0.1, Role.getShare(Role.NEGOTIATOR), 0.0);
    }

    @Test
    public void testIncorrectNullCut() {
        assertThrows(NullPointerException.class, () -> Role.getShare(null));
    }

    @Test
    public void testCorrectParse() {
        // Test Driver
        assertEquals(Role.DRIVER, Role.parse("DRIVER"));
        assertEquals(Role.DRIVER, Role.parse("driver"));
        assertEquals(Role.DRIVER, Role.parse("DrIvEr"));

        // Test Gunner
        assertEquals(Role.GUNNER, Role.parse("GUNNER"));
        assertEquals(Role.GUNNER, Role.parse("gunner"));
        assertEquals(Role.GUNNER, Role.parse("GuNnEr"));

        // Test Hacker
        assertEquals(Role.HACKER, Role.parse("HACKER"));
        assertEquals(Role.HACKER, Role.parse("hacker"));
        assertEquals(Role.HACKER, Role.parse("HaCkEr"));

        // Test Lockpicker
        assertEquals(Role.LOCKPICKER, Role.parse("LOCKPICKER"));
        assertEquals(Role.LOCKPICKER, Role.parse("lockpicker"));
        assertEquals(Role.LOCKPICKER, Role.parse("LoCkPiCkEr"));

        // Test Negotiator
        assertEquals(Role.NEGOTIATOR, Role.parse("NEGOTIATOR"));
        assertEquals(Role.NEGOTIATOR, Role.parse("negotiator"));
        assertEquals(Role.NEGOTIATOR, Role.parse("NeGoTiAtOr"));
    }
@Test
    public void testCorrectParseCastellano() {
        // Test Conductor
        assertEquals(Role.DRIVER, Role.parse("CONDUCTOR"));
        assertEquals(Role.DRIVER, Role.parse("conductor"));
        assertEquals(Role.DRIVER, Role.parse("CoNdUcToR"));

        // Test Asalto
        assertEquals(Role.GUNNER, Role.parse("ASALTO"));
        assertEquals(Role.GUNNER, Role.parse("asalto"));
        assertEquals(Role.GUNNER, Role.parse("AsAlTo"));

        // Test Hacker
        assertEquals(Role.HACKER, Role.parse("HACKER"));
        assertEquals(Role.HACKER, Role.parse("hacker"));
        assertEquals(Role.HACKER, Role.parse("HaCkEr"));

        // Test Cerrajero
        assertEquals(Role.LOCKPICKER, Role.parse("CERRAJERO"));
        assertEquals(Role.LOCKPICKER, Role.parse("cerrajero"));
        assertEquals(Role.LOCKPICKER, Role.parse("CeRrAjErO"));

        // Test Negociador
        assertEquals(Role.NEGOTIATOR, Role.parse("NEGOCIADOR"));
        assertEquals(Role.NEGOTIATOR, Role.parse("negociador"));
        assertEquals(Role.NEGOTIATOR, Role.parse("NeGoCiAdOr"));
    }

    @Test
    public void testIncorrectInputParse() {
        assertThrows(InvalidDataException.class, () -> Role.parse("Gardener"));
        assertThrows(InvalidDataException.class, () -> Role.parse("Wario"));
    }


    @Test
    public void testIncorrectNullParse() {
        assertThrows(NullPointerException.class, () -> Role.parse(null));
    }

}