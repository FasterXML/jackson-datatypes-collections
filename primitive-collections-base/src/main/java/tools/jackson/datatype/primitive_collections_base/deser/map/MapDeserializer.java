package tools.jackson.datatype.primitive_collections_base.deser.map;

import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonIncludeProperties;

import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;

import tools.jackson.databind.*;
import tools.jackson.databind.introspect.AnnotatedMember;
import tools.jackson.databind.jsontype.TypeDeserializer;
import tools.jackson.databind.util.IgnorePropertiesUtil;

/**
 * @author yawkat
 */
public class MapDeserializer<T, I, K extends KeyHandler<K>, V extends ValueHandler<V>>
        extends ValueDeserializer<T>
{
    public static <T, I, K extends KeyHandler<K>, V extends ValueHandler<V>> MapDeserializer<T, I, K, V> create(
            JavaType keyType, JavaType valueType, TypeHandlerPair<I, K, V> typeHandlerPair,
            Function<I, T> finish) {
        K keyHandler = typeHandlerPair.keyHandler(keyType);
        V valueHandler = typeHandlerPair.valueHandler(valueType);
        return new MapDeserializer<>(keyHandler, valueHandler, typeHandlerPair, finish);
    }

    /**
     * Variant of {@link #create(JavaType, JavaType, TypeHandlerPair, Function)} that
     * specifies type of maps produced, and where finishing function has access
     * to the context, for reporting problems with content.
     *
     * @since 3.3
     */
    public static <T, I, K extends KeyHandler<K>, V extends ValueHandler<V>> MapDeserializer<T, I, K, V> create(
            Class<?> handledType, JavaType keyType, JavaType valueType, TypeHandlerPair<I, K, V> typeHandlerPair,
            BiFunction<DeserializationContext, I, T> finish) {
        K keyHandler = typeHandlerPair.keyHandler(keyType);
        V valueHandler = typeHandlerPair.valueHandler(valueType);
        return new MapDeserializer<>(handledType, keyHandler, valueHandler, typeHandlerPair, finish);
    }

    // null if not known
    private final Class<?> _handledType;

    /**
     * @since 3.3 (private before)
     */
    protected final K _keyHandler;

    /**
     * @since 3.3 (private before)
     */
    protected final V _valueHandler;

    /**
     * @since 3.3 (private before)
     */
    protected final TypeHandlerPair<I, K, V> _typeHandlerPair;

    // null if this is the identity function
    private final BiFunction<DeserializationContext, I, T> _finish;

    /**
     * Keys to skip, as specified by {@code @JsonIgnoreProperties} or
     * {@code @JsonIncludeProperties} of the property; {@code null} if none.
     * Only assigned while contextualizing.
     *
     * @since 3.4
     */
    protected IgnorePropertiesUtil.Checker _inclusionChecker;

    public MapDeserializer(K keyHandler, V valueHandler,
            TypeHandlerPair<I, K, V> typeHandlerPair, Function<I, T> finish) {
        this(null, keyHandler, valueHandler, typeHandlerPair,
                (finish == null) ? null : (ctxt, intermediate) -> finish.apply(intermediate));
    }

    /**
     * @since 3.3
     */
    public MapDeserializer(Class<?> handledType, K keyHandler, V valueHandler,
            TypeHandlerPair<I, K, V> typeHandlerPair, BiFunction<DeserializationContext, I, T> finish) {
        _handledType = handledType;
        _keyHandler = keyHandler;
        _valueHandler = valueHandler;
        _typeHandlerPair = typeHandlerPair;
        _finish = finish;
    }

    protected MapDeserializer<T, ?, ?, ?> withResolved(K keyHandler, V valueHandler) {
        return new MapDeserializer<>(_handledType, keyHandler, valueHandler, _typeHandlerPair, _finish);
    }

    @Override
    public Class<?> handledType() {
        return _handledType;
    }

    protected I createIntermediate() {
        return _typeHandlerPair.createEmpty();
    }

    /**
     * Variant of {@link #createIntermediate()} that has access to the context, for
     * reporting problems with creating the map: by default simply calls
     * {@link #createIntermediate()}.
     *
     * @since 3.3
     */
    protected I createIntermediate(DeserializationContext ctxt) throws JacksonException {
        return createIntermediate();
    }

    /**
     * @since 3.3 (private before)
     */
    protected void deserializeEntry(
            I target,
            DeserializationContext ctx,
            String key,
            JsonParser valueParser)
        throws JacksonException
    {
        _typeHandlerPair.add(target, _keyHandler, _valueHandler, ctx, key, valueParser);
    }

    /**
     * @deprecated Since 3.3 use {@link #finish(DeserializationContext, Object)}
     */
    @Deprecated
    protected T finish(I intermediate) {
        return finish(null, intermediate);
    }

    /**
     * @since 3.3
     */
    @SuppressWarnings("unchecked")
    protected T finish(DeserializationContext ctxt, I intermediate) {
        return _finish == null ? (T) intermediate : _finish.apply(ctxt, intermediate);
    }

    @Override
    public ValueDeserializer<?> createContextual(DeserializationContext ctxt, BeanProperty property)
    {
        K kc = _keyHandler.createContextualKey(ctxt, property);
        V vc = _valueHandler.createContextualValue(ctxt, property);
        IgnorePropertiesUtil.Checker checker = _findInclusionChecker(ctxt, property);
        //noinspection ObjectEquality
        if (kc == _keyHandler && vc == _valueHandler
                && checker == null && _inclusionChecker == null) {
            return this;
        }
        MapDeserializer<T, ?, ?, ?> deser = withResolved(kc, vc);
        deser._inclusionChecker = checker;
        return deser;
    }

    // Same rules as for `java.util` maps
    private IgnorePropertiesUtil.Checker _findInclusionChecker(DeserializationContext ctxt,
            BeanProperty property)
    {
        final AnnotatedMember member = (property == null) ? null : property.getMember();
        if (member == null) {
            return null;
        }
        final AnnotationIntrospector intr = ctxt.getAnnotationIntrospector();
        final DeserializationConfig config = ctxt.getConfig();
        Set<String> ignored = null;
        JsonIgnoreProperties.Value ignorals = intr.findPropertyIgnoralByName(config, member);
        if (ignorals != null) {
            ignored = IgnorePropertiesUtil.combineNamesToIgnore(ignored,
                    ignorals.findIgnoredForDeserialization());
        }
        Set<String> included = null;
        JsonIncludeProperties.Value inclusions = intr.findPropertyInclusionByName(config, member);
        if (inclusions != null) {
            included = IgnorePropertiesUtil.combineNamesToInclude(included, inclusions.getIncluded());
        }
        return IgnorePropertiesUtil.buildCheckerIfNeeded(ignored, included);
    }

    @Override
    public Object deserializeWithType(
            JsonParser p, DeserializationContext ctxt,
            TypeDeserializer typeDeserializer)
        throws JacksonException
    {
        // note: call "...FromObject" because expected output structure
        // for value is JSON Object (regardless of contortions used for type id)
        return typeDeserializer.deserializeTypedFromObject(p, ctxt);
    }

    @SuppressWarnings("unchecked")
    @Override
    public T deserialize(JsonParser p, DeserializationContext ctxt)
        throws JacksonException
    {
        // Ok: must point to START_OBJECT or PROPERTY_NAME
        JsonToken t = p.currentToken();
        if (t == JsonToken.START_OBJECT) { // If START_OBJECT, move to next; may also be END_OBJECT
            t = p.nextToken();
        }
        if (t != JsonToken.PROPERTY_NAME && t != JsonToken.END_OBJECT) {
            // !!! 16-Sep-2019, tatu: Should use full generic type, for error message,
            //   but would require more refactoring (to extend `StdDeserializer` f.ex)
            return (T) ctxt.handleUnexpectedToken(ctxt.constructType(handledType()), p);
        }

        I map = createIntermediate(ctxt);
        deserializeEntries(p, ctxt, map);
        return finish(ctxt, map);
    }

    /**
     * Reads entries of a JSON Object into given map, starting from the first
     * {@code PROPERTY_NAME} (or {@code END_OBJECT} for empty Objects): may also be
     * used to populate an existing map (like when merging).
     *
     * @since 3.3
     */
    protected void deserializeEntries(JsonParser p, DeserializationContext ctxt, I target)
        throws JacksonException
    {
        for (; p.currentToken() == JsonToken.PROPERTY_NAME; p.nextToken()) {
            // Must point to field name now
            String fieldName = p.currentName();
            p.nextToken();
            if (_inclusionChecker != null && _inclusionChecker.shouldIgnore(fieldName)) {
                p.skipChildren();
                continue;
            }
            deserializeEntry(target, ctxt, fieldName, p);
        }
    }
}

