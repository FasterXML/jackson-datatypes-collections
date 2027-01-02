package tools.jackson.datatype.guava;

import org.junit.jupiter.api.Test;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.google.common.collect.ImmutableMap;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.exc.MismatchedInputException;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class HashBiMapTest
{
    static class Wrapper {
        public BiMap<Integer, String> values;
    }

    private final ObjectMapper MAPPER = JsonMapper.builder()
            .addModule(new GuavaModule())
            .build();

    @Test
    public void biMapAndHashBiMap() throws Exception
    {
        Wrapper w = MAPPER.readValue("{\"values\":{\"1\":\"a\",\"2\":null}}", Wrapper.class);
        assertEquals(HashBiMap.class, w.values.getClass());
        assertEquals(2, w.values.size());
        assertEquals(1, w.values.inverse().get("a"));

        HashBiMap<String, Integer> map = MAPPER.readValue("{\"x\":1}",
                new TypeReference<HashBiMap<String, Integer>>() { });
        assertEquals(ImmutableMap.of("x", 1), map);
        assertEquals("{\"x\":1}", MAPPER.writeValueAsString(map));
    }

    @Test
    public void duplicateValue() throws Exception
    {
        MismatchedInputException e = assertThrows(MismatchedInputException.class,
                () -> MAPPER.readValue("{\"a\":1,\"b\":1}",
                        new TypeReference<BiMap<String, Integer>>() { }));
        assertTrue(e.getMessage().contains("value already present"), e.getMessage());
    }
}
