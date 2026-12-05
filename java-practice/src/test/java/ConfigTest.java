import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ConfigTest {

    @Test
    void rejectNegativePort() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new Config("postgres://localhost:5432/mydb", -1)
        );
    }

    @Test
    void acceptMinimumPort() {
        Config c = new Config("postgres://localhost:5432/mydb", 1);
        assertEquals(1, c.getPort());
    }

    @Test
    void acceptMaximumPort() {
        Config c= new Config("postgres://localhost:5432/mydb", 65535);
        assertEquals(65535,c.getPort());
    }

    @Test
    void rejectPortAboveMaximum() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new Config("postgres://localhost:5432/mydb", 65536));
    }

    @Test
    void rejectZeroPort() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new Config("postgres://localhost:5432/mydb", 0));
    }

    @Test
    void rejectEmptyUrl(){
        assertThrows(IllegalArgumentException.class,
            () -> new Config("",5432)
        );
    }

    @Test
    void rejectBlankUrl()
    {
        assertThrows(IllegalArgumentException.class,
            ()-> new Config("   ",5432)
        );
    }

    @Test
    void rejectNullUrl()
    {
        assertThrows(IllegalArgumentException.class,
            ()-> new Config(null,5432)
        );
    }

    @Test
    void rejectMalformedUrl()
    {
        assertThrows(IllegalArgumentException.class,
            ()-> new Config("postgres://local host/mydb",5432)
        );
    }

    @Test
    void acceptValidUrl() {
        String url = "postgres://localhost:5432/mydb";
        Config c=new Config(url,5432);
  
        assertEquals(url,c.getUrl());
    }    

}