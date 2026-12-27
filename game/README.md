# Steelfront game

The source of `steelfront.jar`, the only game file that comes from our server.

- [`src/main/java`](src/main/java): the code. Server-only methods are empty, exactly as in the download.
- [`src/main/resources`](src/main/resources): item data, recipes, sounds, block pictures and text.
- [`EMPTIED.txt`](EMPTIED.txt): every method that is empty because it only runs on the server.
- [`CONTENTS.txt`](CONTENTS.txt): every file in the jar with its SHA-256.

## Compare it with the download

You need Java 17.

```powershell
.\gradlew compare "-Pjar=$env:APPDATA\.steelfront\mods\steelfront.jar"
```

It compiles this folder and compares every class with the jar. You should see 0 classes that don't match. A few are listed as differing only by removed server code: a small emptied block, or a table left over from code that was removed.

This doesn't build a playable game, because the models and the server code aren't here.
