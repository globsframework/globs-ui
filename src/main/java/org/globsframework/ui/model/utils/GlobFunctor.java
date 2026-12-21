package org.globsframework.ui.model.utils;

import org.globsframework.core.model.Glob;
import org.globsframework.ui.model.GlobRepository;

public interface GlobFunctor {
    void run(Glob glob, GlobRepository repository) throws Exception;
}
