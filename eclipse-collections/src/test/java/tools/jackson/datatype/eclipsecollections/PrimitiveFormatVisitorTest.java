package tools.jackson.datatype.eclipsecollections;

import org.junit.jupiter.api.Test;

import org.eclipse.collections.api.list.primitive.MutableBooleanList;
import org.eclipse.collections.api.list.primitive.MutableCharList;
import org.eclipse.collections.api.list.primitive.MutableIntList;
import org.eclipse.collections.api.map.primitive.MutableIntIntMap;
import org.eclipse.collections.api.set.primitive.MutableDoubleSet;

import tools.jackson.databind.JavaType;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.jsonFormatVisitors.*;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Primitive containers need to tell format visitors (used for schema generation) their shape
public class PrimitiveFormatVisitorTest
{
    private final ObjectMapper MAPPER = JsonMapper.builder()
            .addModule(new EclipseCollectionsModule())
            .build();

    @Test
    public void primitiveContainers()
    {
        assertEquals("array integer", _describe(MutableIntList.class));
        assertEquals("array number", _describe(MutableDoubleSet.class));
        assertEquals("array boolean", _describe(MutableBooleanList.class));
        assertEquals("array string", _describe(MutableCharList.class));
        assertEquals("map", _describe(MutableIntIntMap.class));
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
