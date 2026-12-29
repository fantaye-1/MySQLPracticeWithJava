package practiceOne;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class MySQLPracticeOneTest {

    @Test
    void parsesActorIdAfterFilmsFlag() {
        assertEquals(1, MySQLPracticeOne.parseActorId(new String[] {"--films", "1"}));
        assertEquals(42, MySQLPracticeOne.parseActorId(new String[] {"--films", " 42 "}));
    }

    @Test
    void rejectsMissingExtraOrInvalidActorId() {
        assertNull(MySQLPracticeOne.parseActorId(new String[] {"--films"}));
        assertNull(MySQLPracticeOne.parseActorId(new String[] {"--films", "1", "2"}));
        assertNull(MySQLPracticeOne.parseActorId(new String[] {"--films", "abc"}));
        assertNull(MySQLPracticeOne.parseActorId(new String[] {"--films", "0"}));
        assertNull(MySQLPracticeOne.parseActorId(new String[] {"--films", "-3"}));
    }
}
