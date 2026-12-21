package org.globsframework.ui.model;

import org.globsframework.core.metamodel.GlobModel;
import org.globsframework.core.metamodel.GlobModelBuilder;
import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.annotations.NamingField;
import org.globsframework.core.metamodel.fields.DoubleField;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.fields.StringField;
import org.globsframework.sql.annotations.DbIndex;
import org.globsframework.sql.index.MultiFieldNotUniqueIndex;
import org.globsframework.sql.index.MultiFieldUniqueIndex;
import org.globsframework.sql.index.NotUniqueIndex;
import org.globsframework.sql.index.UniqueIndex;

/**
 * Was in core's test-jar; indexes left core for globs-sql, so the type is declared here with DbIndex.
 * It has its own {@link #MODEL}: adding it to a model built over core's DummyModel would create a second
 * link model, in which DummyObject's links (registered once) are missing.
 */
public class DummyObjectIndex {
    public static final GlobType TYPE;

    public static final IntegerField ID;
    public static final DoubleField VALUE;
    public static final IntegerField VALUE_1;
    public static final IntegerField VALUE_2;
    public static final IntegerField DATE;
    public static final StringField NAME;
    public static final StringField UNIQUE_NAME;

    public static final MultiFieldNotUniqueIndex VALUES_INDEX;
    public static final MultiFieldUniqueIndex VALUES_AND_NAME_INDEX;
    public static final UniqueIndex UNIQUE_NAME_INDEX;
    public static final NotUniqueIndex DATE_INDEX;

    public static final GlobModel MODEL;

    static {
        GlobTypeBuilder typeBuilder = GlobTypeBuilderFactory.create("dummyObjectIndex");
        ID = typeBuilder.declareIntegerField("id", KeyField.ZERO);
        VALUE = typeBuilder.declareDoubleField("value");
        VALUE_1 = typeBuilder.declareIntegerField("value1");
        VALUE_2 = typeBuilder.declareIntegerField("value2");
        DATE = typeBuilder.declareIntegerField("date");
        NAME = typeBuilder.declareStringField("name", NamingField.UNIQUE_GLOB);
        UNIQUE_NAME = typeBuilder.declareStringField("uniqueName", NamingField.UNIQUE_GLOB);
        typeBuilder.addAnnotation(DbIndex.notUnique("VALUES_INDEX", VALUE_1, VALUE_2));
        typeBuilder.addAnnotation(DbIndex.unique("VALUES_AND_NAME_INDEX", VALUE_1, VALUE_2, NAME));
        typeBuilder.addAnnotation(DbIndex.unique("UNIQUE_NAME_INDEX", UNIQUE_NAME));
        typeBuilder.addAnnotation(DbIndex.notUnique("DATE_INDEX", DATE));
        TYPE = typeBuilder.build();

        VALUES_INDEX = (MultiFieldNotUniqueIndex) DbIndex.findIndex(TYPE, "VALUES_INDEX");
        VALUES_AND_NAME_INDEX = (MultiFieldUniqueIndex) DbIndex.findIndex(TYPE, "VALUES_AND_NAME_INDEX");
        UNIQUE_NAME_INDEX = (UniqueIndex) DbIndex.findIndex(TYPE, "UNIQUE_NAME_INDEX");
        DATE_INDEX = (NotUniqueIndex) DbIndex.findIndex(TYPE, "DATE_INDEX");
        MODEL = GlobModelBuilder.create(TYPE).get();
    }
}
