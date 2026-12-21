package org.globsframework.ui.model.format;

import org.globsframework.core.model.format.GlobPrinter;

import org.globsframework.core.metamodel.GlobType;
import org.globsframework.ui.model.GlobRepository;

/**
 * Prints the content of a repository with {@link GlobPrinter}: a table for each type of the repository.
 */
public class GlobRepositoryPrinter {

    private GlobRepositoryPrinter() {
    }

    public static GlobPrinter init(GlobRepository repository) {
        return GlobPrinter.init(repository.getTypes(), repository.getAll());
    }

    public static void print(GlobRepository repository, GlobType... types) {
        init(repository).showOnly(types).run();
    }
}
