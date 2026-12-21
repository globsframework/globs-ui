package org.globsframework.ui.json;

import org.globsframework.json.GlobsGson;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.globsframework.core.metamodel.GlobTypeResolver;
import org.globsframework.ui.model.ChangeSet;

/**
 * JSON of change sets: adds the {@link ChangeSet} and {@link PreChangeSet} adapters to the Gson of globs-gson
 * ({@link GlobsGson#createBuilder(GlobTypeResolver)}), which no longer knows change sets.
 */
public class ChangeSetGson {

    private ChangeSetGson() {
    }

    public static GsonBuilder register(GsonBuilder builder, GlobTypeResolver globTypeResolver) {
        return builder
                .registerTypeHierarchyAdapter(ChangeSet.class, new ChangeSetGsonAdapter())
                .registerTypeHierarchyAdapter(PreChangeSet.class, new PreChangeSetGsonAdapter(globTypeResolver));
    }

    public static GsonBuilder createBuilder(GlobTypeResolver globTypeResolver) {
        return register(GlobsGson.createBuilder(globTypeResolver), globTypeResolver);
    }

    public static Gson create(GlobTypeResolver globTypeResolver) {
        return register(GlobsGson.createBuilder(globTypeResolver, false), globTypeResolver).create();
    }
}
