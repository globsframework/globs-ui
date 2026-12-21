package org.globsframework.ui.model.utils;

import org.globsframework.core.metamodel.GlobType;
import org.globsframework.ui.model.ChangeSetListener;
import org.globsframework.ui.model.GlobRepository;

import java.util.Set;

public abstract class DefaultChangeSetListener implements ChangeSetListener {
    public void globsReset(GlobRepository repository, Set<GlobType> changedTypes) {
    }
}
