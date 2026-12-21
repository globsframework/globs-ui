package org.globsframework.ui.doc;

import org.globsframework.ui.model.*;

import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.annotations.Comment;
import org.globsframework.core.metamodel.annotations.EnumAnnotation;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.fields.*;
import org.globsframework.core.model.*;
import org.globsframework.core.utils.exceptions.InvalidParameter;
import org.globsframework.core.utils.exceptions.ItemAlreadyExists;
import org.globsframework.core.utils.exceptions.ItemNotFound;
import org.junit.jupiter.api.Test;

import java.util.*;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

/**
 * Executes the snippets and claims of {@code doc/cookbook.md} (globs-ui: the in-memory repository). When one of them changes, change the
 * other.
 */
public class CookbookTest {

    public static class Address {
        public static final GlobType TYPE;
        public static final StringField CITY;

        static {
            GlobTypeBuilder builder = GlobTypeBuilderFactory.create("Address");
            CITY = builder.declareStringField("city");
            TYPE = builder.build();
        }
    }

    public static class Person {
        public static final GlobType TYPE;
        public static final IntegerField ID;
        public static final StringField NAME;
        public static final DateField BIRTH_DATE;
        public static final StringArrayField TAGS;
        public static final GlobField<?> ADDRESS;
        public static final GlobArrayField<?> PREVIOUS;

        static {
            GlobTypeBuilder builder = GlobTypeBuilderFactory.create("Person");
            ID = builder.declareIntegerField("id", KeyField.ZERO);
            NAME = builder.declareStringField("name");
            BIRTH_DATE = builder.declareDateField("birthDate");
            TAGS = builder.declareStringArrayField("tags");
            ADDRESS = builder.declareGlobField("address", () -> Address.TYPE);
            PREVIOUS = builder.declareGlobArrayField("previous", () -> Address.TYPE);
            TYPE = builder.build();
        }
    }

    public static class Circle {
        public static final GlobType TYPE;
        public static final DoubleField RADIUS;

        static {
            GlobTypeBuilder builder = GlobTypeBuilderFactory.create("Circle");
            RADIUS = builder.declareDoubleField("radius");
            TYPE = builder.build();
        }
    }

    public static class Rect {
        public static final GlobType TYPE;
        public static final DoubleField WIDTH;

        static {
            GlobTypeBuilder builder = GlobTypeBuilderFactory.create("Rect");
            WIDTH = builder.declareDoubleField("width");
            TYPE = builder.build();
        }
    }

    public static class Drawing {
        public static final GlobType TYPE;
        public static final GlobUnionField MAIN;
        public static final GlobArrayUnionField SHAPES;

        static {
            GlobTypeBuilder builder = GlobTypeBuilderFactory.create("Drawing");
            List<Supplier<GlobType>> kinds = List.of(() -> Circle.TYPE, () -> Rect.TYPE);
            MAIN = builder.declareGlobUnionField("main", kinds);
            SHAPES = builder.declareGlobUnionArrayField("shapes", kinds);
            TYPE = builder.build();
        }
    }

    public static class Sensitive {
        public static final GlobType TYPE;
        public static final org.globsframework.core.model.Key UNIQUE_KEY;
        public static final Glob UNIQUE_GLOB;

        static {
            TYPE = GlobTypeBuilderFactory.create("Sensitive").build();
            UNIQUE_KEY = KeyBuilder.newEmptyKey(TYPE);
            UNIQUE_GLOB = TYPE.instantiate();
        }
    }

    public static class Item {
        public static final GlobType TYPE;
        public static final StringField SKU;
        public static final IntegerField QTY;

        static {
            GlobTypeBuilder builder = GlobTypeBuilderFactory.create("Item");
            SKU = builder.declareStringField("sku", KeyField.ZERO);
            QTY = builder.declareIntegerField("qty");
            TYPE = builder.build();
        }
    }

    public static class TreeNode {
        public static final GlobType TYPE;
        public static final StringField LABEL;
        public static final GlobArrayField<?> CHILDREN;

        static {
            GlobTypeBuilder builder = GlobTypeBuilderFactory.create("TreeNode");
            LABEL = builder.declareStringField("label");
            CHILDREN = builder.declareGlobArrayField("children", () -> TreeNode.TYPE);
            TYPE = builder.build();
        }
    }

    /** Key fields declared out of key order. */
    public static class Stock {
        public static final GlobType TYPE;
        public static final StringField SKU;
        public static final StringField WAREHOUSE;
        public static final IntegerField QTY;

        static {
            GlobTypeBuilder builder = GlobTypeBuilderFactory.create("Stock");
            SKU = builder.declareStringField("sku", KeyField.ONE);
            WAREHOUSE = builder.declareStringField("warehouse", KeyField.ZERO);
            QTY = builder.declareIntegerField("qty");
            TYPE = builder.build();
        }
    }


    @Test
    void findByCompositeKey() {
        Key position = KeyBuilder.newKey(Stock.WAREHOUSE, "w1", Stock.SKU, "a");
        GlobRepository repo = GlobRepositoryBuilder.createEmpty();
        repo.create(Stock.TYPE, FieldValue.value(Stock.WAREHOUSE, "w1"), FieldValue.value(Stock.SKU, "a"), FieldValue.value(Stock.QTY, 3));
        assertEquals(3, repo.find(position).get(Stock.QTY));
        assertNull(repo.find(KeyBuilder.newKey(Stock.WAREHOUSE, "w2", Stock.SKU, "a")));
    }









    @Test
    void repository() {
        GlobRepository repo = GlobRepositoryBuilder.createEmpty();
        List<String> events = new ArrayList<>();
        repo.addChangeListener(new ChangeSetListener() {
            public void globsChanged(ChangeSet changeSet, GlobRepository repository) {
                events.add("c" + changeSet.getCreated(Item.TYPE).size()
                           + "u" + changeSet.getUpdated(Item.TYPE).size()
                           + "d" + changeSet.getDeleted(Item.TYPE).size()
                           + "any" + changeSet.getChanged(Item.TYPE).size());
            }

            public void globsReset(GlobRepository repository, Set<GlobType> changedTypes) {
                events.add("reset");
            }
        });

        repo.create(Item.TYPE, FieldValue.value(Item.SKU, "a"), FieldValue.value(Item.QTY, 2));
        repo.create(Item.TYPE.instantiate().set(Item.SKU, "b").set(Item.QTY, 1));
        Glob item = repo.find(KeyBuilder.newKey(Item.TYPE, "a"));
        assertEquals(2, item.get(Item.QTY));
        assertNull(repo.find(KeyBuilder.newKey(Item.TYPE, "zz")));
        assertThrows(ItemNotFound.class, () -> repo.get(KeyBuilder.newKey(Item.TYPE, "zz")));
        assertThrows(ItemAlreadyExists.class, () -> repo.create(Item.TYPE, FieldValue.value(Item.SKU, "a")));
        assertThrows(ItemNotFound.class, () -> repo.update(KeyBuilder.newKey(Item.TYPE, "zz"), Item.QTY, 1));
        assertThrows(ItemNotFound.class, () -> repo.delete(KeyBuilder.newKey(Item.TYPE, "zz")));
        repo.update(item.getKey(), Item.QTY, 5);
        repo.update(item.getKey(), new FieldValue(Item.QTY, 6));
        repo.update(item.getKey(), Item.QTY, 6);          // same value: no notification
        repo.delete(item.getKey());
        assertEquals(1, repo.getAll(Item.TYPE).size());
        assertEquals(List.of("c1u0d0any1", "c1u0d0any1", "c0u1d0any1", "c0u1d0any1", "c0u0d1any1"), events);

        events.clear();
        repo.startChangeSet();
        repo.create(Item.TYPE, FieldValue.value(Item.SKU, "c"));
        repo.create(Item.TYPE, FieldValue.value(Item.SKU, "d"));
        repo.completeChangeSet();
        assertEquals(List.of("c2u0d0any2"), events);

        events.clear();
        repo.reset(List.of(), Item.TYPE);
        assertEquals(List.of("reset"), events);
    }

    @Test
    void triggersAndIds() {
        GlobTypeBuilder builder = GlobTypeBuilderFactory.create("Auto");
        IntegerField id = builder.declareIntegerField("id", KeyField.ZERO);
        GlobType auto = builder.build();
        GlobRepository repo = GlobRepositoryBuilder.createEmpty();

        MutableGlob glob = auto.instantiate();
        repo.create(glob);
        assertNotNull(glob.get(id));

        List<Integer> seen = new ArrayList<>();
        repo.addTrigger(new ChangeSetListener() {
            public void globsChanged(ChangeSet changeSet, GlobRepository repository) {
                if (repository.find(KeyBuilder.newKey(auto, -1)) == null) {
                    repository.create(auto, FieldValue.value(id, -1));
                }
            }

            public void globsReset(GlobRepository repository, Set<GlobType> changedTypes) {
            }
        });
        repo.addChangeListener(new ChangeSetListener() {
            public void globsChanged(ChangeSet changeSet, GlobRepository repository) {
                seen.add(changeSet.getCreated(auto).size());
            }

            public void globsReset(GlobRepository repository, Set<GlobType> changedTypes) {
            }
        });
        repo.create(auto, FieldValue.value(id, 1));
        assertEquals(List.of(2), seen);
    }

}
