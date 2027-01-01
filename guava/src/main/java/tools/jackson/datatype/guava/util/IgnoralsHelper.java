package tools.jackson.datatype.guava.util;

import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonIncludeProperties;

import tools.jackson.databind.*;
import tools.jackson.databind.introspect.AnnotatedMember;
import tools.jackson.databind.util.IgnorePropertiesUtil;

/**
 * Finds keys to skip for map-like properties, using the same rules
 * as for {@code java.util} maps.
 *
 * @since 3.4
 */
public final class IgnoralsHelper
{
    private IgnoralsHelper() { }

    /**
     * @return Checker for {@code @JsonIgnoreProperties} and {@code @JsonIncludeProperties}
     *    of the property; {@code null} if none
     */
    public static IgnorePropertiesUtil.Checker findInclusionChecker(DeserializationContext ctxt,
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
}
