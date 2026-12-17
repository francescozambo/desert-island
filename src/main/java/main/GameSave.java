package main;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Objects;

public final class GameSave {
	public record State(DesertIsland island, Player player) {
		public State {
			Objects.requireNonNull(island, "island");
			Objects.requireNonNull(player, "player");
		}
	}

	private GameSave() {
	}

	public static void save(Path path, DesertIsland island, Player player) throws IOException {
		Objects.requireNonNull(path, "path");
		Objects.requireNonNull(island, "island");
		Objects.requireNonNull(player, "player");

		Path absolutePath = path.toAbsolutePath();
		Path parent = absolutePath.getParent();
		Files.createDirectories(parent);
		Path temporaryFile = Files.createTempFile(parent,
				"save-" + absolutePath.getFileName().toString(), ".tmp");
		try {
			try (FileOutputStream file = new FileOutputStream(temporaryFile.toFile());
				 ObjectOutputStream output = new ObjectOutputStream(file)) {
				output.writeObject(island);
				output.writeObject(player);
			}
			try {
				Files.move(temporaryFile, absolutePath, StandardCopyOption.ATOMIC_MOVE,
						StandardCopyOption.REPLACE_EXISTING);
			} catch (AtomicMoveNotSupportedException e) {
				Files.move(temporaryFile, absolutePath, StandardCopyOption.REPLACE_EXISTING);
			}
		} finally {
			Files.deleteIfExists(temporaryFile);
		}
	}

	public static State load(Path path) throws IOException, ClassNotFoundException {
		Objects.requireNonNull(path, "path");
		try (FileInputStream file = new FileInputStream(path.toFile());
			 ObjectInputStream input = new ObjectInputStream(file)) {
			Object loadedIsland = input.readObject();
			Object loadedPlayer = input.readObject();
			if (!(loadedIsland instanceof DesertIsland island)
					|| !(loadedPlayer instanceof Player player)
					|| player.getLocation() == null
					|| !island.containsRoom(player.getLocation())) {
				throw new InvalidObjectException("Save file does not contain a valid game state.");
			}
			return new State(island, player);
		}
	}
}
