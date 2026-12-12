package edu.upc.prop.cluster43_2.domain.algorithms;

import edu.upc.prop.cluster43_2.domain.model.Mission;
import edu.upc.prop.cluster43_2.domain.model.MissionStatus;
import edu.upc.prop.cluster43_2.domain.model.Role;
import org.junit.Test;

import java.util.EnumMap;

import static org.junit.Assert.*;
/**
 * @author Ángel Espinosa Corrales
 *
 * */
public class LootCriterionTest {
    private final LootCriterion c = new LootCriterion();

    private static Mission mission(String name, double loot, double prob, int qty) {
        EnumMap<Role, Integer> roles = new EnumMap<>(Role.class);
        roles.put(Role.DRIVER, qty);
        return new Mission(name, loot, prob, roles, MissionStatus.AVAILABLE);
    }

    @Test
    public void checkPriorityEqualsLoot() {
        Mission a = mission("M1", 1000.0, 0.1, 1);
        assertEquals(1000.0, c.priority(a),0.0001);
    }
    @Test
    public void checkHigherLootIsBetter() {
        Mission a = mission("M1", 100, 0.1, 1);
        Mission b = mission("M2", 500, 0.1, 1);
        assertTrue(c.compare(b, a) > 0);
        assertTrue(c.compare(a, b) < 0);
    }

    @Test
    public void checkSameAttributesIsDraw() {
        Mission a = mission("M1", 100, 0.1, 1);
        Mission b = mission("M2", 100, 0.1, 1);
        assertEquals(0, c.compare(a, b));
    }
    @Test
    public void checkSameLootBetterSuccessRateIsBetter() {
        Mission a = mission("M1", 100, 0.1,1);
        Mission b = mission("M2", 100, 0.5,1);
        assertTrue(c.compare(b, a) < 0);
        assertTrue(c.compare(a, b) > 0);
    }

    @Test
    public void checkSameLootAndProbLessHenchmanIsBetter() {
        Mission a = mission("M1", 100, 0.1,1);
        Mission b = mission("M2", 100, 0.1,2);
        assertTrue(c.compare(b, a) < 0);
        assertTrue(c.compare(a, b) > 0);
    }
}