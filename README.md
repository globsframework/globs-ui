# globs-ui

The in-memory repository of Globs and the code built on it, moved out of the Globs core
(`org.globsframework:globs`), which now holds only the metamodel and the data.

| Part | Packages / classes | Came from |
|---|---|---|
| Repository | `ui.model.GlobRepository`, `ReadOnlyGlobRepository`, `GlobRepositoryBuilder`, `ui.model.repository` | globs |
| Change sets | `ui.model.ChangeSet`, `ChangeSetListener`, `ChangeSetVisitor`, `ui.model.delta`, change set utilities of `ui.model.utils` | globs |
| In-memory indexes | `ui.model.indexing`, built from the `DbIndex` annotations of each type (index model: globs-sql, `org.globsframework.sql.index`) | globs |
| Repository helpers | `GlobRepositoryMatchers`, `GlobRepositoryUtils`, `GlobRepositoryPrinter`, `GlobFunctor(s)`, `GlobLinkComparator` | globs (`GlobMatchers`, `GlobUtils`, `GlobPrinter`) |
| Value normalization | `FieldValueNormalizer` (rounds `DoublePrecision` doubles on create/update), replaces `Field.normalize` | globs |
| XML | `XmlGlobParser`, `XmlGlobWriter`, `XmlChangeSetParser`, `XmlChangeSetWriter`, `XmlChangeSetVisitor` | globs-xml |
| JSON | `ChangeSetGson` and the `ChangeSet` / `PreChangeSet` adapters | globs-gson |
| SQL | `SqlGlobRepositoryBuilder`, `InDbChangeSetVisitor` | globs-sql |

Every package is under `org.globsframework.ui`: `org.globsframework.core.model…` became `org.globsframework.ui.model…`, and the XML, JSON and SQL parts are in `org.globsframework.ui.xml`, `.json` and `.sql`. globs-xml and globs-gson are optional dependencies: a consumer of the repository alone does not get them.
globs-sql is a regular dependency, because the in-memory indexes are declared with its `DbIndex` annotation
(`typeBuilder.addAnnotation(DbIndex.unique("byName", NAME))`) and `findByIndex` takes its `Index` objects. Examples: `doc/cookbook.md`, executed by the tests.

```bash
mvn -o install        # needs globs, globs-xml, globs-gson and globs-sql installed in ~/.m2
```
