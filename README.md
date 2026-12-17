# Desert Island

Desert Island is a Java command-line adventure game built with Maven.

## Requirements

- JDK 17 or newer
- Maven 3.8 or newer

## Build and test

```sh
mvn verify
```

The test and JaCoCo coverage reports are written under `target/`.

## Run

```sh
mvn package
java -jar target/text-game-0.0.1-SNAPSHOT.jar
```

Choose `new` to start a game, `continue` to load `file.txt`, or `reset` to
delete the save file. In-game, use `save` and `load` to save or restore the
latest game state. `help` lists the available commands.

The save file is written atomically in the current working directory and keeps
the existing Java serialization format. Keep it private and do not load save
files from untrusted sources.
