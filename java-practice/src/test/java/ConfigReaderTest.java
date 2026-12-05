import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class ConfigReaderTest {

    @Test
    void acceptValidConfig()
            throws MissingConfigKeyException, InvalidConfigValueException {

        ConfigReader reader = new ConfigReader();

        Map<String, String> valid = Map.of(
            "database.url", "postgres://localhost:5432/mydb",
            "server.port", "8080"
        );

        Config c = reader.readConfig(valid);

        assertEquals(8080, c.getPort());
        assertEquals("postgres://localhost:5432/mydb", c.getUrl());
    }

    @Test
    void rejectMissingPort() {
        ConfigReader reader = new ConfigReader();

        Map<String, String> missingKey = Map.of(
            "database.url", "postgres://localhost:5432/mydb"
        );

        MissingConfigKeyException e = assertThrows(
            MissingConfigKeyException.class,
            () -> reader.readConfig(missingKey)
        );

        assertEquals("server.port", e.getKey());
    }

    @Test
    void rejectNonNumericPort() {
        ConfigReader reader = new ConfigReader();

        Map<String, String> invalidValue = Map.of(
            "database.url", "postgres://localhost:5432/mydb",
            "server.port", "abc"
        );

        InvalidConfigValueException e = assertThrows(
            InvalidConfigValueException.class,
            () -> reader.readConfig(invalidValue)
        );

        assertEquals("server.port", e.getKey());
}

    @Test
    void rejectOutOfRangePort() {
        ConfigReader reader = new ConfigReader();

        Map<String, String> invalidValue = Map.of(
            "database.url", "postgres://localhost:5432/mydb",
            "server.port", "70000"
        );
        InvalidConfigValueException e = assertThrows(
            InvalidConfigValueException.class,
            () -> reader.readConfig(invalidValue)
        );
        assertEquals("server.port",e.getKey());
    }



}
