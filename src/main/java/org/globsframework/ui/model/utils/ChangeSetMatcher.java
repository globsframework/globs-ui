package org.globsframework.ui.model.utils;

import org.globsframework.ui.model.ChangeSet;
import org.globsframework.ui.model.GlobRepository;

public interface ChangeSetMatcher {
    boolean matches(ChangeSet changeSet, GlobRepository repository);
}
