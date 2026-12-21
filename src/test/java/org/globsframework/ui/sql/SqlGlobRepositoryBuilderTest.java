package org.globsframework.ui.sql;

import org.globsframework.core.metamodel.GlobModel;
import org.globsframework.ui.model.GlobRepository;
import org.globsframework.core.xml.XmlGlobStreamReader;
import org.globsframework.sql.constraints.Constraints;
import org.globsframework.sql.drivers.jdbc.DbServicesTestCase;
import org.globsframework.sql.model.DummyObject;
import org.globsframework.sql.model.DummyObject2;
import org.globsframework.ui.sql.model.GlobChecker;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class SqlGlobRepositoryBuilderTest extends DbServicesTestCase {

    // DbServicesTestCase (globs-sql tests) is a JUnit 4 base class: JUnit 5 runs its setUp/tearDown from here.
    @BeforeEach
    public void setUp() throws Exception {
        super.setUp();
    }

    @AfterEach
    public void tearDown() throws Exception {
        super.tearDown();
    }

    @Test
    public void testNominal() throws Exception {
        populate(sqlConnection, XmlGlobStreamReader.parse(
                "<dummyObject id='1' name='name' value='1.1' present='true'/>" +
                        "<dummyObject id='4' name='word' value='3.3' present='false'/>", directory.get(GlobModel.class)));
        populate(sqlConnection, XmlGlobStreamReader.parse(
                "<dummyObject2 id='3' label='label'/>" +
                        "<dummyObject2 id='4' label='label'/>", directory.get(GlobModel.class)));


        SqlGlobRepositoryBuilder repositoryBuilder = SqlGlobRepositoryBuilder.init(sqlService);
        repositoryBuilder.add(Constraints.equal(DummyObject.NAME, "name"),
                DummyObject.VALUE, DummyObject.DATE);
        repositoryBuilder.add(Constraints.and(Constraints.equal(DummyObject2.LABEL, "label"),
                        Constraints.greaterThan(DummyObject2.ID, 3L)),
                DummyObject2.ID, DummyObject2.LABEL);
        GlobRepository repository = repositoryBuilder.getGlobRepository();

        GlobChecker checker = new GlobChecker(globModel);
        checker.assertEquals(repository, "<dummyObject2 id='4' label='label'/>" +
                "<dummyObject id='1' value='1.1'/>");

    }
}
