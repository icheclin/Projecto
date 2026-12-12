package edu.upc.prop.cluster43_2.domain;

import edu.upc.prop.cluster43_2.domain.model.Attempt;
import edu.upc.prop.cluster43_2.domain.model.Henchman;
import edu.upc.prop.cluster43_2.domain.model.Participation;
import edu.upc.prop.cluster43_2.domain.model.Role;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;


/**
 * @author Wanghan Marc Cui
 */
public class ParticipationTest {
    // ===================================================
    // CONSTRUCTOR
    // ===================================================

    @Test
    public void constructorValid() {
        // Inicialización:
        Attempt attempt = mock(Attempt.class);
        Henchman henchman = mock(Henchman.class);
        when(henchman.isSpecialistIn(Role.DRIVER)).thenReturn(true);
        Role role =  Role.DRIVER;
        double loot = 100.0;

        Participation participation = new Participation(attempt, henchman, role, loot);

        // Asserts:
        assertSame(attempt, participation.getAttempt());
        assertSame(henchman, participation.getHenchman());
        assertEquals(role, participation.getPlayedRole());
        assertEquals(loot*Role.getShare(role), participation.getPayout(), 0.0001);
    }

    @Test
    public void constructorNullAttempt() {
        // Inicialización:
        Henchman henchman = mock(Henchman.class);
        when(henchman.isSpecialistIn(Role.DRIVER)).thenReturn(true);
        Role role =  Role.DRIVER;
        double loot = 100.0;

        // Asserts:
        assertThrows(NullPointerException.class, () -> new Participation(null, henchman, role, loot));
    }

    @Test
    public void constructorNullHenchman() {
        // Inicialización:
        Attempt attempt = mock(Attempt.class);
        Henchman henchman = mock(Henchman.class);
        when(henchman.isSpecialistIn(Role.DRIVER)).thenReturn(true);
        Role role =  Role.DRIVER;
        double loot = 100.0;

        // Asserts:
        assertThrows(NullPointerException.class, () -> new Participation(attempt, null, role, loot));
    }

    @Test
    public void constructorNullRole() {
        // Inicialización:
        Attempt attempt = mock(Attempt.class);
        Henchman henchman = mock(Henchman.class);
        when(henchman.isSpecialistIn(Role.DRIVER)).thenReturn(true);
        double loot = 100.0;

        // Asserts:
        assertThrows(NullPointerException.class, () -> new Participation(attempt, henchman, null, loot));
    }
}