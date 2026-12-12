package edu.upc.prop.cluster43_2.domain;

import edu.upc.prop.cluster43_2.domain.exceptions.AlreadyExistsException;
import edu.upc.prop.cluster43_2.domain.exceptions.InvalidDataException;
import edu.upc.prop.cluster43_2.domain.exceptions.InvalidStateException;
import edu.upc.prop.cluster43_2.domain.model.Henchman;
import edu.upc.prop.cluster43_2.domain.model.Participation;
import edu.upc.prop.cluster43_2.domain.model.Role;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Test para la clase Henchman.
 * <p>
 * Fixture: antes de cada test se crea un secuaz nuevo ("CJ", GUNNER, edad 16, teléfono "1234567890").
 * Participation se sustituye por un mock de Mockito, para probar Henchman aislado.
 *
 * @author Marc Guardi Porras
 */
public class HenchmanTest {
    private Henchman h;

    @Before
    public void setUp() {
        h = new Henchman("CJ", Role.GUNNER, 16, "1234567890");
    }

    // Crea un mock de Participation cuyo secuaz es el indicado
    private Participation participationOf(Henchman henchman) {
        Participation p = mock(Participation.class);
        when(p.getHenchman()).thenReturn(henchman);
        return p;
    }

    /**
     * Objetivo: crear un secuaz con datos válidos.
     * Entrada: new Henchman("CJ", Role.GUNNER, 16, "1234567890")
     * Salida esperada: un objeto Henchman con los datos proporcionados, saldo 0, no liquidado y sin participaciones
     * Clase: todos los datos válidos, edad 16 (límite válido), caja negra
     */
    @Test
    public void constructorValidDataCreatesHenchman() {
        Henchman h = new Henchman("CJ", Role.GUNNER, 16, "1234567890");

        assertEquals("CJ", h.getName());
        assertEquals(Role.GUNNER, h.getSpecialty());
        assertEquals(Integer.valueOf(16), h.getAge());
        assertEquals("1234567890", h.getPhone());
        assertEquals(0.0, h.getBalance(), 0.0);
        assertFalse(h.isLiquidated());
        assertTrue(h.getParticipations().isEmpty());
    }

    /**
     * Objetivo: crear un secuaz con edad y teléfono nulos.
     * Entrada: new Henchman("CJ", Role.GUNNER, null, null)
     * Salida esperada: un objeto Henchman con edad y teléfono nulos
     * Clase: edad nula y teléfono nulo (válidas), caja negra
     */
    @Test
    public void constructorNullAgeAndPhoneCreatesHenchman() {
        Henchman h = new Henchman("CJ", Role.GUNNER, null, null);

        assertNull(h.getAge());
        assertNull(h.getPhone());
    }

    /**
     * Objetivo: lanzar una excepción al crear un secuaz con nombre nulo.
     * Entrada: new Henchman(null, Role.GUNNER, 16, "1234567890")
     * Salida esperada: una excepción de tipo InvalidDataException
     * Clase: nombre nulo (inválida), caja negra
     */
    @Test(expected = InvalidDataException.class)
    public void constructorNullNameThrowsException() {
        new Henchman(null, Role.GUNNER, 16, "1234567890");
    }

    /**
     * Objetivo: lanzar una excepción al crear un secuaz con nombre vacío.
     * Entrada: new Henchman("", Role.GUNNER, 16, "1234567890")
     * Salida esperada: una excepción de tipo InvalidDataException
     * Clase: nombre vacío (inválida), caja negra
     */
    @Test(expected = InvalidDataException.class)
    public void constructorEmptyNameThrowsException() {
        new Henchman("", Role.GUNNER, 16, "1234567890");
    }

    /**
     * Objetivo: lanzar una excepción al crear un secuaz con nombre en blanco.
     * Entrada: new Henchman("   ", Role.GUNNER, 16, "1234567890")
     * Salida esperada: una excepción de tipo InvalidDataException
     * Clase: nombre solo con espacios (inválida), caja blanca (isBlank)
     */
    @Test(expected = InvalidDataException.class)
    public void constructorBlankNameThrowsException() {
        new Henchman("   ", Role.GUNNER, 16, "1234567890");
    }

    /**
     * Objetivo: lanzar una excepción al crear un secuaz con especialidad nula.
     * Entrada: new Henchman("CJ", null, 16, "1234567890")
     * Salida esperada: una excepción de tipo InvalidDataException
     * Clase: especialidad nula (inválida), caja negra
     */
    @Test(expected = InvalidDataException.class)
    public void constructorNullSpecialtyThrowsException() {
        new Henchman("CJ", null, 16, "1234567890");
    }

    /**
     * Objetivo: lanzar una excepción al crear un secuaz con edad menor a 16.
     * Entrada: new Henchman("CJ", Role.GUNNER, 15, "1234567890")
     * Salida esperada: una excepción de tipo InvalidDataException
     * Clase: edad menor de 16 (inválida), valor límite, caja negra
     */
    @Test(expected = InvalidDataException.class)
    public void constructorUnderAgeThrowsException() {
        new Henchman("CJ", Role.GUNNER, 15, "1234567890");
    }

    /**
     * Objetivo: lanzar una excepción al crear un secuaz con teléfono vacío.
     * Entrada: new Henchman("CJ", Role.GUNNER, 16, "")
     * Salida esperada: una excepción de tipo InvalidDataException
     * Clase: teléfono vacío (inválida), caja negra
     */
    @Test(expected = InvalidDataException.class)
    public void constructorEmptyPhoneThrowsException() {
        new Henchman("CJ", Role.GUNNER, 16, "");
    }

    /**
     * Objetivo: lanzar una excepción al crear un secuaz con teléfono en blanco.
     * Entrada: new Henchman("CJ", Role.GUNNER, 16, "   ")
     * Salida esperada: una excepción de tipo InvalidDataException
     * Clase: teléfono solo con espacios (inválida), caja blanca (isBlank)
     */
    @Test(expected = InvalidDataException.class)
    public void constructorBlankPhoneThrowsException() {
        new Henchman("CJ", Role.GUNNER, 16, "   ");
    }

    /**
     * Objetivo: crear un secuaz con datos válidos sin edad ni teléfono.
     * Entrada: new Henchman("CJ", Role.GUNNER)
     * Salida esperada: un objeto Henchman con los datos proporcionados y edad y teléfono nulos
     * Clase: nombre y especialidad válidos, caja negra
     */
    @Test
    public void constructorWithoutAgeAndPhoneValidDataCreatesHenchman() {
        Henchman h = new Henchman("CJ", Role.GUNNER);

        assertEquals("CJ", h.getName());
        assertEquals(Role.GUNNER, h.getSpecialty());
        assertNull(h.getAge());
        assertNull(h.getPhone());
        assertEquals(0.0, h.getBalance(), 0.0);
        assertFalse(h.isLiquidated());
        assertTrue(h.getParticipations().isEmpty());
    }

    /**
     * Objetivo: lanzar una excepción al crear un secuaz con nombre nulo sin edad ni teléfono.
     * Entrada: new Henchman(null, Role.GUNNER)
     * Salida esperada: una excepción de tipo InvalidDataException
     * Clase: nombre nulo (inválida), caja negra
     */
    @Test(expected = InvalidDataException.class)
    public void constructorWithoutAgeAndPhoneNullNameThrowsException() {
        new Henchman(null, Role.GUNNER);
    }

    /**
     * Objetivo: lanzar una excepción al crear un secuaz con nombre vacío sin edad ni teléfono.
     * Entrada: new Henchman("", Role.GUNNER)
     * Salida esperada: una excepción de tipo InvalidDataException
     * Clase: nombre vacío (inválida), caja negra
     */
    @Test(expected = InvalidDataException.class)
    public void constructorWithoutAgeAndPhoneEmptyNameThrowsException() {
        new Henchman("", Role.GUNNER);
    }

    /**
     * Objetivo: lanzar una excepción al crear un secuaz con especialidad nula sin edad ni teléfono.
     * Entrada: new Henchman("CJ", null)
     * Salida esperada: una excepción de tipo InvalidDataException
     * Clase: especialidad nula (inválida), caja negra
     */
    @Test(expected = InvalidDataException.class)
    public void constructorWithoutAgeAndPhoneNullSpecialtyThrowsException() {
        new Henchman("CJ", null);
    }

    /**
     * Objetivo: cambiar la especialidad de un secuaz.
     * Entrada: secuaz con especialidad GUNNER, h.setSpecialty(Role.HACKER)
     * Salida esperada: getSpecialty() devuelve HACKER
     * Clase: especialidad no nula (válida), caja negra
     */
    @Test
    public void setSpecialtyValidRoleChangesSpecialty() {
        h.setSpecialty(Role.HACKER);
        assertEquals(Role.HACKER, h.getSpecialty());
    }

    /**
     * Objetivo: lanzar una excepción y mantener la especialidad al cambiar la especialidad de un secuaz a null.
     * Entrada: secuaz con especialidad GUNNER, h.setSpecialty(null)
     * Salida esperada: una excepción de tipo InvalidDataException y la especialidad sigue siendo GUNNER
     * Clase: especialidad nula (inválida), caja negra
     */
    @Test
    public void setSpecialtyNullRoleThrowsExceptionAndDoesNotChangeSpecialty() {
        try {
            h.setSpecialty(null);
            fail("Expected InvalidDataException to be thrown");
        }
        catch (InvalidDataException e) {
            assertEquals(Role.GUNNER, h.getSpecialty());
        }
    }

    /**
     * Objetivo: cambiar la edad de un secuaz a una edad válida.
     * Entrada: secuaz con edad 16, h.setAge(25)
     * Salida esperada: getAge() devuelve 25
     * Clase: edad mayor de 16 (válida), caja negra
     */
    @Test
    public void setAgeValidAgeChangesAge() {
        h.setAge(25);
        assertEquals(Integer.valueOf(25), h.getAge());
    }

    /**
     * Objetivo: cambiar la edad de un secuaz a la edad mínima.
     * Entrada: secuaz con edad 16, h.setAge(25) y después h.setAge(16)
     * Salida esperada: getAge() devuelve 16
     * Clase: edad 16 (límite válido), valor límite, caja negra
     */
    @Test
    public void setAgeMinimumAgeChangesAge() {
        h.setAge(25);
        h.setAge(16);
        assertEquals(Integer.valueOf(16), h.getAge());
    }

    /**
     * Objetivo: borrar la edad de un secuaz.
     * Entrada: secuaz con edad 16, h.setAge(null)
     * Salida esperada: getAge() devuelve null
     * Clase: edad nula (válida), caja negra
     */
    @Test
    public void setAgeNullRemovesAge() {
        h.setAge(null);
        assertNull(h.getAge());
    }

    /**
     * Objetivo: lanzar una excepción y mantener la edad al cambiar la edad de un secuaz a una edad inválida.
     * Entrada: secuaz con edad 16, h.setAge(15)
     * Salida esperada: una excepción de tipo InvalidDataException y la edad sigue siendo 16
     * Clase: edad menor de 16 (inválida), valor límite, caja negra
     */
    @Test
    public void setAgeUnderAgeThrowsException() {
        try {
            h.setAge(15);
            fail("Expected InvalidDataException to be thrown");
        }
        catch (InvalidDataException e) {
            assertEquals(Integer.valueOf(16), h.getAge());
        }
    }

    /**
     * Objetivo: cambiar el teléfono de un secuaz a un teléfono válido.
     * Entrada: secuaz con teléfono "1234567890", h.setPhone("0987654321")
     * Salida esperada: getPhone() devuelve "0987654321"
     * Clase: teléfono no vacío (válida), caja negra
     */
    @Test
    public void setPhoneValidPhoneChangesPhone() {
        h.setPhone("0987654321");
        assertEquals("0987654321", h.getPhone());
    }

    /**
     * Objetivo: borrar el teléfono de un secuaz.
     * Entrada: secuaz con teléfono "1234567890", h.setPhone(null)
     * Salida esperada: getPhone() devuelve null
     * Clase: teléfono nulo (válida), caja negra
     */
    @Test
    public void setPhoneNullRemovesPhone() {
        h.setPhone(null);
        assertNull(h.getPhone());
    }

    /**
     * Objetivo: lanzar una excepción y mantener el teléfono al cambiar el teléfono de un secuaz a un teléfono vacío.
     * Entrada: secuaz con teléfono "1234567890", h.setPhone("")
     * Salida esperada: una excepción de tipo InvalidDataException y el teléfono sigue siendo "1234567890"
     * Clase: teléfono vacío (inválida), caja negra
     */
    @Test
    public void setPhoneEmptyPhoneThrowsException() {
        try {
            h.setPhone("");
            fail("Expected InvalidDataException to be thrown");
        }
        catch (InvalidDataException e) {
            assertEquals("1234567890", h.getPhone());
        }
    }

    /**
     * Objetivo: lanzar una excepción y mantener el teléfono al cambiar el teléfono de un secuaz a un teléfono en blanco.
     * Entrada: secuaz con teléfono "1234567890", h.setPhone("   ")
     * Salida esperada: una excepción de tipo InvalidDataException y el teléfono sigue siendo "1234567890"
     * Clase: teléfono solo con espacios (inválida), caja blanca (isBlank)
     */
    @Test
    public void setPhoneBlankPhoneThrowsException() {
        try {
            h.setPhone("   ");
            fail("Expected InvalidDataException to be thrown");
        }
        catch (InvalidDataException e) {
            assertEquals("1234567890", h.getPhone());
        }
    }

    /**
     * Objetivo: liquidar un secuaz.
     * Entrada: secuaz activo, h.liquidate()
     * Salida esperada: el secuaz está liquidado
     * Clase: secuaz no liquidado (válida), caja negra
     */
    @Test
    public void liquidateHenchmanLiquidatesHenchman() {
        h.liquidate();
        assertTrue(h.isLiquidated());
    }

    /**
     * Objetivo: lanzar una excepción al intentar liquidar un secuaz ya liquidado y dejarlo liquidado.
     * Entrada: secuaz liquidado, h.liquidate()
     * Salida esperada: una excepción de tipo InvalidStateException y el secuaz sigue liquidado
     * Clase: secuaz ya liquidado (inválida), caja negra
     */
    @Test
    public void liquidateLiquidatedHenchmanThrowsException() {
        h.liquidate();
        try {
            h.liquidate();
            fail("Expected InvalidStateException to be thrown");
        }
        catch (InvalidStateException e) {
            assertTrue(h.isLiquidated());
        }
    }

    /**
     * Objetivo: añadir ingresos a un secuaz.
     * Entrada: secuaz con saldo 0, h.addEarnings(100)
     * Salida esperada: getBalance() devuelve 100
     * Clase: cantidad mayor que 0 (válida), caja negra
     */
    @Test
    public void addEarningsValidAmountAddsEarningsToHenchman() {
        h.addEarnings(100);
        assertEquals(100.0, h.getBalance(), 0.0);
    }

    /**
     * Objetivo: añadir unos ingresos de 0 a un secuaz sin que cambie el saldo.
     * Entrada: secuaz con saldo 0, h.addEarnings(0)
     * Salida esperada: getBalance() devuelve 0
     * Clase: cantidad 0 (límite válido), valor límite, caja negra
     */
    @Test
    public void addEarningsZeroAmountDoesNotChangeBalance() {
        h.addEarnings(0);
        assertEquals(0.0, h.getBalance(), 0.0);
    }

    /**
     * Objetivo: acumular varios ingresos en el saldo de un secuaz.
     * Entrada: secuaz con saldo 0, h.addEarnings(100) y después h.addEarnings(50)
     * Salida esperada: getBalance() devuelve 150
     * Clase: varias cantidades válidas, caja blanca (el saldo se suma, no se sobrescribe)
     */
    @Test
    public void addEarningsTwiceAccumulatesBalance() {
        h.addEarnings(100);
        h.addEarnings(50);
        assertEquals(150.0, h.getBalance(), 0.0);
    }

    /**
     * Objetivo: lanzar una excepción al intentar añadir ingresos negativos a un secuaz y dejar el saldo sin cambios.
     * Entrada: secuaz con saldo 0, h.addEarnings(-50)
     * Salida esperada: una excepción de tipo InvalidDataException y el saldo sigue siendo 0
     * Clase: cantidad negativa (inválida), caja negra
     */
    @Test
    public void addEarningsNegativeAmountThrowsException() {
        try {
            h.addEarnings(-50);
            fail("Expected InvalidDataException to be thrown");
        }
        catch (InvalidDataException e) {
            assertEquals(0.0, h.getBalance(), 0.0);
        }
    }

    /**
     * Objetivo: lanzar una excepción al intentar añadir ingresos NaN a un secuaz y dejar el saldo sin cambios.
     * Entrada: secuaz con saldo 0, h.addEarnings(Double.NaN)
     * Salida esperada: una excepción de tipo InvalidDataException y el saldo sigue siendo 0
     * Clase: cantidad NaN (inválida), caja blanca (Double.isFinite)
     */
    @Test
    public void addEarningsNaNAmountThrowsException() {
        try {
            h.addEarnings(Double.NaN);
            fail("Expected InvalidDataException to be thrown");
        }
        catch (InvalidDataException e) {
            assertEquals(0.0, h.getBalance(), 0.0);
        }
    }

    /**
     * Objetivo: lanzar una excepción al intentar añadir ingresos infinitos a un secuaz y dejar el saldo sin cambios.
     * Entrada: secuaz con saldo 0, h.addEarnings(Double.POSITIVE_INFINITY)
     * Salida esperada: una excepción de tipo InvalidDataException y el saldo sigue siendo 0
     * Clase: cantidad infinita (inválida), caja blanca (Double.isFinite)
     */
    @Test
    public void addEarningsInfiniteAmountThrowsException() {
        try {
            h.addEarnings(Double.POSITIVE_INFINITY);
            fail("Expected InvalidDataException to be thrown");
        }
        catch (InvalidDataException e) {
            assertEquals(0.0, h.getBalance(), 0.0);
        }
    }

    /**
     * Objetivo: añadir una participación del secuaz.
     * Entrada: secuaz sin participaciones, h.addParticipation(p) con p mock cuyo secuaz es h
     * Salida esperada: getParticipations() devuelve una lista con p
     * Clase: participación del propio secuaz y no añadida (válida), caja negra
     */
    @Test
    public void addParticipationValidParticipationAddsParticipation() {
        Participation p = participationOf(h);

        h.addParticipation(p);

        assertEquals(1, h.getParticipations().size());
        assertSame(p, h.getParticipations().getFirst());
    }

    /**
     * Objetivo: mantener el orden de inserción al añadir varias participaciones.
     * Entrada: secuaz sin participaciones, h.addParticipation(p1) y después h.addParticipation(p2)
     * Salida esperada: getParticipations() devuelve p1 y p2 en ese orden
     * Clase: varias participaciones válidas, caja negra
     */
    @Test
    public void addParticipationTwoParticipationsKeepsInsertionOrder() {
        Participation p1 = participationOf(h);
        Participation p2 = participationOf(h);

        h.addParticipation(p1);
        h.addParticipation(p2);

        List<Participation> participations = h.getParticipations();
        assertEquals(2, participations.size());
        assertSame(p1, participations.get(0));
        assertSame(p2, participations.get(1));
    }

    /**
     * Objetivo: lanzar una excepción al añadir una participación nula y dejar las participaciones sin cambios.
     * Entrada: secuaz sin participaciones, h.addParticipation(null)
     * Salida esperada: una excepción de tipo InvalidDataException y el secuaz sigue sin participaciones
     * Clase: participación nula (inválida), caja negra
     */
    @Test
    public void addParticipationNullParticipationThrowsException() {
        try {
            h.addParticipation(null);
            fail("Expected InvalidDataException to be thrown");
        }
        catch (InvalidDataException e) {
            assertTrue(h.getParticipations().isEmpty());
        }
    }

    /**
     * Objetivo: lanzar una excepción al añadir una participación de otro secuaz y dejar las participaciones sin cambios.
     * Entrada: secuaz sin participaciones, h.addParticipation(p) con p mock cuyo secuaz es otro
     * Salida esperada: una excepción de tipo InvalidDataException y el secuaz sigue sin participaciones
     * Clase: participación de otro secuaz (inválida), caja negra
     */
    @Test
    public void addParticipationOtherHenchmanParticipationThrowsException() {
        Henchman other = new Henchman("Big Smoke", Role.DRIVER);
        Participation p = participationOf(other);

        try {
            h.addParticipation(p);
            fail("Expected InvalidDataException to be thrown");
        }
        catch (InvalidDataException e) {
            assertTrue(h.getParticipations().isEmpty());
        }
    }

    /**
     * Objetivo: lanzar una excepción al añadir una participación ya añadida y no duplicarla.
     * Entrada: secuaz con la participación p, h.addParticipation(p)
     * Salida esperada: una excepción de tipo AlreadyExistsException y el secuaz sigue con una sola participación
     * Clase: participación repetida (inválida), caja negra
     */
    @Test
    public void addParticipationRepeatedParticipationThrowsException() {
        Participation p = participationOf(h);
        h.addParticipation(p);

        try {
            h.addParticipation(p);
            fail("Expected AlreadyExistsException to be thrown");
        }
        catch (AlreadyExistsException e) {
            assertEquals(1, h.getParticipations().size());
        }
    }

    /**
     * Objetivo: comprobar que getParticipations devuelve una copia de la lista.
     * Entrada: secuaz con la participación p, h.getParticipations().clear()
     * Salida esperada: getParticipations() sigue devolviendo una lista con p
     * Clase: modificación de la lista devuelta, caja blanca (se devuelve una copia)
     */
    @Test
    public void getParticipationsReturnsCopy() {
        Participation p = participationOf(h);
        h.addParticipation(p);

        h.getParticipations().clear();

        assertEquals(1, h.getParticipations().size());
        assertSame(p, h.getParticipations().getFirst());
    }

    /**
     * Objetivo: indicar que el secuaz es especialista en su especialidad.
     * Entrada: secuaz con especialidad GUNNER, h.isSpecialistIn(Role.GUNNER)
     * Salida esperada: true
     * Clase: rol igual a la especialidad, caja negra
     */
    @Test
    public void isSpecialistInOwnRoleReturnsTrue() {
        assertTrue(h.isSpecialistIn(Role.GUNNER));
    }

    /**
     * Objetivo: indicar que el secuaz no es especialista en otro rol.
     * Entrada: secuaz con especialidad GUNNER, h.isSpecialistIn(Role.HACKER)
     * Salida esperada: false
     * Clase: rol distinto de la especialidad, caja negra
     */
    @Test
    public void isSpecialistInOtherRoleReturnsFalse() {
        assertFalse(h.isSpecialistIn(Role.HACKER));
    }

    /**
     * Objetivo: indicar que el secuaz no es especialista en un rol nulo.
     * Entrada: secuaz con especialidad GUNNER, h.isSpecialistIn(null)
     * Salida esperada: false, sin lanzar excepción
     * Clase: rol nulo, caja blanca (comparación con ==)
     */
    @Test
    public void isSpecialistInNullRoleReturnsFalse() {
        assertFalse(h.isSpecialistIn(null));
    }

    /**
     * Objetivo: indicar que el secuaz es especialista en su nueva especialidad después de cambiarla.
     * Entrada: secuaz con especialidad GUNNER, h.setSpecialty(Role.HACKER) y después h.isSpecialistIn(Role.HACKER)
     * Salida esperada: true para HACKER y false para GUNNER
     * Clase: especialidad cambiada, caja negra
     */
    @Test
    public void isSpecialistInAfterSetSpecialtyUsesNewSpecialty() {
        h.setSpecialty(Role.HACKER);

        assertTrue(h.isSpecialistIn(Role.HACKER));
        assertFalse(h.isSpecialistIn(Role.GUNNER));
    }
}
