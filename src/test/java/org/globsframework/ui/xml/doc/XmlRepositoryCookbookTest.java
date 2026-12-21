package org.globsframework.ui.xml.doc;

import org.globsframework.core.metamodel.GlobType;
import org.globsframework.core.metamodel.GlobTypeBuilder;
import org.globsframework.core.metamodel.GlobTypeBuilderFactory;
import org.globsframework.core.metamodel.annotations.KeyField;
import org.globsframework.core.metamodel.fields.IntegerField;
import org.globsframework.core.metamodel.fields.StringField;
import org.globsframework.ui.model.GlobRepository;
import org.globsframework.ui.model.GlobRepositoryBuilder;
import org.globsframework.core.model.utils.GlobBuilder;
import org.globsframework.ui.xml.XmlGlobWriter;
import org.junit.jupiter.api.Test;

import java.io.StringWriter;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Executes the XML snippets of {@code doc/cookbook.md} (section "XML: the {@code <globs>} format").
 */
public class XmlRepositoryCookbookTest {

    public static class Dummy {
        public static final GlobType TYPE;
        public static final IntegerField ID;
        public static final StringField NAME;

        static {
            GlobTypeBuilder builder = GlobTypeBuilderFactory.create("dummy");
            ID = builder.declareIntegerField("id", KeyField.ZERO);
            NAME = builder.declareStringField("name");
            TYPE = builder.build();
        }
    }

    @Test
    public void repositoryWriterEmitsTheGlobsFormat() throws Exception {
        GlobRepository repository = GlobRepositoryBuilder.init()
                .add(GlobBuilder.init(Dummy.TYPE).set(Dummy.ID, 1).set(Dummy.NAME, "foo").get())
                .get();
        StringWriter writer = new StringWriter();
        XmlGlobWriter.write(repository.getAll(Dummy.TYPE), repository, writer);
        String xml = writer.toString();
        assertTrue(xml.startsWith("<globs>") && xml.contains("<dummy id=\"1\" name=\"foo\"/>"), xml);
    }
}
