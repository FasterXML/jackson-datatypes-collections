package tools.jackson.datatype.guava;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonIncludeProperties;
import com.google.common.collect.*;

import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;

// As with `java.util` maps, per-property ignorals apply to map keys when reading
public class MapIgnorePropertiesTest
{
    static class Wrapper {
        @JsonIgnoreProperties("a")
        public ImmutableMap<String, Integer> ignoring;

        @JsonIncludeProperties("b")
        public ImmutableSortedMap<String, Integer> including;

        @JsonIgnoreProperties("a")
        public Multimap<String, Integer> multi;

        @JsonIgnoreProperties("a")
        @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
        public ImmutableListMultimap<String, Integer> single;
    }

    private final ObjectMapper MAPPER = JsonMapper.builder()
            .addModule(new GuavaModule())
            .build();

    @Test
    public void ignoredAndIncludedKeys() throws Exception
    {
        Wrapper w = MAPPER.readValue("{"
                + "\"ignoring\":{\"a\":1,\"b\":2},"
                + "\"including\":{\"a\":1,\"b\":2},"
                + "\"multi\":{\"a\":[1],\"b\":[2]},"
                + "\"single\":{\"a\":[1,3],\"b\":2}}",
                Wrapper.class);
        assertEquals(ImmutableMap.of("b", 2), w.ignoring);
        assertEquals(ImmutableMap.of("b", 2), w.including);
        assertEquals(ImmutableSetMultimap.of("b", 2).entries().size(), w.multi.size());
        assertEquals(ImmutableListMultimap.of("b", 2), w.single);
    }
}
