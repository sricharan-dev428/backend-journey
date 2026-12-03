import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ConfigTest {

    @Test
    void rejectNegativePort() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new Config("postgres://localhost:5432/mydb", -1)
        );
    }
}