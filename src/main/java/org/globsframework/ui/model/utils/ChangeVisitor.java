package org.globsframework.ui.model.utils;

import org.globsframework.ui.model.ChangeSetVisitor;

public interface ChangeVisitor extends ChangeSetVisitor {
    void complete();
}
