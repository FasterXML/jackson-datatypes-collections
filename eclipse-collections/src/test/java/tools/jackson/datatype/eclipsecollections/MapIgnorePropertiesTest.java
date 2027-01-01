package tools.jackson.datatype.eclipsecollections;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonIncludeProperties;

import org.eclipse.collections.api.map.primitive.MutableIntIntMap;
import org.eclipse.collections.api.map.primitive.MutableObjectIntMap;

import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;

// As with `java.util` maps, per-property ignorals apply to map keys when reading
public class MapIgnorePropertiesTest
{
    static class Wrapper {
        @JsonIgnoreProperties("a")
        public MutableObjectIntMap<String> ignoring;

        @JsonIncludeProperties("2")
        public MutableIntIntMap including;
    }

    private final ObjectMapper MAPPER = JsonMapper.builder()
            .addModule(new EclipseCollectionsModule())
            .build();

    @Test
    public void ignoredAndIncludedKeys() throws Exception
    {
        Wrapper w = MAPPER.readValue(
                "{\"ignoring\":{\"a\":1,\"b\":2},\"including\":{\"1\":3,\"2\":4}}",
                Wrapper.class);
        assertEquals(1, w.ignoring.size());
        assertEquals(2, w.ignoring.get("b"));
        assertEquals(1, w.including.size());
        assertEquals(4, w.including.get(2));
    }
}
