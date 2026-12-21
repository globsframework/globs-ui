package org.globsframework.ui.model.indexing;

import org.globsframework.core.metamodel.fields.Field;
import org.globsframework.core.model.Glob;
import org.globsframework.ui.model.GlobRepository;
import org.globsframework.ui.model.utils.GlobFunctor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class NullIndex implements GlobRepository.MultiFieldIndexed {
    public static GlobRepository.MultiFieldIndexed INSTANCE = new NullIndex();

    public List<Glob> getGlobs() {
        return Collections.emptyList();
    }

    public List<Glob> findByIndex(Object value) {
        return new ArrayList<>();
    }

    public GlobRepository.MultiFieldIndexed findByIndex(Field field, Object value) {
        return this;
    }

    public void saveApply(GlobFunctor functor, GlobRepository repository) {
    }
}
