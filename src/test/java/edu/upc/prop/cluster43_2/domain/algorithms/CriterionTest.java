package edu.upc.prop.cluster43_2.domain.algorithms;

import org.junit.Test;

import static org.junit.Assert.*;
/**
 * @author Ángel Espinosa Corrales
 *
 * */
public class CriterionTest {

    @Test
    public void checkValuesByIndex() {
        assertEquals(Criterion.LOOT, Criterion.getCriterion(0));
        assertEquals(Criterion.IMPACT, Criterion.getCriterion(1));
    }

    @Test
    public void checkNegativeIndex() {
        assertEquals(Criterion.LOOT, Criterion.getCriterion(-1));
    }

    @Test
    public void checkOutOfBoundsIndex() {
        assertEquals(Criterion.LOOT, Criterion.getCriterion(999));
    }
}
