package org.globsframework.ui.model;

import org.globsframework.core.model.FieldsValueScanner;
import org.globsframework.core.model.FieldsValueWithPreviousScanner;
import org.globsframework.core.model.Key;

public interface ChangeSetVisitor {
    void visitCreation(Key key, FieldsValueScanner values) throws Exception;

    void visitUpdate(Key key, FieldsValueWithPreviousScanner values) throws Exception;

    void visitDeletion(Key key, FieldsValueScanner previousValues) throws Exception;
}
