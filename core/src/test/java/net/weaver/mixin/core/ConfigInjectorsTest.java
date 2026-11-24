package net.weaver.mixin.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

/**
 * {@code injectors} in a mixin config: the old parser read a literal key
 * {@code "injectors.defaultRequire"} that never exists, so the setting was never seen, and the
 * handler audit assumed 1 where Mixin's default is 0.
 */
class ConfigInjectorsTest {

    private static JsonObject injectors(String json) {
        return JsonParser.parseString(json).getAsJsonObject();
    }

    @Test
    void defaultRequireIsReadFromTheInjectorsObject() throws Exception {
        assertEquals(1, ConfigParser.readDefaultRequire(injectors("{\"defaultRequire\": 1}")));
        assertEquals(0, ConfigParser.readDefaultRequire(injectors("{\"defaultRequire\": 0}")));
        assertEquals(3, ConfigParser.readDefaultRequire(injectors("{\"defaultRequire\": 3.0}")));
        assertNull(ConfigParser.readDefaultRequire(injectors("{\"defaultGroup\": \"x\"}")));
    }

    @Test
    void malformedDefaultRequireIsRejectedWithAReason() {
        for (String bad : new String[] {"\"1\"", "-1", "1.5", "true", "[1]", "99999999999"}) {
            ConfigParser.Rejected rejected = assertThrows(ConfigParser.Rejected.class,
                    () -> ConfigParser.readDefaultRequire(injectors("{\"defaultRequire\": " + bad + "}")),
                    bad);
            assertEquals("json", rejected.code(), bad);
        }
    }

    @Test
    void shippedDefaultRequireFollowsMixinsDefault() {
        assertEquals(0, MixinEngine.shippedDefaultRequire(null));
        assertEquals(0, MixinEngine.shippedDefaultRequire(bytes("{\"mixins\": [\"A\"]}")));
        assertEquals(1, MixinEngine.shippedDefaultRequire(
                bytes("{\"injectors\": {\"defaultRequire\": 1}, \"mixins\": [\"A\"]}")));
        assertEquals(0, MixinEngine.shippedDefaultRequire(
                bytes("{\"injectors\": {\"defaultRequire\": 0}}")));
        // The same key outside "injectors" is not the setting.
        assertEquals(0, MixinEngine.shippedDefaultRequire(
                bytes("{\"notes\": {\"defaultRequire\": 5}, \"mixins\": [\"A\"]}")));
        assertEquals(0, MixinEngine.shippedDefaultRequire(bytes("not json")));
    }

    private static byte[] bytes(String text) {
        return text.getBytes(StandardCharsets.UTF_8);
    }
}
