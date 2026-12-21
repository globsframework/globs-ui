# Globs UI cookbook

globs-ui holds the in-memory repository of Globs (`GlobRepository`, change sets, in-memory indexes) and the
code built on it: XML and JSON reading/writing of change sets, `SqlGlobRepositoryBuilder`. It depends on
`org.globsframework:globs`; packages are under `org.globsframework.ui` (`org.globsframework.ui.model.GlobRepository`, `…ui.model.repository`, `…ui.model.delta`, `…ui.xml`, `…ui.json`, `…ui.sql`).

Examples are executed by `src/test/java/org/globsframework/ui/doc/CookbookTest.java`.

## In-memory repository

```java
GlobRepository repo = GlobRepositoryBuilder.createEmpty();

repo.create(Item.TYPE, FieldValue.value(Item.SKU, "a"), FieldValue.value(Item.QTY, 2));
repo.create(glob);                                     // or insert a whole Glob
Glob item = repo.find(KeyBuilder.newKey(Item.TYPE, "a"));    // null if absent; get(key) throws
repo.update(item.getKey(), Item.QTY, 5);               // one field
repo.update(item.getKey(), FieldValue.value(Item.QTY, 6));
repo.delete(item.getKey());
List<Glob> all = repo.getAll(Item.TYPE);
```

- `FieldValue` is built with `FieldValue.value(field, value)` or `new FieldValue(field, value)`; fields
  have no `value(...)`/`setValue(...)` method.
- `create` with an existing key throws `ItemAlreadyExists`; `update`/`delete` of a missing key throw
  `ItemNotFound` (check with `find` first).
- Do not modify a Glob returned by `find`: go through `update`, so that listeners are notified.

Change notification (`GlobRepository`, `GlobRepositoryBuilder`, `ChangeSet` and `ChangeSetListener` are all
in `org.globsframework.ui.model`; `Glob`, `Key` and `FieldValue` stay in `org.globsframework.core.model`):

```java
repo.addChangeListener(new ChangeSetListener() {
    public void globsChanged(ChangeSet changeSet, GlobRepository repository) {
        Set<Key> created = changeSet.getCreated(Item.TYPE);
        Set<Key> updated = changeSet.getUpdated(Item.TYPE);
        Set<Key> deleted = changeSet.getDeleted(Item.TYPE);
        Set<Key> any = changeSet.getChanged(Item.TYPE);
    }
    public void globsReset(GlobRepository repository, Set<GlobType> changedTypes) { }
});
```

- Outside a change set, **each** `create`/`update`/`delete` notifies listeners immediately, with a
  `ChangeSet` holding that one change. An `update` that does not change the value notifies nothing.
- `repo.startChangeSet(); … repo.completeChangeSet();` groups several operations into one notification
  (nesting is counted; the outermost `complete` dispatches).
- `addTrigger(listener)` runs before the change listeners and may modify the repository; the listeners
  then see the trigger's changes too.
- `reset(globs, types…)` replaces the content and calls `globsReset`, not `globsChanged`.
- `create(Glob)` with a null single integer key assigns an id (and writes it into the Glob).


## XML: the `<globs>` format

`XmlGlobParser.parse(model, repository, reader, "globs")` reads a `<globs><type field='...'/></globs>` document
into a repository; `XmlGlobWriter` writes one, and `XmlChangeSetWriter` / `XmlChangeSetParser` do the same for a
`ChangeSet` (package `org.globsframework.ui.xml`, executed by `XmlRepositoryCookbookTest`).

```java
GlobRepository repository = GlobRepositoryBuilder.init()
        .add(GlobBuilder.init(Dummy.TYPE).set(Dummy.ID, 1).set(Dummy.NAME, "foo").get())
        .get();
XmlGlobWriter.write(repository.getAll(Dummy.TYPE), repository, writer);   // <globs><dummy id="1" name="foo"/></globs>
```
