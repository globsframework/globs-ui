package org.globsframework.ui.model.utils;

import org.globsframework.core.model.utils.GlobUtils;

import org.globsframework.core.metamodel.fields.DoubleField;
import org.globsframework.core.metamodel.fields.Field;
import org.globsframework.core.metamodel.links.Link;
import org.globsframework.core.model.FieldValue;
import org.globsframework.core.model.Glob;
import org.globsframework.ui.model.GlobRepository;
import org.globsframework.core.model.Key;

import java.util.*;

/**
 * Helpers that read or update a repository (moved from {@link GlobUtils}, which works on Globs only).
 */
public class GlobRepositoryUtils {

    private GlobRepositoryUtils() {
    }

    public static void setValue(Glob glob, Double value, GlobRepository repository, DoubleField... fields) {
        repository.startChangeSet();
        try {
            for (DoubleField field : fields) {
                repository.update(glob.getKey(), field, value);
            }
        } finally {
            repository.completeChangeSet();
        }
    }

    public static void add(Glob glob, DoubleField field, double value, GlobRepository repository) {
        Key key = glob.getKey();
        add(key, glob, field, value, repository);
    }

    public static void add(Key key, Glob glob, DoubleField field, double value, GlobRepository repository) {
        Double currentValue = glob.get(field);
        if (currentValue == null) {
            repository.update(key, field, value);
            return;
        }
        if (value != 0) {
            double newValue = currentValue + value;
            repository.update(key, field, newValue);
        }
    }

    public static List<Glob> getUniqueTargets(Collection<Glob> from, Link link, GlobRepository repository) {
        List<Glob> result = new ArrayList<>();
        Set<Glob> added = new HashSet<>();
        for (Glob glob : from) {
            Glob target = repository.findLinkTarget(glob, link);
            if (target != null && added.add(target)) {
                result.add(target);
            }
        }
        return result;
    }

    public static void updateIfExists(GlobRepository repository, Key key, Field field, Object value) {
        final Glob glob = repository.find(key);
        if (glob != null) {
            repository.update(key, field, value);
        }
    }

    public static void copy(GlobRepository repository, Glob from, Glob to, Field... fields) {
        FieldValue fieldValues[] = new FieldValue[fields.length];
        for (int i = 0; i < fields.length; i++) {
            Field field = fields[i];
            fieldValues[i] = new FieldValue(field, from.getValue(field));
        }
        repository.update(to.getKey(), fieldValues);
    }

    public static List<Glob> getAll(Set<Key> keys, GlobRepository repository) {
        List<Glob> result = new ArrayList<>();
        for (Key key : keys) {
            result.add(repository.get(key));
        }
        return result;
    }
}
