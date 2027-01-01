package tools.jackson.datatype.primitive_collections_base.ser.map;

import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.core.JsonToken;
import tools.jackson.core.type.WritableTypeId;

import tools.jackson.databind.JavaType;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.jsonFormatVisitors.JsonFormatVisitorWrapper;
import tools.jackson.databind.jsontype.TypeSerializer;
import tools.jackson.databind.ser.std.StdSerializer;

/**
 * @author yawkat
 */
public abstract class PrimitiveMapSerializer<T> extends StdSerializer<T>
{
    protected PrimitiveMapSerializer(Class<T> t) {
        super(t);
    }

    protected PrimitiveMapSerializer(JavaType type) {
        super(type);
    }

    @Override
    public void serializeWithType(T value, JsonGenerator gen, SerializationContext ctxt, TypeSerializer typeSer)
        throws JacksonException
    {
        WritableTypeId typeIdDef = typeSer.writeTypePrefix(
                gen, ctxt, typeSer.typeId(value, JsonToken.START_OBJECT));
        serializeEntries(value, gen, ctxt);
        typeSer.writeTypeSuffix(gen, ctxt, typeIdDef);
    }

    @Override
    public void serialize(T value, JsonGenerator gen, SerializationContext ctxt)
        throws JacksonException
    {
        gen.writeStartObject(value);
        serializeEntries(value, gen, ctxt);
        gen.writeEndObject();
    }

    @Override
    public void acceptJsonFormatVisitor(JsonFormatVisitorWrapper visitor, JavaType typeHint)
    {
        visitor.expectMapFormat(typeHint);
    }

    protected abstract void serializeEntries(T value, JsonGenerator gen, SerializationContext ctxt)
        throws JacksonException;
}
