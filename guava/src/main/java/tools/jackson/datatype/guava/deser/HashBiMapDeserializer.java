package tools.jackson.datatype.guava.deser;

import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;

import tools.jackson.databind.*;
import tools.jackson.databind.deser.NullValueProvider;
import tools.jackson.databind.jsontype.TypeDeserializer;
import tools.jackson.databind.util.AccessPattern;
import tools.jackson.databind.util.ClassUtil;

import com.google.common.collect.HashBiMap;

/**
 * Deserializer for {@link HashBiMap}, also used for properties declared as
 * {@link com.google.common.collect.BiMap}.
 *
 * @since 3.4
 */
public class HashBiMapDeserializer
    extends GuavaMapDeserializer<HashBiMap<Object, Object>>
{
    public HashBiMapDeserializer(JavaType type, KeyDeserializer keyDeser,
            ValueDeserializer<?> valueDeser, TypeDeserializer valueTypeDeser,
            NullValueProvider nuller)
    {
        super(type, keyDeser, valueDeser, valueTypeDeser, nuller);
    }

    @Override
    public GuavaMapDeserializer<HashBiMap<Object, Object>> withResolved(KeyDeserializer keyDeser,
            ValueDeserializer<?> valueDeser, TypeDeserializer valueTypeDeser,
            NullValueProvider nuller)
    {
        return new HashBiMapDeserializer(_containerType, keyDeser, valueDeser,
                valueTypeDeser, nuller);
    }

    @Override
    public AccessPattern getEmptyAccessPattern() {
        // mutable, so need a new instance every time
        return AccessPattern.DYNAMIC;
    }

    @Override
    public Object getEmptyValue(DeserializationContext ctxt) {
        return HashBiMap.create();
    }

    @Override
    protected HashBiMap<Object, Object> _deserializeEntries(JsonParser p,
            DeserializationContext ctxt)
        throws JacksonException
    {
        final HashBiMap<Object, Object> map = HashBiMap.create();
        for (; p.currentToken() == JsonToken.PROPERTY_NAME; p.nextToken()) {
            String fieldName = p.currentName();
            Object key = (_keyDeserializer == null) ? fieldName
                    : _keyDeserializer.deserializeKey(fieldName, ctxt);
            JsonToken t = p.nextToken();
            Object value;
            if (t == JsonToken.VALUE_NULL) {
                if (_skipNullValues) {
                    continue;
                }
                value = _nullProvider.getNullValue(ctxt);
            } else if (_valueTypeDeserializer == null) {
                value = _valueDeserializer.deserialize(p, ctxt);
            } else {
                value = _valueDeserializer.deserializeWithType(p, ctxt, _valueTypeDeserializer);
            }
            try {
                map.put(key, value);
            } catch (IllegalArgumentException e) {
                // a value must not be bound to more than one key
                return ctxt.reportInputMismatch(this,
                        "Failed to add entry to %s: %s",
                        ClassUtil.getTypeDescription(_containerType), e.getMessage());
            }
        }
        return map;
    }
}
