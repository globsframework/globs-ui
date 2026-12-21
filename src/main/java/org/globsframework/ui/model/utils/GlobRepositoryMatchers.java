package org.globsframework.ui.model.utils;

import org.globsframework.core.model.utils.GlobMatchers;

import org.globsframework.core.metamodel.fields.Field;
import org.globsframework.core.metamodel.links.Link;
import org.globsframework.core.model.Glob;
import org.globsframework.ui.model.GlobRepository;

import java.util.function.Predicate;

/**
 * Matchers that follow links through a repository (moved from {@link GlobMatchers}, which works on Globs only).
 */
public class GlobRepositoryMatchers {

    private GlobRepositoryMatchers() {
    }

    public static Predicate<Glob> linkTargetFieldEquals(final Link link, final Field targetField,
                                                        final Object targetFieldValue, GlobRepository repository) {
        return new Predicate<Glob>() {
            public boolean test(Glob item) {
                final Glob target = repository.findLinkTarget(item, link);
                if (target == null) {
                    return false;
                }
                Object value = target.getValue(targetField);
                return value != null ? value.equals(targetFieldValue) : targetFieldValue == null;
            }

            public String toString() {
                return link + " is linked to glob with " + targetField.getFullName() + " = " + targetFieldValue;
            }
        };
    }

    public static Predicate<Glob> linkedTo(final Link link, final Predicate<Glob> linkedObjectMatcher, GlobRepository repository) {
        return new Predicate<Glob>() {
            public boolean test(Glob item) {
                Glob target = repository.findLinkTarget(item, link);
                return (target != null) && linkedObjectMatcher.test(target);
            }

            public String toString() {
                return link + " is linked to matcher " + linkedObjectMatcher;
            }
        };
    }
}
