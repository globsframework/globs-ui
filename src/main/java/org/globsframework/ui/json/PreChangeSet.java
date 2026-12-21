package org.globsframework.ui.json;

import org.globsframework.json.GlobAccessor;

import org.globsframework.ui.model.ChangeSet;

public interface PreChangeSet {
    ChangeSet resolve(GlobAccessor globAccessor);
}
