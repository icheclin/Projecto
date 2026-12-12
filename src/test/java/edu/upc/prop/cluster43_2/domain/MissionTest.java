package edu.upc.prop.cluster43_2.domain;

import edu.upc.prop.cluster43_2.domain.exceptions.InvalidDataException;
import edu.upc.prop.cluster43_2.domain.exceptions.InvalidStateException;
import edu.upc.prop.cluster43_2.domain.model.*;
import org.junit.Test;

import java.util.Arrays;
import java.util.Map;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Test de la clase Mission
 *
 * @author Patricio André Rojas Condori
 */
public class MissionTest {
    private final double MARGEN_ERROR = 0.0001;

    @Test
    public void constructorAvailable() {
        Map<Role, Integer> roles = Map.of(
                Role.DRIVER, 1, Role.GUNNER, 1, Role.HACKER, 2);
        Mission mission = new Mission("LibertyCity_bank", 1000.0, 0.25,
                roles, MissionStatus.AVAILABLE);

        assertEquals("LibertyCity_bank", mission.getName());
        assertEquals(1000.0, mission.getLoot(), MARGEN_ERROR);
        assertEquals(0.25, mission.getFailureProb(), MARGEN_ERROR);
        assertEquals(roles, mission.getRequiredRoles());
        assertEquals(MissionStatus.AVAILABLE, mission.getStatus());
        assertFalse(mission.isArchived());
        assertEquals(0, mission.getNumAttempts());
        assertEquals(0, mission.getFailureCount());
        assertTrue(mission.getAttempts().isEmpty());
        assertEquals(4, mission.getHenchmanCount());
        assertEquals(0.41, mission.getHenchmanShare(), MARGEN_ERROR);
    }

    @Test
    public void constructorBlocked() {
        Mission mission = newFullMission(MissionStatus.BLOCKED);

        assertEquals(MissionStatus.BLOCKED, mission.getStatus());
        assertTrue(mission.getAttempts().isEmpty());
        assertFalse(mission.isLaunchable());
    }

    @Test
    public void constructorInvalidName() {
        for (String name : Arrays.asList(null, "", " ", "\t\n")) {
            assertThrows(InvalidDataException.class,
                    () -> new Mission(name, 1000.0, 0.25, minimunValidRoles(), MissionStatus.AVAILABLE));
        }
    }

    @Test
    public void constructorInvalidInitialStatus() {
        for (MissionStatus status : Arrays.asList(MissionStatus.FAILED, MissionStatus.COMPLETED, null)) {
            assertThrows(InvalidDataException.class, () -> newFullMission(status));
        }
    }

    @Test
    public void probabilitiesExtremeValidRanges() {
        for (double probability : new double[]{0.0, 1.0}) {
            Mission mission = new Mission("LibertyCity_bank", 67.0, probability, minimunValidRoles(), MissionStatus.AVAILABLE);
            assertEquals(probability, mission.getFailureProb(), MARGEN_ERROR);
        }
    }

    @Test
    public void constructorNegativeLoot() {
        assertThrows(InvalidDataException.class,
                () -> new Mission("LibertyCity_bank", -0.01, 0.25,
                        minimunValidRoles(), MissionStatus.AVAILABLE));
    }

    @Test
    public void constructorProbabilityOutOfRange() {
        for (double probability : new double[]{-0.01, 1.01,}) {
            assertThrows(InvalidDataException.class,
                    () -> new Mission("LibertyCity_bank", 1000.0, probability, minimunValidRoles(), MissionStatus.AVAILABLE));
        }
    }

    @Test
    public void constructorNullRequiredRoles() {
        assertThrows(InvalidDataException.class,
                () -> new Mission("LibertyCity_bank", 1000.0, 0.25, null, MissionStatus.AVAILABLE));
    }

    @Test
    public void constructorInvalidRequiredRoles() {
        for (Map<Role, Integer> roles : invalidRoleTemplates()) {
            assertThrows(
                    InvalidDataException.class,
                    () -> new Mission("LibertyCity_bank", 1000.0, 0.25, roles, MissionStatus.AVAILABLE));
        }
    }

    @Test
    public void constructorZeroOptionalRoleCount() {
        Mission mission = new Mission("LibertyCity_bank", 1000.0, 0.25,
                Map.of(Role.DRIVER, 1, Role.HACKER, 0),
                MissionStatus.AVAILABLE);

        assertEquals(1, mission.getHenchmanCount());
        assertEquals(0.15, mission.getHenchmanShare(), MARGEN_ERROR);
    }

    @Test
    public void constructorAssureDonGetsShare80() {
        Mission mission = new Mission("LibertyCity_bank", 1000.0, 0.25,
                Map.of(Role.DRIVER, 2, Role.GUNNER, 2, Role.NEGOTIATOR, 1),
                MissionStatus.AVAILABLE);

        assertEquals(0.80, mission.getHenchmanShare(), MARGEN_ERROR);
    }

    @Test
    public void constructorRejectsShareAbove80() {
        assertThrows(InvalidDataException.class,
                () -> new Mission("LibertyCity_bank", 1000.0, 0.25,
                        Map.of(Role.DRIVER, 2, Role.GUNNER, 2, Role.NEGOTIATOR, 1, Role.HACKER, 1),
                        MissionStatus.AVAILABLE));
    }

    @Test
    public void setRequiredRolesRejectsShareAbove80() {
        Mission mission = new Mission("LibertyCity_bank", 1000.0, 0.25,
                minimunValidRoles(), MissionStatus.AVAILABLE);

        assertThrows(InvalidDataException.class,
                () -> mission.setRequiredRoles(
                        Map.of(Role.DRIVER, 2, Role.GUNNER, 2, Role.NEGOTIATOR, 1, Role.HACKER, 1)));
        assertEquals(0.15, mission.getHenchmanShare(), MARGEN_ERROR);
    }

    @Test
    public void constructorCopiesRequiredRoles() {
        Map<Role, Integer> roles = minimunValidRoles();
        Mission mission = new Mission("LibertyCity_bank", 1000.0, 0.25,
                roles, MissionStatus.AVAILABLE);

        roles.put(Role.DRIVER, 6);
        roles.put(Role.GUNNER, 7);

        assertEquals(minimunValidRoles(), mission.getRequiredRoles());
        assertEquals(1, mission.getHenchmanCount());
        assertEquals(0.15, mission.getHenchmanShare(), MARGEN_ERROR);
    }

    @Test
    public void setAvailableWithoutPrerequisites() {
        Mission mission = newFullMission(MissionStatus.BLOCKED);

        assertTrue(mission.setAvailable(List.of()));
        assertEquals(MissionStatus.AVAILABLE, mission.getStatus());
        assertTrue(mission.isLaunchable());
        assertTrue(mission.getAttempts().isEmpty());
    }

    @Test
    public void setAvailableWithCompletedPrerequisites() {
        Mission first = prerequisite(MissionStatus.COMPLETED);
        Mission second = prerequisite(MissionStatus.COMPLETED);

        Mission mission = newFullMission(MissionStatus.BLOCKED);

        assertTrue(mission.setAvailable(List.of(first, second)));
        assertEquals(MissionStatus.AVAILABLE, mission.getStatus());
        assertEquals(0, mission.getNumAttempts());
    }

    @Test
    public void setAvailableWithUncompletedPrerequisite() {
        for (MissionStatus status : List.of(MissionStatus.BLOCKED, MissionStatus.AVAILABLE, MissionStatus.FAILED)) {
            Mission completed = prerequisite(MissionStatus.COMPLETED);
            Mission pending = prerequisite(status);
            Mission mission = newFullMission(MissionStatus.BLOCKED);

            assertFalse(mission.setAvailable(List.of(pending, completed)));
            assertEquals(MissionStatus.BLOCKED, mission.getStatus());
        }
    }

    @Test
    public void setAvailableAfterLastPrerequisiteCompletes() {
        Mission first = prerequisite(MissionStatus.COMPLETED);
        Mission last = prerequisite(MissionStatus.FAILED);
        Mission mission = newFullMission(MissionStatus.BLOCKED);

        assertFalse(mission.setAvailable(List.of(first, last)));
        assertEquals(MissionStatus.BLOCKED, mission.getStatus());

        when(last.getStatus()).thenReturn(MissionStatus.COMPLETED);

        assertTrue(mission.setAvailable(List.of(first, last)));
        assertEquals(MissionStatus.AVAILABLE, mission.getStatus());
    }

    @Test
    public void setAvailableNullPrerequisites() {
        Mission mission = newFullMission(MissionStatus.BLOCKED);

        assertThrows(InvalidDataException.class, () -> mission.setAvailable(null));
        assertEquals(MissionStatus.BLOCKED, mission.getStatus());
    }

    @Test
    public void setAvailableArchivedMission() {
        Mission mission = newFullMission(MissionStatus.BLOCKED);
        mission.archive();

        assertFalse(mission.setAvailable(List.of(prerequisite(MissionStatus.COMPLETED))));
        assertEquals(MissionStatus.BLOCKED, mission.getStatus());
        assertTrue(mission.isArchived());
        assertFalse(mission.isLaunchable());
    }

    @Test
    public void addSuccessfulAttempt() {
        Mission mission = newFullMission(MissionStatus.AVAILABLE);
        Attempt succeeded = attempt(mission, 1, AttemptStatus.SUCCEEDED);
        mission.addAttempt(succeeded);

        assertEquals(MissionStatus.COMPLETED, mission.getStatus());
        assertEquals(1, mission.getNumAttempts());
        assertEquals(0, mission.getFailureCount());
        assertSame(succeeded, mission.getAttempts().getFirst());
        assertFalse(mission.isLaunchable());
    }

    @Test
    public void addFailedAttempt() {
        Mission mission = newFullMission(MissionStatus.AVAILABLE);
        Attempt failed = attempt(mission, 1, AttemptStatus.FAILED);

        mission.addAttempt(failed);

        assertEquals(MissionStatus.FAILED, mission.getStatus());
        assertEquals(1, mission.getNumAttempts());
        assertEquals(1, mission.getFailureCount());
        assertTrue(mission.isLaunchable(true));
        assertFalse(mission.isLaunchable(false));
    }

    @Test
    public void addNullAttempt() {
        Mission mission = newFullMission(MissionStatus.AVAILABLE);

        assertThrows(InvalidDataException.class, () -> mission.addAttempt(null));
        assertEmptyAvailableMission(mission);
    }

    @Test
    public void addPendingAttempt() {
        Mission mission = newFullMission(MissionStatus.AVAILABLE);
        Attempt pending = attempt(mission, 1, AttemptStatus.PENDING);

        assertThrows(InvalidDataException.class, () -> mission.addAttempt(pending));
        assertEmptyAvailableMission(mission);
    }

    @Test
    public void addAttemptWithNullStatus() {
        Mission mission = newFullMission(MissionStatus.AVAILABLE);
        Attempt invalid = attempt(mission, 1, null);

        assertThrows(InvalidDataException.class, () -> mission.addAttempt(invalid));
        assertEmptyAvailableMission(mission);
    }

    @Test
    public void addAttemptFromAnotherMission() {
        Mission mission = newFullMission(MissionStatus.AVAILABLE);
        Mission other = newFullMission(MissionStatus.AVAILABLE);
        Attempt ecstranyp = attempt(other, 1, AttemptStatus.SUCCEEDED);

        assertThrows(InvalidDataException.class, () -> mission.addAttempt(ecstranyp));
        assertEmptyAvailableMission(mission);
        assertEmptyAvailableMission(other);
    }

    @Test
    public void addAttemptWithInvalidNumber() {
        Mission mission = newFullMission(MissionStatus.AVAILABLE);

        for (int number : new int[]{-1, 0, 2}) {
            Attempt invalid = attempt(mission, number, AttemptStatus.FAILED);
            assertThrows(InvalidDataException.class, () -> mission.addAttempt(invalid));
            assertEmptyAvailableMission(mission);
        }
    }

    @Test
    public void addDuplicateAttempt() {
        Mission mission = newFullMission(MissionStatus.AVAILABLE);
        Attempt failed = attempt(mission, 1, AttemptStatus.FAILED);
        mission.addAttempt(failed);

        assertThrows(InvalidDataException.class, () -> mission.addAttempt(failed));
        assertEquals(MissionStatus.FAILED, mission.getStatus());
        assertEquals(List.of(failed), mission.getAttempts());
        assertEquals(1, mission.getFailureCount());
    }

    @Test
    public void addAttemptToBlockedMission() {
        Mission mission = newFullMission(MissionStatus.BLOCKED);
        Attempt resolved = attempt(mission, 1, AttemptStatus.SUCCEEDED);

        assertThrows(InvalidStateException.class, () -> mission.addAttempt(resolved));
        assertEquals(MissionStatus.BLOCKED, mission.getStatus());
        assertTrue(mission.getAttempts().isEmpty());
        assertEquals(0, mission.getFailureCount());
    }

    @Test
    public void addAttemptToCompletedMission() {
        Mission mission = newFullMission(MissionStatus.AVAILABLE);
        Attempt succeeded = attempt(mission, 1, AttemptStatus.SUCCEEDED);
        mission.addAttempt(succeeded);
        Attempt extra = attempt(mission, 2, AttemptStatus.FAILED);

        assertThrows(InvalidStateException.class, () -> mission.addAttempt(extra));
        assertEquals(MissionStatus.COMPLETED, mission.getStatus());
        assertEquals(List.of(succeeded), mission.getAttempts());
        assertEquals(0, mission.getFailureCount());
    }

    @Test
    public void isLaunchableAfterChanges() {
        Mission mission = newFullMission(MissionStatus.BLOCKED);
        assertFalse(mission.isLaunchable());
        assertFalse(mission.isLaunchable(false));
        assertFalse(mission.isLaunchable(true));

        mission.setAvailable(List.of(prerequisite(MissionStatus.COMPLETED)));
        assertTrue(mission.isLaunchable());
        assertTrue(mission.isLaunchable(false));
        assertTrue(mission.isLaunchable(true));

        mission.addAttempt(attempt(mission, 1, AttemptStatus.FAILED));
        assertTrue(mission.isLaunchable());
        assertFalse(mission.isLaunchable(false));
        assertTrue(mission.isLaunchable(true));

        mission.addAttempt(attempt(mission, 2, AttemptStatus.SUCCEEDED));
        assertFalse(mission.isLaunchable());
        assertFalse(mission.isLaunchable(false));
        assertFalse(mission.isLaunchable(true));
    }

    @Test
    public void setLootValidAndZero() {
        Mission mission = newFullMission(MissionStatus.AVAILABLE);

        mission.setLoot(2500.5);
        assertEquals(2500.5, mission.getLoot(), MARGEN_ERROR);
        mission.setLoot(0.0);
        assertEquals(0.0, mission.getLoot(), MARGEN_ERROR);
        assertEmptyAvailableMission(mission);
    }

    @Test
    public void setLootNegativePreservesValue() {
        Mission mission = newFullMission(MissionStatus.AVAILABLE);

        assertThrows(InvalidDataException.class, () -> mission.setLoot(-0.01));
        assertEquals(1000.0, mission.getLoot(), MARGEN_ERROR);
    }


    @Test
    public void setFailureProbValidAndBoundaries() {
        Mission mission = newFullMission(MissionStatus.AVAILABLE);

        for (double probability : new double[]{0.0, 0.7, 1.0}) {
            mission.setFailureProb(probability);
            assertEquals(probability, mission.getFailureProb(), MARGEN_ERROR);
        }
        assertEmptyAvailableMission(mission);
    }

    @Test
    public void setFailureProbOutOfRangePreservesValue() {
        Mission mission = newFullMission(MissionStatus.AVAILABLE);

        for (double probability : new double[]{-0.01, 1.01}) {
            assertThrows(InvalidDataException.class, () -> mission.setFailureProb(probability));
            assertEquals(0.25, mission.getFailureProb(), MARGEN_ERROR);
        }
    }

    @Test
    public void setRequiredRolesUpdatesCountAndShare() {
        Mission mission = newFullMission(MissionStatus.AVAILABLE);
        Map<Role, Integer> roles = Map.of(Role.DRIVER, 1, Role.GUNNER, 1,
                Role.HACKER, 1, Role.LOCKPICKER, 1, Role.NEGOTIATOR, 1);

        mission.setRequiredRoles(roles);

        assertEquals(roles, mission.getRequiredRoles());
        assertEquals(5, mission.getHenchmanCount());
        assertEquals(0.53, mission.getHenchmanShare(), MARGEN_ERROR);
        assertEmptyAvailableMission(mission);
    }

    @Test
    public void setRequiredRolesNullPreservesTemplate() {
        Mission mission = newFullMission(MissionStatus.AVAILABLE);

        assertThrows(InvalidDataException.class, () -> mission.setRequiredRoles(null));
        assertEquals(minimunValidRoles(), mission.getRequiredRoles());
        assertEquals(1, mission.getHenchmanCount());
        assertEquals(0.15, mission.getHenchmanShare(), MARGEN_ERROR);
    }

    @Test
    public void setRequiredRolesCopiesTemplate() {
        Mission mission = newFullMission(MissionStatus.AVAILABLE);
        Map<Role, Integer> roles = minimunValidRoles();
        roles.put(Role.HACKER, 2);

        mission.setRequiredRoles(roles);
        roles.clear();

        assertEquals(Map.of(Role.DRIVER, 1, Role.HACKER, 2), mission.getRequiredRoles());
        assertEquals(3, mission.getHenchmanCount());
        assertEquals(0.21, mission.getHenchmanShare(), MARGEN_ERROR);
    }

    @Test
    public void getRequiredRolesCannotModifyTemplate() {
        Mission mission = newFullMission(MissionStatus.AVAILABLE);
        Map<Role, Integer> roles = mission.getRequiredRoles();

        assertThrows(UnsupportedOperationException.class, roles::clear);
        assertThrows(UnsupportedOperationException.class, () -> roles.put(Role.GUNNER, 2));
        assertThrows(UnsupportedOperationException.class, () -> roles.remove(Role.DRIVER));
        assertEquals(minimunValidRoles(), mission.getRequiredRoles());
    }

    @Test
    public void settersOnBlockedMissionPreserveStatus() {
        Mission mission = newFullMission(MissionStatus.BLOCKED);

        mission.setLoot(2000.0);
        mission.setFailureProb(0.5);
        mission.setRequiredRoles(Map.of(Role.DRIVER, 2));

        assertEquals(2000.0, mission.getLoot(), MARGEN_ERROR);
        assertEquals(0.5, mission.getFailureProb(), MARGEN_ERROR);
        assertEquals(2, mission.getHenchmanCount());
        assertEquals(MissionStatus.BLOCKED, mission.getStatus());
        assertTrue(mission.getAttempts().isEmpty());
    }

    @Test
    public void settersOnFailedMissionPreserveHistory() {
        Mission mission = newFullMission(MissionStatus.AVAILABLE);
        Attempt failed = attempt(mission, 1, AttemptStatus.FAILED);
        mission.addAttempt(failed);

        mission.setLoot(2000.0);
        mission.setFailureProb(0.5);
        mission.setRequiredRoles(Map.of(Role.DRIVER, 2));

        assertEquals(2000.0, mission.getLoot(), MARGEN_ERROR);
        assertEquals(0.5, mission.getFailureProb(), MARGEN_ERROR);
        assertEquals(2, mission.getHenchmanCount());
        assertEquals(0.30, mission.getHenchmanShare(), MARGEN_ERROR);
        assertEquals(MissionStatus.FAILED, mission.getStatus());
        assertEquals(List.of(failed), mission.getAttempts());
        assertEquals(1, mission.getFailureCount());
    }

    @Test
    public void settersOnCompletedMissionPreserveData() {
        Mission mission = newFullMission(MissionStatus.AVAILABLE);
        Attempt succeeded = attempt(mission, 1, AttemptStatus.SUCCEEDED);
        mission.addAttempt(succeeded);

        assertThrows(InvalidStateException.class, () -> mission.setLoot(2000.0));
        assertThrows(InvalidStateException.class, () -> mission.setFailureProb(0.5));
        assertThrows(InvalidStateException.class,
                () -> mission.setRequiredRoles(Map.of(Role.DRIVER, 2)));

        assertEquals("Callo_perico_qlq", mission.getName());
        assertEquals(1000.0, mission.getLoot(), MARGEN_ERROR);
        assertEquals(0.25, mission.getFailureProb(), MARGEN_ERROR);
        assertEquals(minimunValidRoles(), mission.getRequiredRoles());
        assertEquals(MissionStatus.COMPLETED, mission.getStatus());
        assertEquals(List.of(succeeded), mission.getAttempts());
    }

    // metodos para valores compartidos y evitar repetir cosas

    private Map<Role, Integer> minimunValidRoles() {
        Map<Role, Integer> roles = new HashMap<>();
        roles.put(Role.DRIVER, 1);
        return roles;
    }

    private Mission newFullMission(MissionStatus status) {
        return new Mission("Callo_perico_qlq", 1000.0, 0.25, minimunValidRoles(), status);
    }

    private Mission prerequisite(MissionStatus status) {
        Mission prerequisite = mock(Mission.class);
        when(prerequisite.getStatus()).thenReturn(status);
        return prerequisite;
    }

    private Attempt attempt(Mission mission, int number, AttemptStatus status) {
        Attempt attempt = mock(Attempt.class);
        when(attempt.getMission()).thenReturn(mission);
        when(attempt.getAttemptNumber()).thenReturn(number);
        when(attempt.getStatus()).thenReturn(status);
        return attempt;
    }

    private List<Map<Role, Integer>> invalidRoleTemplates() {
        Map<Role, Integer> nullRole = new HashMap<>(minimunValidRoles());
        nullRole.put(null, 1);
        Map<Role, Integer> nullAmount = new HashMap<>(minimunValidRoles());
        nullAmount.put(Role.HACKER, null);

        return List.of(
                Map.of(),
                Map.of(Role.HACKER, 1),
                Map.of(Role.DRIVER, 0),
                Map.of(Role.DRIVER, -1),
                Map.of(Role.DRIVER, 1, Role.HACKER, -1),
                nullRole,
                nullAmount,
                Map.of(Role.DRIVER, 1, Role.GUNNER, 3, Role.NEGOTIATOR, 1)
        );
    }

    private void assertEmptyAvailableMission(Mission mission) {
        assertEquals(MissionStatus.AVAILABLE, mission.getStatus());
        assertFalse(mission.isArchived());
        assertEquals(0, mission.getNumAttempts());
        assertEquals(0, mission.getFailureCount());
        assertTrue(mission.getAttempts().isEmpty());
    }
}
