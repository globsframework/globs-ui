package org.globsframework.ui.model.indexing.builders;

import org.globsframework.core.metamodel.fields.Field;
import org.globsframework.ui.model.indexing.indices.UpdatableMultiFieldIndex;

public interface MultiFieldIndexBuilder {
    UpdatableMultiFieldIndex create();

    MultiFieldIndexBuilder getSubBuilder();

    void setChild(MultiFieldIndexBuilder indexBuilder);

    Field getField();
}
