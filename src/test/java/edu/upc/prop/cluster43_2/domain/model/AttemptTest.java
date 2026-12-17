package edu.upc.prop.cluster43_2.domain.model;

import edu.upc.prop.cluster43_2.domain.exceptions.AlreadyExistsException;
import edu.upc.prop.cluster43_2.domain.exceptions.InvalidDataException;
import edu.upc.prop.cluster43_2.domain.exceptions.InvalidStateException;
import edu.upc.prop.cluster43_2.domain.exceptions.NotFoundException;
import org.junit.Test;

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;


/**
 * @author Wanghan Marc Cui
 */
public class AttemptTest {
    private final LocalDateTime now = LocalDateTime.of(1967,1,1,6,40);

    // ===================================================
    // MÉTODOS AUXILIARES
    // ===================================================

    private Mission mockMission(
            int numAttempts,
            EnumMap<Role, Integer> requiredRoles
    ) {
        Mission mission = mock(Mission.class);
        when(mission.isLaunchable()).thenReturn(true);
        when(mission.getNumAttempts()).thenReturn(numAttempts);
        when(mission.getRequiredRoles()).thenReturn(requiredRoles);
        return mission;
    }

    // ===================================================
    // TESTS
    // ===================================================
    @Test
    public void constructor() {
        // Stubs/Mocks
        EnumMap<Role, Integer> requiredRoles =  new EnumMap<>(Role.class);
        requiredRoles.put(Role.DRIVER, 1);
        Mission mission = mockMission(0, requiredRoles);

        // Construcción
        Attempt attempt = new Attempt(mission);

        // Asserts
        assertSame(mission, attempt.getMission());
        assertEquals(1, attempt.getAttemptNumber());
        assertEquals(AttemptStatus.PENDING, attempt.getStatus());
        assertEquals(requiredRoles, attempt.getRemainingAssignments());
        assertTrue(attempt.getParticipants().isEmpty());
        assertThrows(InvalidStateException.class, attempt::getParticipation);
    }

    @Test
    public void constructorWithPreviousAttempts() {
        // Stubs/Mocks
        EnumMap<Role, Integer> requiredRoles =  new EnumMap<>(Role.class);
        requiredRoles.put(Role.DRIVER, 1);
        Mission mission = mockMission(5, requiredRoles);

        // Construcción
        Attempt attempt = new Attempt(mission);

        // Asserts
        assertSame(mission, attempt.getMission());
        assertEquals(6, attempt.getAttemptNumber());
        assertEquals(AttemptStatus.PENDING, attempt.getStatus());
        assertEquals(requiredRoles, attempt.getRemainingAssignments());
        assertTrue(attempt.getParticipants().isEmpty());
        assertThrows(InvalidStateException.class, attempt::getParticipation);
    }

    @Test
    public void constructorNull() {
        assertThrows(NullPointerException.class, () -> new Attempt(null));
    }

    @Test
    public void fullConstructorValid() {
        // Stubs/Mocks
        EnumMap<Role, Integer> requiredRoles =  new EnumMap<>(Role.class);
        requiredRoles.put(Role.DRIVER, 1);
        requiredRoles.put(Role.GUNNER, 1);
        Mission mission = mockMission(0, requiredRoles);

        Henchman henchman1 = mock(Henchman.class);
        when(henchman1.isSpecialistIn(Role.DRIVER)).thenReturn(true);
        Henchman henchman2 = mock(Henchman.class);
        when(henchman2.isSpecialistIn(Role.GUNNER)).thenReturn(true);

        Map<Henchman, Role> assignments = new HashMap<>();
        assignments.put(henchman1, Role.DRIVER);
        assignments.put(henchman2, Role.GUNNER);

        // Construcción
        Attempt attempt = new Attempt(mission, 1, AttemptStatus.SUCCEEDED, assignments,
                true, 100.0, 20.0, now);

        // Assert
        assertEquals(1, attempt.getAttemptNumber());
        assertEquals(AttemptStatus.SUCCEEDED, attempt.getStatus());
        assertTrue(attempt.getIsSuccessful());
        assertEquals(100.0, attempt.getLoot(), 0.0);
        assertEquals(20.0, attempt.getDonShare(), 0.000001);
        assertEquals(now, attempt.getTimeStamp());
        assertTrue(attempt.isValid());
        assertEquals(2, attempt.getParticipation().size());
        for (Participation participation : attempt.getParticipation()) {
            assertSame(attempt, participation.getAttempt());
            assertTrue(attempt.getParticipants().contains(participation.getHenchman()));
            assertEquals(assignments.get(participation.getHenchman()), participation.getPlayedRole());
            assertEquals(100.0 * Role.getShare(participation.getPlayedRole()), participation.getPayout(), 0.000001);
        }
        // El constructor no enlaza el intento con la misión ni con los secuaces
        verify(mission, never()).addAttempt(any(Attempt.class));
        verify(henchman1, never()).addParticipation(any(Participation.class));
        verify(henchman2, never()).addParticipation(any(Participation.class));
    }

    @Test
    public void fullConstructorNullTimeStamp() {
        // Stubs/Mocks
        EnumMap<Role, Integer> requiredRoles =  new EnumMap<>(Role.class);
        requiredRoles.put(Role.DRIVER, 1);
        Mission mission = mockMission(0, requiredRoles);

        Henchman henchman = mock(Henchman.class);

        Map<Henchman, Role> assignments = new HashMap<>();
        assignments.put(henchman, Role.DRIVER);

        // Assert
        assertThrows(NullPointerException.class, () -> new Attempt(mission, 1, AttemptStatus.FAILED,
                assignments, false, 0.0, 0.0, null));
    }

    @Test
    public void fullConstructorPendingNullTimeStamp() {
        // Stubs/Mocks
        EnumMap<Role, Integer> requiredRoles =  new EnumMap<>(Role.class);
        requiredRoles.put(Role.DRIVER, 1);
        Mission mission = mockMission(0, requiredRoles);

        // Construcción
        Attempt attempt = new Attempt(mission, 1, AttemptStatus.PENDING, new HashMap<>(),
                false, 0.0, 0.0, null);

        // Assert
        assertEquals(AttemptStatus.PENDING, attempt.getStatus());
        assertFalse(attempt.isValid());
        assertThrows(InvalidStateException.class, attempt::getTimeStamp);
    }

    @Test
    public void assignValid() {
        // Stubs/Mocks
        EnumMap<Role, Integer> requiredRoles =  new EnumMap<>(Role.class);
        requiredRoles.put(Role.DRIVER, 1);
        Mission mission = mockMission(0, requiredRoles);

        Henchman henchman = mock(Henchman.class);

        // Construcción
        Attempt attempt = new Attempt(mission);
        attempt.assign(henchman, Role.DRIVER);

        // Asserts
        assertTrue(attempt.getParticipants().contains(henchman));
        assertEquals(Integer.valueOf(0), attempt.getRemainingAssignments().get(Role.DRIVER));
        assertEquals(1, attempt.getParticipants().size());
        assertTrue(attempt.isValid());
    }

    @Test
    public void assignMultiple() {
        // Stubs/Mocks
        EnumMap<Role, Integer> requiredRoles =  new EnumMap<>(Role.class);
        requiredRoles.put(Role.DRIVER, 1);
        requiredRoles.put(Role.GUNNER, 1);
        Mission mission = mockMission(0, requiredRoles);

        Henchman henchman1 = mock(Henchman.class);
        Henchman henchman2 = mock(Henchman.class);

        // Construcción
        Attempt attempt = new Attempt(mission);
        attempt.assign(henchman1, Role.DRIVER);
        attempt.assign(henchman2, Role.GUNNER);

        // Asserts
        assertTrue(attempt.getParticipants().contains(henchman1));
        assertTrue(attempt.getParticipants().contains(henchman2));
        assertEquals(Integer.valueOf(0), attempt.getRemainingAssignments().get(Role.DRIVER));
        assertEquals(Integer.valueOf(0), attempt.getRemainingAssignments().get(Role.GUNNER));
        assertEquals(2, attempt.getParticipants().size());
        assertTrue(attempt.isValid());
    }

    @Test
    public void assignInvalidStatus() {
        // Stubs/Mocks
        EnumMap<Role, Integer> requiredRoles =  new EnumMap<>(Role.class);
        requiredRoles.put(Role.DRIVER, 1);
        Mission mission = mockMission(0, requiredRoles);
        when(mission.getFailureProb()).thenReturn(0.0);
        when(mission.getHenchmanCount()).thenReturn(1);
        when(mission.getLoot()).thenReturn(0.0);
        when(mission.getHenchmanShare()).thenReturn(0.8);

        Henchman henchman1 = mock(Henchman.class);
        when(henchman1.isSpecialistIn(Role.DRIVER)).thenReturn(true);
        Henchman henchman2 = mock(Henchman.class);

        Random rng = new Random(69);

        // Construcción
        Attempt attempt = new Attempt(mission);
        attempt.assign(henchman1, Role.DRIVER);
        attempt.resolve(rng, now);

        // Assert
        assertThrows(InvalidStateException.class, () -> attempt.assign(henchman2, Role.GUNNER));
    }

    @Test
    public void assignInvalidNullHenchman() {
        // Stubs/Mocks
        EnumMap<Role, Integer> requiredRoles =  new EnumMap<>(Role.class);
        requiredRoles.put(Role.DRIVER, 1);
        Mission mission = mockMission(0, requiredRoles);

        // Construcción
        Attempt attempt = new Attempt(mission);

        // Assert
        assertThrows(NullPointerException.class, () -> attempt.assign(null, Role.DRIVER));
    }

    @Test
    public void assignInvalidNullRole() {
        // Stubs/Mocks
        EnumMap<Role, Integer> requiredRoles =  new EnumMap<>(Role.class);
        requiredRoles.put(Role.DRIVER, 1);
        Mission mission = mockMission(0, requiredRoles);

        Henchman henchman = mock(Henchman.class);

        // Construcción
        Attempt attempt = new Attempt(mission);

        // Assert
        assertThrows(NullPointerException.class, () -> attempt.assign(henchman, null));
    }

    @Test
    public void assignLiquidatedHenchman() {
        // Stubs/Mocks
        EnumMap<Role, Integer> requiredRoles =  new EnumMap<>(Role.class);
        requiredRoles.put(Role.DRIVER, 1);
        Mission mission = mockMission(0, requiredRoles);

        Henchman henchman = mock(Henchman.class);
        when(henchman.isLiquidated()).thenReturn(true);

        // Construcción
        Attempt attempt = new Attempt(mission);

        // Assert
        assertThrows(InvalidStateException.class, () -> attempt.assign(henchman, Role.DRIVER));
    }

    @Test
    public void assignDuplicatedHenchman() {
        // Stubs/Mocks
        EnumMap<Role, Integer> requiredRoles =  new EnumMap<>(Role.class);
        requiredRoles.put(Role.DRIVER, 2);
        Mission mission = mockMission(0, requiredRoles);

        Henchman henchman = mock(Henchman.class);

        // Construcción
        Attempt attempt = new Attempt(mission);
        attempt.assign(henchman, Role.DRIVER);

        // Assert
        assertThrows(AlreadyExistsException.class, () -> attempt.assign(henchman, Role.DRIVER));
        assertEquals(Integer.valueOf(1), attempt.getRemainingAssignments().get(Role.DRIVER));
        assertTrue(attempt.getParticipants().contains(henchman));
    }

    @Test
    public void assignNotRemainingPlaces() {
        // Stubs/Mocks
        EnumMap<Role, Integer> requiredRoles =  new EnumMap<>(Role.class);
        requiredRoles.put(Role.DRIVER, 1);
        Mission mission = mockMission(0, requiredRoles);

        Henchman henchman1 = mock(Henchman.class);
        Henchman henchman2 = mock(Henchman.class);

        // Construcción
        Attempt attempt = new Attempt(mission);
        attempt.assign(henchman1, Role.DRIVER);

        // Assert
        assertThrows(InvalidDataException.class, () -> attempt.assign(henchman2, Role.DRIVER));
        assertEquals(Integer.valueOf(0), attempt.getRemainingAssignments().get(Role.DRIVER));
        assertFalse(attempt.getParticipants().contains(henchman2));
    }

    @Test
    public void unassignValid() {
        // Stubs/Mocks
        EnumMap<Role, Integer> requiredRoles =  new EnumMap<>(Role.class);
        requiredRoles.put(Role.DRIVER, 1);
        Mission mission = mockMission(0, requiredRoles);

        Henchman henchman = mock(Henchman.class);

        // Construcción
        Attempt attempt = new Attempt(mission);
        attempt.assign(henchman, Role.DRIVER);
        attempt.unassign(henchman);

        // Assert
        assertEquals(Integer.valueOf(1), attempt.getRemainingAssignments().get(Role.DRIVER));
        assertFalse(attempt.getParticipants().contains(henchman));
    }

    @Test
    public void unassignMultiple() {
        // Stubs/Mocks
        EnumMap<Role, Integer> requiredRoles =  new EnumMap<>(Role.class);
        requiredRoles.put(Role.DRIVER, 2);
        Mission mission = mockMission(0, requiredRoles);

        Henchman henchman1 = mock(Henchman.class);
        Henchman henchman2 = mock(Henchman.class);

        // Construcción
        Attempt attempt = new Attempt(mission);
        attempt.assign(henchman1, Role.DRIVER);
        attempt.assign(henchman2, Role.DRIVER);


        // Assert
        attempt.unassign(henchman1);
        assertEquals(Integer.valueOf(1), attempt.getRemainingAssignments().get(Role.DRIVER));
        assertFalse(attempt.getParticipants().contains(henchman1));
        assertTrue(attempt.getParticipants().contains(henchman2));

        attempt.unassign(henchman2);
        assertEquals(Integer.valueOf(2), attempt.getRemainingAssignments().get(Role.DRIVER));
        assertFalse(attempt.getParticipants().contains(henchman1));
        assertFalse(attempt.getParticipants().contains(henchman2));
    }

    @Test
    public void unassignNull() {
        // Stubs/Mocks
        EnumMap<Role, Integer> requiredRoles =  new EnumMap<>(Role.class);
        requiredRoles.put(Role.DRIVER, 1);
        Mission mission = mockMission(0, requiredRoles);

        // Construcción
        Attempt attempt = new Attempt(mission);

        // Assert
        assertThrows(NullPointerException.class, () -> attempt.unassign(null));
    }

    @Test
    public void unassignNotAssigned() {
        // Stubs/Mocks
        EnumMap<Role, Integer> requiredRoles =  new EnumMap<>(Role.class);
        requiredRoles.put(Role.DRIVER, 1);
        Mission mission = mockMission(0, requiredRoles);

        Henchman henchman = mock(Henchman.class);
        // Construcción
        Attempt attempt = new Attempt(mission);

        // Assert
        assertThrows(NotFoundException.class, () -> attempt.unassign(henchman));
    }

    @Test
    public void unassignInvalidStatus() {
        // Stubs/Mocks
        EnumMap<Role, Integer> requiredRoles =  new EnumMap<>(Role.class);
        requiredRoles.put(Role.DRIVER, 1);
        Mission mission = mockMission(0, requiredRoles);
        when(mission.getFailureProb()).thenReturn(0.0);
        when(mission.getHenchmanCount()).thenReturn(1);
        when(mission.getLoot()).thenReturn(0.0);
        when(mission.getHenchmanShare()).thenReturn(0.8);

        Henchman henchman = mock(Henchman.class);
        when(henchman.isSpecialistIn(Role.DRIVER)).thenReturn(true);

        Random rng = new Random(69);


        // Construcción
        Attempt attempt = new Attempt(mission);
        attempt.assign(henchman, Role.DRIVER);
        attempt.resolve(rng, now);

        // Assert
        assertThrows(InvalidStateException.class, () -> attempt.unassign(henchman));
    }

    @Test
    public void countInRoleEmpty() {
        // Stubs/Mocks
        EnumMap<Role, Integer> requiredRoles =  new EnumMap<>(Role.class);
        requiredRoles.put(Role.DRIVER, 1);
        Mission mission = mockMission(0, requiredRoles);

        // Construcción
        Attempt attempt = new Attempt(mission);

        // Assert
        assertEquals(0, attempt.countInRole());
    }

    @Test
    public void countInRoleAllSpecialists() {
        // Stubs/Mocks
        EnumMap<Role, Integer> requiredRoles =  new EnumMap<>(Role.class);
        requiredRoles.put(Role.DRIVER, 1);
        requiredRoles.put(Role.GUNNER, 1);
        Mission mission = mockMission(0, requiredRoles);

        Henchman henchman1 = mock(Henchman.class);
        when(henchman1.isSpecialistIn(Role.DRIVER)).thenReturn(true);

        Henchman henchman2 = mock(Henchman.class);
        when(henchman2.isSpecialistIn(Role.GUNNER)).thenReturn(true);
        // Construcción
        Attempt attempt = new Attempt(mission);
        attempt.assign(henchman1, Role.DRIVER);
        attempt.assign(henchman2, Role.GUNNER);

        // Assert
        assertEquals(2, attempt.countInRole());
    }

    @Test
    public void countInRoleNoSpecialists() {
        // Stubs/Mocks
        EnumMap<Role, Integer> requiredRoles =  new EnumMap<>(Role.class);
        requiredRoles.put(Role.DRIVER, 1);
        requiredRoles.put(Role.GUNNER, 1);
        Mission mission = mockMission(0, requiredRoles);

        Henchman henchman1 = mock(Henchman.class);
        when(henchman1.isSpecialistIn(Role.DRIVER)).thenReturn(false);

        Henchman henchman2 = mock(Henchman.class);
        when(henchman2.isSpecialistIn(Role.GUNNER)).thenReturn(false);
        // Construcción
        Attempt attempt = new Attempt(mission);
        attempt.assign(henchman1, Role.DRIVER);
        attempt.assign(henchman2, Role.GUNNER);

        // Assert
        assertEquals(0, attempt.countInRole());
    }

    @Test
    public void countInRoleMixed() {
        // Stubs/Mocks
        EnumMap<Role, Integer> requiredRoles =  new EnumMap<>(Role.class);
        requiredRoles.put(Role.DRIVER, 1);
        requiredRoles.put(Role.GUNNER, 1);
        Mission mission = mockMission(0, requiredRoles);

        Henchman henchman1 = mock(Henchman.class);
        when(henchman1.isSpecialistIn(Role.DRIVER)).thenReturn(false);

        Henchman henchman2 = mock(Henchman.class);
        when(henchman2.isSpecialistIn(Role.GUNNER)).thenReturn(true);
        // Construcción
        Attempt attempt = new Attempt(mission);
        attempt.assign(henchman1, Role.DRIVER);
        attempt.assign(henchman2, Role.GUNNER);

        // Assert
        assertEquals(1, attempt.countInRole());
    }

    @Test
    public void countInRoleAfterUnassign() {
        // Stubs/Mocks
        EnumMap<Role, Integer> requiredRoles =  new EnumMap<>(Role.class);
        requiredRoles.put(Role.DRIVER, 1);
        requiredRoles.put(Role.GUNNER, 1);
        Mission mission = mockMission(0, requiredRoles);

        Henchman henchman1 = mock(Henchman.class);
        when(henchman1.isSpecialistIn(Role.DRIVER)).thenReturn(true);

        Henchman henchman2 = mock(Henchman.class);
        when(henchman2.isSpecialistIn(Role.GUNNER)).thenReturn(true);
        // Construcción
        Attempt attempt = new Attempt(mission);

        // Assert
        attempt.assign(henchman1, Role.DRIVER);
        attempt.assign(henchman2, Role.GUNNER);
        assertEquals(2, attempt.countInRole());
        attempt.unassign(henchman2);
        assertEquals(1, attempt.countInRole());
    }

    @Test
    public void successProbabilityAllSpecialists() {
        // Stubs/Mocks
        EnumMap<Role, Integer> requiredRoles =  new EnumMap<>(Role.class);
        requiredRoles.put(Role.DRIVER, 1);
        requiredRoles.put(Role.GUNNER, 1);
        Mission mission = mockMission(0, requiredRoles);
        when(mission.getFailureProb()).thenReturn(0.2);
        when(mission.getHenchmanCount()).thenReturn(2);

        Henchman henchman1 = mock(Henchman.class);
        when(henchman1.isSpecialistIn(Role.DRIVER)).thenReturn(true);

        Henchman henchman2 = mock(Henchman.class);
        when(henchman2.isSpecialistIn(Role.GUNNER)).thenReturn(true);

        // Construcción
        Attempt attempt = new Attempt(mission);
        attempt.assign(henchman1, Role.DRIVER);
        attempt.assign(henchman2, Role.GUNNER);

        // Assert
        assertEquals(0.8, attempt.successProbability(), 0.0);
    }

    @Test
    public void successProbabilityNoSpecialists() {
        // Stubs/Mocks
        EnumMap<Role, Integer> requiredRoles =  new EnumMap<>(Role.class);
        requiredRoles.put(Role.DRIVER, 1);
        requiredRoles.put(Role.GUNNER, 1);
        Mission mission = mockMission(0, requiredRoles);
        when(mission.getFailureProb()).thenReturn(0.2);
        when(mission.getHenchmanCount()).thenReturn(2);

        Henchman henchman1 = mock(Henchman.class);
        when(henchman1.isSpecialistIn(Role.DRIVER)).thenReturn(false);

        Henchman henchman2 = mock(Henchman.class);
        when(henchman2.isSpecialistIn(Role.GUNNER)).thenReturn(false);

        // Construcción
        Attempt attempt = new Attempt(mission);
        attempt.assign(henchman1, Role.DRIVER);
        attempt.assign(henchman2, Role.GUNNER);

        // Assert
        assertEquals(0.0, attempt.successProbability(), 0.0);
    }

    @Test
    public void successProbabilityMixed() {
        // Stubs/Mocks
        EnumMap<Role, Integer> requiredRoles =  new EnumMap<>(Role.class);
        requiredRoles.put(Role.DRIVER, 1);
        requiredRoles.put(Role.GUNNER, 1);
        Mission mission = mockMission(0, requiredRoles);
        when(mission.getFailureProb()).thenReturn(0.2);
        when(mission.getHenchmanCount()).thenReturn(2);

        Henchman henchman1 = mock(Henchman.class);
        when(henchman1.isSpecialistIn(Role.DRIVER)).thenReturn(false);

        Henchman henchman2 = mock(Henchman.class);
        when(henchman2.isSpecialistIn(Role.GUNNER)).thenReturn(true);

        // Construcción
        Attempt attempt = new Attempt(mission);
        attempt.assign(henchman1, Role.DRIVER);
        attempt.assign(henchman2, Role.GUNNER);

        // Assert
        assertEquals(0.4, attempt.successProbability(), 0.0);
    }

    @Test
    public void successProbabilityNoFailure() {
        // Stubs/Mocks
        EnumMap<Role, Integer> requiredRoles =  new EnumMap<>(Role.class);
        requiredRoles.put(Role.DRIVER, 1);
        requiredRoles.put(Role.GUNNER, 1);
        Mission mission = mockMission(0, requiredRoles);
        when(mission.getFailureProb()).thenReturn(0.0);
        when(mission.getHenchmanCount()).thenReturn(2);

        Henchman henchman1 = mock(Henchman.class);
        when(henchman1.isSpecialistIn(Role.DRIVER)).thenReturn(true);

        Henchman henchman2 = mock(Henchman.class);
        when(henchman2.isSpecialistIn(Role.GUNNER)).thenReturn(true);

        // Construcción
        Attempt attempt = new Attempt(mission);
        attempt.assign(henchman1, Role.DRIVER);
        attempt.assign(henchman2, Role.GUNNER);

        // Assert
        assertEquals(1.0, attempt.successProbability(), 0.0);
    }

    @Test
    public void successProbabilityCertainFailure() {
        // Stubs/Mocks
        EnumMap<Role, Integer> requiredRoles =  new EnumMap<>(Role.class);
        requiredRoles.put(Role.DRIVER, 1);
        requiredRoles.put(Role.GUNNER, 1);
        Mission mission = mockMission(0, requiredRoles);
        when(mission.getFailureProb()).thenReturn(1.0);
        when(mission.getHenchmanCount()).thenReturn(2);

        Henchman henchman1 = mock(Henchman.class);
        when(henchman1.isSpecialistIn(Role.DRIVER)).thenReturn(true);

        Henchman henchman2 = mock(Henchman.class);
        when(henchman2.isSpecialistIn(Role.GUNNER)).thenReturn(true);

        // Construcción
        Attempt attempt = new Attempt(mission);
        attempt.assign(henchman1, Role.DRIVER);
        attempt.assign(henchman2, Role.GUNNER);

        // Assert
        assertEquals(0.0, attempt.successProbability(), 0.0);
    }

    @Test
    public void successProbabilityNoAssignments() {
        // Stubs/Mocks
        EnumMap<Role, Integer> requiredRoles =  new EnumMap<>(Role.class);
        requiredRoles.put(Role.DRIVER, 1);
        requiredRoles.put(Role.GUNNER, 1);
        Mission mission = mockMission(0, requiredRoles);
        when(mission.getFailureProb()).thenReturn(0.0);
        when(mission.getHenchmanCount()).thenReturn(2);

        // Construcción
        Attempt attempt = new Attempt(mission);

        // Assert
        assertEquals(0.0, attempt.successProbability(), 0.0);
    }

    @Test
    public void isValidCorrect() {
        // Stubs/Mocks
        EnumMap<Role, Integer> requiredRoles =  new EnumMap<>(Role.class);
        requiredRoles.put(Role.DRIVER, 1);
        requiredRoles.put(Role.GUNNER, 1);
        Mission mission = mockMission(0, requiredRoles);

        Henchman henchman1 = mock(Henchman.class);

        Henchman henchman2 = mock(Henchman.class);
        // Construcción
        Attempt attempt = new Attempt(mission);
        attempt.assign(henchman1, Role.DRIVER);
        attempt.assign(henchman2, Role.GUNNER);

        // Assert
        assertTrue(attempt.isValid());
    }

    @Test
    public void isValidEmpty() {
        // Stubs/Mocks
        EnumMap<Role, Integer> requiredRoles =  new EnumMap<>(Role.class);
        requiredRoles.put(Role.DRIVER, 2);
        requiredRoles.put(Role.GUNNER, 1);
        Mission mission = mockMission(0, requiredRoles);

        // Construcción
        Attempt attempt = new Attempt(mission);

        // Assert
        assertFalse(attempt.isValid());
    }

    @Test
    public void isValidIncomplete() {
        // Stubs/Mocks
        EnumMap<Role, Integer> requiredRoles =  new EnumMap<>(Role.class);
        requiredRoles.put(Role.DRIVER, 2);
        requiredRoles.put(Role.GUNNER, 1);
        Mission mission = mockMission(0, requiredRoles);

        Henchman henchman1 = mock(Henchman.class);
        Henchman henchman2 = mock(Henchman.class);

        // Construcción
        Attempt attempt = new Attempt(mission);
        attempt.assign(henchman1, Role.DRIVER);
        attempt.assign(henchman2, Role.GUNNER);

        // Assert
        assertFalse(attempt.isValid());
    }

    @Test
    public void isValidAfterUnassign() {
        // Stubs/Mocks
        EnumMap<Role, Integer> requiredRoles =  new EnumMap<>(Role.class);
        requiredRoles.put(Role.DRIVER, 1);
        requiredRoles.put(Role.GUNNER, 1);
        Mission mission = mockMission(0, requiredRoles);

        Henchman henchman1 = mock(Henchman.class);
        Henchman henchman2 = mock(Henchman.class);

        // Construcción
        Attempt attempt = new Attempt(mission);
        attempt.assign(henchman1, Role.DRIVER);
        attempt.assign(henchman2, Role.GUNNER);

        // Assert
        assertTrue(attempt.isValid());

        attempt.unassign(henchman1);
        assertFalse(attempt.isValid());
    }

    @Test
    public void resolveSuccess() {
        // Stubs/Mocks
        EnumMap<Role, Integer> requiredRoles =  new EnumMap<>(Role.class);
        requiredRoles.put(Role.DRIVER, 1);
        requiredRoles.put(Role.GUNNER, 1);
        Mission mission = mockMission(0, requiredRoles);

        when(mission.getFailureProb()).thenReturn(0.0);

        when(mission.getLoot()).thenReturn(100.0);
        when(mission.getHenchmanShare()).thenReturn(0.8);
        when(mission.getHenchmanCount()).thenReturn(2);

        Henchman henchman1 = mock(Henchman.class);
        when(henchman1.isSpecialistIn(Role.DRIVER)).thenReturn(true);
        Henchman henchman2 = mock(Henchman.class);
        when(henchman2.isSpecialistIn(Role.GUNNER)).thenReturn(true);

        Random rng = new Random(69);

        // Construcción
        Attempt attempt = new Attempt(mission);
        attempt.assign(henchman1, Role.DRIVER);
        attempt.assign(henchman2, Role.GUNNER);

        // Assert
        assertTrue(attempt.resolve(rng, now));
        assertTrue(attempt.getIsSuccessful());
        assertEquals(AttemptStatus.SUCCEEDED, attempt.getStatus());
        assertEquals(100.0, attempt.getLoot(), 0.0);
        assertEquals(20.0, attempt.getDonShare(),0.000001);
        assertEquals(2, attempt.getParticipation().size());
        assertEquals(now, attempt.getTimeStamp());
        for (Participation participation : attempt.getParticipation()) {
            assertSame(attempt, participation.getAttempt());
            assertTrue(attempt.getParticipants().contains(participation.getHenchman()));
            assertTrue(participation.isInRole());
            assertEquals(100.0 * Role.getShare(participation.getPlayedRole()), participation.getPayout(), 0.000001);
            verify(participation.getHenchman()).addParticipation(participation);
            verify(participation.getHenchman()).addEarnings(participation.getPayout());
        }
        verify(mission).addAttempt(attempt);
    }

    @Test
    public void resolveFailure() {
        // Stubs/Mocks
        EnumMap<Role, Integer> requiredRoles =  new EnumMap<>(Role.class);
        requiredRoles.put(Role.DRIVER, 1);
        requiredRoles.put(Role.GUNNER, 1);
        Mission mission = mockMission(0, requiredRoles);

        when(mission.getFailureProb()).thenReturn(1.0);

        when(mission.getLoot()).thenReturn(100.0);
        when(mission.getHenchmanShare()).thenReturn(0.8);
        when(mission.getHenchmanCount()).thenReturn(2);

        Henchman henchman1 = mock(Henchman.class);
        when(henchman1.isSpecialistIn(Role.DRIVER)).thenReturn(true);
        Henchman henchman2 = mock(Henchman.class);
        when(henchman2.isSpecialistIn(Role.GUNNER)).thenReturn(true);

        Random rng = new Random(69);

        // Construcción
        Attempt attempt = new Attempt(mission);
        attempt.assign(henchman1, Role.DRIVER);
        attempt.assign(henchman2, Role.GUNNER);

        // Assert
        assertFalse(attempt.resolve(rng, now));
        assertFalse(attempt.getIsSuccessful());
        assertEquals(AttemptStatus.FAILED, attempt.getStatus());
        assertEquals(0.0, attempt.getLoot(), 0.0);
        assertEquals(0.0, attempt.getDonShare(),0.000001);
        assertEquals(2, attempt.getParticipation().size());
        assertEquals(now, attempt.getTimeStamp());
        for (Participation participation : attempt.getParticipation()) {
            assertSame(attempt, participation.getAttempt());
            assertTrue(attempt.getParticipants().contains(participation.getHenchman()));
            assertTrue(participation.isInRole());
            assertEquals(0.0 * Role.getShare(participation.getPlayedRole()), participation.getPayout(), 0.000001);
            verify(participation.getHenchman()).addParticipation(participation);
            verify(participation.getHenchman()).addEarnings(0.0);
        }
        verify(mission).addAttempt(attempt);
    }

    @Test
    public void resolveNullRandom() {
        // Stubs/Mocks
        EnumMap<Role, Integer> requiredRoles = new EnumMap<>(Role.class);
        requiredRoles.put(Role.DRIVER, 1);
        Mission mission = mockMission(0, requiredRoles);

        Henchman henchman = mock(Henchman.class);

        // Construcción
        Attempt attempt = new Attempt(mission);
        attempt.assign(henchman, Role.DRIVER);

        // Asserts
        assertThrows(NullPointerException.class, () -> attempt.resolve(null, now));
        assertEquals(AttemptStatus.PENDING, attempt.getStatus());
        assertThrows(InvalidStateException.class, attempt::getParticipation);
        verify(mission, never()).addAttempt(any(Attempt.class));
        verify(henchman, never()).addParticipation(any(Participation.class));
    }

    @Test
    public void resolveNullTimeStamp() {
        // Stubs/Mocks
        EnumMap<Role, Integer> requiredRoles = new EnumMap<>(Role.class);
        requiredRoles.put(Role.DRIVER, 1);
        Mission mission = mockMission(0, requiredRoles);

        Henchman henchman = mock(Henchman.class);
        Random rng = new Random(69);

        // Construcción
        Attempt attempt = new Attempt(mission);
        attempt.assign(henchman, Role.DRIVER);

        // Asserts
        assertThrows(NullPointerException.class, () -> attempt.resolve(rng, null));
        assertEquals(AttemptStatus.PENDING, attempt.getStatus());
        assertThrows(InvalidStateException.class, attempt::getParticipation);
        verify(mission, never()).addAttempt(any(Attempt.class));
        verify(henchman, never()).addParticipation(any(Participation.class));
    }

    @Test
    public void resolveNotLaunchable() {
        // Stubs/Mocks
        EnumMap<Role, Integer> requiredRoles = new EnumMap<>(Role.class);
        requiredRoles.put(Role.DRIVER, 1);
        Mission mission = mockMission(0, requiredRoles);
        when(mission.isLaunchable()).thenReturn(false);

        Henchman henchman = mock(Henchman.class);
        Random rng = new Random(69);

        // Construcción
        Attempt attempt = new Attempt(mission);
        attempt.assign(henchman, Role.DRIVER);


        // Asserts
        assertThrows(InvalidStateException.class, () -> attempt.resolve(rng, now));
        assertEquals(AttemptStatus.PENDING, attempt.getStatus());
        assertThrows(InvalidStateException.class, attempt::getParticipation);
        verify(mission, never()).addAttempt(any(Attempt.class));
        verify(henchman, never()).addParticipation(any(Participation.class));
    }

    @Test
    public void resolveOutOfOrder() {
        // Stubs/Mocks
        EnumMap<Role, Integer> requiredRoles = new EnumMap<>(Role.class);
        requiredRoles.put(Role.DRIVER, 1);
        Mission mission = mockMission(0, requiredRoles);

        Henchman henchman = mock(Henchman.class);
        Random rng = new Random(69);

        // Construcción
        Attempt attempt = new Attempt(mission);
        attempt.assign(henchman, Role.DRIVER);

        when(mission.getNumAttempts()).thenReturn(1);

        // Asserts
        assertThrows(InvalidStateException.class, () -> attempt.resolve(rng, now));
        assertEquals(AttemptStatus.PENDING, attempt.getStatus());
        assertThrows(InvalidStateException.class, attempt::getParticipation);
        verify(mission, never()).addAttempt(any(Attempt.class));
        verify(henchman, never()).addParticipation(any(Participation.class));
    }

    @Test
    public void resolveIncompleteTeam() {
        // Stubs/Mocks
        EnumMap<Role, Integer> requiredRoles = new EnumMap<>(Role.class);
        requiredRoles.put(Role.DRIVER, 2);
        Mission mission = mockMission(0, requiredRoles);

        Henchman henchman = mock(Henchman.class);
        Random rng = new Random(69);

        // Construcción
        Attempt attempt = new Attempt(mission);
        attempt.assign(henchman, Role.DRIVER);

        // Asserts
        assertFalse(attempt.isValid());
        assertThrows(InvalidStateException.class, () -> attempt.resolve(rng, now));
        assertEquals(AttemptStatus.PENDING, attempt.getStatus());
        assertThrows(InvalidStateException.class, attempt::getParticipation);
        verify(mission, never()).addAttempt(any(Attempt.class));
        verify(henchman, never()).addParticipation(any(Participation.class));
    }

    @Test
    public void resolveAlreadyResolved() {
        // Stubs/Mocks
        EnumMap<Role, Integer> requiredRoles =  new EnumMap<>(Role.class);
        requiredRoles.put(Role.DRIVER, 1);
        Mission mission = mockMission(0, requiredRoles);

        when(mission.getFailureProb()).thenReturn(0.0);

        when(mission.getLoot()).thenReturn(100.0);
        when(mission.getHenchmanShare()).thenReturn(0.8);
        when(mission.getHenchmanCount()).thenReturn(1);

        Henchman henchman = mock(Henchman.class);
        when(henchman.isSpecialistIn(Role.DRIVER)).thenReturn(true);

        Random rng = new Random(69);

        // Construcción
        Attempt attempt = new Attempt(mission);
        attempt.assign(henchman, Role.DRIVER);

        // Assert
        assertTrue(attempt.resolve(rng, now));
        Participation originalParticipation = attempt.getParticipation().getFirst();
        assertThrows(InvalidStateException.class, () -> attempt.resolve(rng, now));
        assertEquals(now, attempt.getTimeStamp());

        assertEquals(AttemptStatus.SUCCEEDED, attempt.getStatus());
        assertEquals(1, attempt.getParticipation().size());
        assertSame(originalParticipation, attempt.getParticipation().getFirst());
        verify(henchman, times(1)).addParticipation(originalParticipation);
        verify(henchman, times(1)).addEarnings(originalParticipation.getPayout());
        verify(mission, times(1)).addAttempt(attempt);
        assertEquals(now, attempt.getTimeStamp());
    }

    @Test
    public void invalidGetIsSuccessfulWhilePending() {
        // Stubs/Mocks
        EnumMap<Role, Integer> requiredRoles =  new EnumMap<>(Role.class);
        requiredRoles.put(Role.DRIVER, 1);
        Mission mission = mockMission(0, requiredRoles);

        // Construcción
        Attempt attempt = new Attempt(mission);

        // Attempt
        assertThrows(InvalidStateException.class, attempt::getIsSuccessful);
    }

    @Test
    public void invalidGetLootWhilePending() {
        // Stubs/Mocks
        EnumMap<Role, Integer> requiredRoles =  new EnumMap<>(Role.class);
        requiredRoles.put(Role.DRIVER, 1);
        Mission mission = mockMission(0, requiredRoles);

        // Construcción
        Attempt attempt = new Attempt(mission);

        // Attempt
        assertThrows(InvalidStateException.class, attempt::getLoot);
    }

    @Test
    public void invalidGetDonShareWhilePending() {
        // Stubs/Mocks
        EnumMap<Role, Integer> requiredRoles =  new EnumMap<>(Role.class);
        requiredRoles.put(Role.DRIVER, 1);
        Mission mission = mockMission(0, requiredRoles);

        // Construcción
        Attempt attempt = new Attempt(mission);

        // Attempt
        assertThrows(InvalidStateException.class, attempt::getDonShare);
    }
}