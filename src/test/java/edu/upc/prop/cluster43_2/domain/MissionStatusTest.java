package edu.upc.prop.cluster43_2.domain;

import edu.upc.prop.cluster43_2.domain.exceptions.InvalidDataException;
import edu.upc.prop.cluster43_2.domain.model.MissionStatus;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class MissionStatusTest {

    @Test
    public void testCorrectParse() {
        assertEquals(MissionStatus.BLOCKED, MissionStatus.parse("BLOCKED"));
        assertEquals(MissionStatus.BLOCKED, MissionStatus.parse("blocked"));
        assertEquals(MissionStatus.BLOCKED, MissionStatus.parse("BlOcKeD"));
        assertEquals(MissionStatus.BLOCKED, MissionStatus.parse("   BlOcKeD       "));

        assertEquals(MissionStatus.AVAILABLE, MissionStatus.parse("AVAILABLE"));
        assertEquals(MissionStatus.AVAILABLE, MissionStatus.parse("available"));
        assertEquals(MissionStatus.AVAILABLE, MissionStatus.parse("AvAiLaBlE"));
        assertEquals(MissionStatus.AVAILABLE, MissionStatus.parse("             AvAiLaBlE"));

        assertEquals(MissionStatus.COMPLETED, MissionStatus.parse("COMPLETED"));
        assertEquals(MissionStatus.COMPLETED, MissionStatus.parse("completed"));
        assertEquals(MissionStatus.COMPLETED, MissionStatus.parse("CoMpLeTeD"));
        assertEquals(MissionStatus.COMPLETED, MissionStatus.parse(" CoMpLeTeD "));

        assertEquals(MissionStatus.FAILED, MissionStatus.parse("FAILED"));
        assertEquals(MissionStatus.FAILED, MissionStatus.parse("failed"));
        assertEquals(MissionStatus.FAILED, MissionStatus.parse("FaIlEd"));
        assertEquals(MissionStatus.FAILED, MissionStatus.parse("  FaIlEd "));
    }

    @Test
    public void testIncorrectInputParse() {
        assertThrows(InvalidDataException.class, () -> MissionStatus.parse("MMH"));
        assertThrows(InvalidDataException.class, () -> MissionStatus.parse("xd"));
    }

    @Test
    public void testIncorrectNullParse() {
        assertThrows(NullPointerException.class, () -> MissionStatus.parse(null));
    }
}
