package edu.upc.prop.cluster43_2.domain.algorithms;

import edu.upc.prop.cluster43_2.domain.model.*;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
/**
 * @author Ángel Espinosa Corrales
 *
 * */
public class AutoAssignerTest {

    private static Mission mission(String name, double loot, double k, EnumMap<Role,Integer> roleAndQty) {

        return new Mission(name, loot, k, roleAndQty, MissionStatus.AVAILABLE);
    }

    private static Henchman henchman(String name, Role specialty) {
        return new Henchman(name, specialty);
    }

    private static EnumMap<Role, LinkedList<Henchman>> pool(List<Henchman> henchmanList) {
        EnumMap<Role, LinkedList<Henchman>> map = new EnumMap<>(Role.class);
        for (Role r : Role.values()) map.put(r, new LinkedList<>());
        for (Henchman h : henchmanList) {
            map.get(h.getSpecialty()).addLast(h);
        }
        return map;
    }

    private static Set<String> participantNames(Attempt a) {
        Set<String> names = new HashSet<>();
        for (Henchman h : a.getParticipants()) names.add(h.getName());
        return names;
    }

    private static class FixedCriterion implements PriorityCriterion {

        @Override
        public double priority(Mission m) {
            return m.getName().charAt(0);
        }

        @Override
        public int compare(Mission a, Mission b) {
            return a.getName().compareTo(b.getName());
        }
    }

    @Test
    public void checkEmptyParametersReturnNothing() {
        AutoAssigner a = new AutoAssigner(new ArrayList<>(), 0, pool(new ArrayList<>()));
        assertTrue(a.getAutoAttempts().isEmpty());
        assertTrue(a.getUnstaffed().isEmpty());
        assertTrue(a.getAssignedHenchman().isEmpty());
    }

    @Test
    public void checkEmptyParametersWithCriterionReturnNothing() {
        AutoAssigner a = new AutoAssigner(new ArrayList<>(), 0, pool(new ArrayList<>()), new FixedCriterion());
        assertTrue(a.getAutoAttempts().isEmpty());
        assertTrue(a.getUnstaffed().isEmpty());
    }

    @Test
    public void checkWithoutHenchmanStaysUnstaffed() {
        EnumMap<Role,Integer> map = new EnumMap<>(Role.class);
        map.put(Role.DRIVER,1);
        Mission m = mission("M1", 100, 0.1, map);
        AutoAssigner a = new AutoAssigner(List.of(m), 0, pool(new ArrayList<>()));
        assertTrue(a.getAutoAttempts().isEmpty());
        assertEquals(1, a.getUnstaffed().size());
    }

    @Test
    public void checkWithCriterionWithoutHenchmanStaysUnstaffed() {
        EnumMap<Role,Integer> map = new EnumMap<>(Role.class);
        map.put(Role.DRIVER,1);
        Mission m = mission("M1", 100, 0.1, map);
        AutoAssigner a = new AutoAssigner(List.of(m), 0, pool(new ArrayList<>()),new FixedCriterion());
        assertTrue(a.getAutoAttempts().isEmpty());
        assertEquals(1, a.getUnstaffed().size());
    }

    @Test
    public void checkNotEnoughHenchmanStaysUnstaffed() {
        EnumMap<Role,Integer> map = new EnumMap<>(Role.class);
        map.put(Role.DRIVER,2);
        Mission m = mission("M1", 100, 0.1, map);
        Henchman h = henchman("H1", Role.DRIVER);
        AutoAssigner a = new AutoAssigner(List.of(m), 1, pool(List.of(h)));
        assertTrue(a.getAutoAttempts().isEmpty());
        assertEquals(1, a.getUnstaffed().size());
        assertTrue(a.getAssignedHenchman().isEmpty());
    }


    @Test
    public void checkOneExpertAssigns() {
        EnumMap<Role,Integer> map = new EnumMap<>(Role.class);
        map.put(Role.DRIVER,1);
        Mission m = mission("M1", 100, 0.1, map);
        Henchman h = henchman("H1", Role.DRIVER);
        AutoAssigner a = new AutoAssigner(List.of(m), 1, pool(List.of(h)));
        assertEquals(1, a.getAutoAttempts().size());
        Attempt att = a.getAutoAttempts().getFirst();
        assertEquals("M1", att.getMission().getName());
        assertEquals(Set.of("H1"), participantNames(att));
        assertTrue(a.getUnstaffed().isEmpty());
        assertEquals(1, a.getAssignedHenchman().size());
    }

    @Test
    public void checkOneExpertWithCriterionAssigns() {
        EnumMap<Role,Integer> map = new EnumMap<>(Role.class);
        map.put(Role.DRIVER,1);
        Mission m = mission("M1", 100, 0.1, map);
        Henchman h = henchman("H1", Role.DRIVER);
        AutoAssigner a = new AutoAssigner(List.of(m), 1, pool(List.of(h)),new FixedCriterion());
        assertEquals(1, a.getAutoAttempts().size());
        Attempt att = a.getAutoAttempts().getFirst();
        assertEquals("M1", att.getMission().getName());
        assertEquals(Set.of("H1"), participantNames(att));
        assertTrue(a.getUnstaffed().isEmpty());
        assertEquals(1, a.getAssignedHenchman().size());
    }

    @Test
    public void checkNoExpertAssignsSubstitute() {
        EnumMap<Role,Integer> map = new EnumMap<>(Role.class);
        map.put(Role.DRIVER,1);
        Mission m = mission("M1", 100, 0.1, map);
        Henchman h = henchman("H1", Role.HACKER);
        AutoAssigner a = new AutoAssigner(List.of(m), 1, pool(List.of(h)));

        assertEquals(1, a.getAutoAttempts().size());
        assertEquals(Set.of("H1"), participantNames(a.getAutoAttempts().getFirst()));
        assertTrue(a.getUnstaffed().isEmpty());
    }

    @Test
    public void checkMultipleRolesGetsAssigned() {
        EnumMap<Role,Integer> map = new EnumMap<>(Role.class);
        map.put(Role.DRIVER,1);
        map.put(Role.HACKER,1);
        Mission m = mission("M1", 100, 0.1, map);
        Henchman h1 = henchman("H1", Role.HACKER);
        Henchman h2 = henchman("H2", Role.DRIVER);
        AutoAssigner a = new AutoAssigner(List.of(m), 2, pool(List.of(h1,h2)));

        assertEquals(1, a.getAutoAttempts().size());
        assertEquals(Set.of("H1", "H2"), participantNames(a.getAutoAttempts().getFirst()));
    }

    @Test
    public void checkNoHenchmanAssignedToDiffTeams() {
        EnumMap<Role,Integer> map = new EnumMap<>(Role.class);
        map.put(Role.DRIVER,1);

        List<Mission> ms = List.of(
                mission("M1", 100, 0.1, map),
                mission("M2", 200, 0.1, map),
                mission("M3", 300, 0.1, map));
        Henchman h1 = henchman("H1", Role.DRIVER);
        Henchman h2 = henchman("H2", Role.DRIVER);
        AutoAssigner a = new AutoAssigner(ms, 2,pool(List.of(h1,h2)));

        Set<String> seen = new HashSet<>();
        for (Attempt att : a.getAutoAttempts()) {
            for (String n : participantNames(att)) {
                assertTrue("Secuaz repetido: " + n, seen.add(n));
            }
        }
        assertEquals(2, a.getAutoAttempts().size());
        assertEquals(1, a.getUnstaffed().size());
    }

    @Test
    public void checkAttemptsAssignedPlusUnstaffedEqualsOriginalMissions() {
        EnumMap<Role,Integer> map = new EnumMap<>(Role.class);
        map.put(Role.DRIVER,1);
        List<Mission> ms = List.of(
                mission("M1", 100, 0.1, map),
                mission("M2", 200, 0.1, map),
                mission("M3", 300, 0.1, map));
        AutoAssigner a = new AutoAssigner(ms, 2,pool(List.of(
                henchman("H1", Role.DRIVER),
                henchman("H2", Role.DRIVER)))
                ,new FixedCriterion());

        assertEquals(ms.size(), a.getAutoAttempts().size() + a.getUnstaffed().size());
    }

    @Test
    public void checkGeneratedAttemptsAreValid() {
        EnumMap<Role,Integer> map = new EnumMap<>(Role.class);
        map.put(Role.DRIVER,1);
        EnumMap<Role,Integer> map2 = new EnumMap<>(Role.class);
        map2.put(Role.DRIVER,1);
        map2.put(Role.HACKER,1);
        List<Mission> ms = List.of(
                mission("M1", 100, 0.1, map),
                mission("M2", 200, 0.1, map2));
        AutoAssigner a = new AutoAssigner(ms, 3, pool(List.of(
                henchman("H1", Role.HACKER),
                henchman("H2", Role.DRIVER),
                henchman("H3", Role.DRIVER))));

        for (Attempt att : a.getAutoAttempts()) {
            assertTrue("Intento invalido: " + att.getMission().getName(), att.isValid());
        }
    }

    @Test
    public void checkAssignedParticipantsEqualsAssignedHenchman() {
        EnumMap<Role,Integer> map = new EnumMap<>(Role.class);
        map.put(Role.DRIVER,1);
        List<Mission> ms = List.of(
                mission("M1", 100, 0.1, map),
                mission("M2", 200, 0.1, map));
        AutoAssigner a = new AutoAssigner(ms, 2, pool(List.of(
                henchman("H1", Role.HACKER), henchman("H2", Role.DRIVER))));

        int totalParticipants = 0;
        for (Attempt att : a.getAutoAttempts()) totalParticipants += att.getParticipants().size();
        assertEquals(totalParticipants, a.getAssignedHenchman().size());
    }

    @Test
    public void checkSameInputSameResults() {
        EnumMap<Role,Integer> map = new EnumMap<>(Role.class);
        map.put(Role.DRIVER,1);
        List<Mission> ms = List.of(
                mission("M1", 100, 0.1, map),
                mission("M2", 200, 0.1, map));
        Henchman h = henchman("H1", Role.DRIVER);

        AutoAssigner a1 = new AutoAssigner(ms, 1, pool(List.of(h)));
        AutoAssigner a2 = new AutoAssigner(ms, 1, pool(List.of(h)));

        assertEquals(a1.getAutoAttempts().getFirst().getMission().getName(),
                a2.getAutoAttempts().getFirst().getMission().getName());
    }

    @Test
    public void checkNotEnoughHenchmanPrioritizesCorrectly() {
        EnumMap<Role,Integer> map = new EnumMap<>(Role.class);
        map.put(Role.DRIVER,1);
        Mission m1 = mission("A", 100, 0.1, map);
        Mission m2 = mission("B", 100, 0.1, map);
        AutoAssigner a = new AutoAssigner(List.of(m1, m2), 1,
                pool(List.of(henchman("H1", Role.DRIVER))),
                new FixedCriterion());

        assertEquals(1, a.getAutoAttempts().size());
        assertEquals("B", a.getAutoAttempts().getFirst().getMission().getName());
        assertEquals(1, a.getUnstaffed().size());
        assertEquals("A", a.getUnstaffed().getFirst().getName());
    }

    @Test
    public void checkNotEnoughHenchmanPrioritizesCorrectlyLoot() {
        EnumMap<Role,Integer> map = new EnumMap<>(Role.class);
        map.put(Role.DRIVER,1);
        Mission m1 = mission("M1", 100, 0.1, map);
        Mission m2 = mission("M2", 900, 0.1, map);
        AutoAssigner a = new AutoAssigner(List.of(m1, m2), 1,
                pool(List.of(henchman("H1", Role.DRIVER))), new LootCriterion());

        assertEquals("M2", a.getAutoAttempts().getFirst().getMission().getName());
    }

    @Test
    public void checkDefaultAlgorithmsPrioritizesExpectedValue() {
        EnumMap<Role,Integer> map = new EnumMap<>(Role.class);
        map.put(Role.DRIVER,1);
        Mission m1 = mission("M1", 100, 0.1, map);
        Mission m2 = mission("M2", 900, 0.1, map);
        // Valor esperado = loot * (1 - probFallo); se calcula igual que el algoritmo.
        double vm1 = m1.getLoot() * (1 - m1.getFailureProb());
        double vm2 = m2.getLoot() * (1 - m2.getFailureProb());
        String expected = vm2 >= vm1 ? "M2" : "M1";

        AutoAssigner a = new AutoAssigner(List.of(m1, m2), 1,
                pool(List.of(henchman("H1", Role.DRIVER))));

        assertEquals(expected, a.getAutoAttempts().getFirst().getMission().getName());
    }
}