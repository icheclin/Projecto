package edu.upc.prop.cluster43_2.domain;

import edu.upc.prop.cluster43_2.domain.model.*;
import org.junit.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;

import static org.junit.Assert.*;
/**
 * @author Ángel Espinosa Corrales
 *
 * */
public class RoundTest {
    private static Attempt attempt(String name) {
        EnumMap<Role, Integer> roles = new EnumMap<>(Role.class);
        roles.put(Role.DRIVER, 1);
        return new Attempt(new Mission(name, 100, 0.1, roles, MissionStatus.AVAILABLE));
    }

    @Test
    public void checkPrivateVariables() {
        List<Attempt> list = new ArrayList<>(List.of(attempt("M1"), attempt("M2")));
        Round r = new Round(3, list);
        assertEquals(3, r.getNumber());
        assertEquals(2, r.getAttempts().size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void checkNullList() {
        new Round(1, null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void checkEmptyList() {
        Round r = new Round(1, new ArrayList<>());
    }

    @Test(expected = IllegalArgumentException.class)
    public void checkNullValueList() {
        List<Attempt> list = new ArrayList<>();
        list.add(attempt("M1"));
        list.add(null);
        new Round(1, list);
    }

    @Test
    public void checkTimestamp() {
        LocalDateTime before = LocalDateTime.now();
        Round r = new Round(1, List.of(attempt("M1")));
        LocalDateTime after = LocalDateTime.now();

        assertNotNull(r.getTimeStamp());
        assertFalse(r.getTimeStamp().isBefore(before));
        assertFalse(r.getTimeStamp().isAfter(after));
    }
}