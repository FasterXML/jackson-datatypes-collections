package tools.jackson.datatype.fastutil;

import org.junit.jupiter.api.Test;

import it.unimi.dsi.fastutil.booleans.BooleanList;
import it.unimi.dsi.fastutil.chars.CharList;
import it.unimi.dsi.fastutil.doubles.DoubleSet;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.IntList;

import tools.jackson.databind.JavaType;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.jsonFormatVisitors.*;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Primitive containers need to tell format visitors (used for schema generation) their shape
public class PrimitiveFormatVisitorTest
{
    private final ObjectMapper MAPPER = JsonMapper.builder()
            .addModule(new FastutilModule())
            .build();

    @Test
    public void primitiveContainers()
    {
        assertEquals("array integer", _describe(IntList.class));
        assertEquals("array number", _describe(DoubleSet.class));
        assertEquals("array boolean", _describe(BooleanList.class));
        assertEquals("array string", _describe(CharList.class));
        assertEquals("map", _describe(Int2IntMap.class));
    }

    private String _describe(Class<?> type)
    {
        final StringBuilder sb = new StringBuilder();
        MAPPER.acceptJsonFormatVisitor(type, new JsonFormatVisitorWrapper.Base() {
            @Override
            public JsonArrayFormatVisitor expectArrayFormat(JavaType t) {
                sb.append("array");
                return new JsonArrayFormatVisitor.Base(getContext()) {
                    @Override
                    public void itemsFormat(JsonFormatTypes format) {
                        sb.append(' ').append(format.value());
                    }
                };
            }

            @Override
            public JsonMapFormatVisitor expectMapFormat(JavaType t) {
                sb.append("map");
                return null;
            }
        });
        return sb.toString();
    }
}
