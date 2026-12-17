package main;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class GameSaveTest {
	@TempDir
	Path temporaryDirectory;

	@Test
	void saveAndLoadPreservesTheGameStateAndRoomReferences() throws Exception {
		DesertIsland island = new DesertIsland();
		Player player = new Player("Test player", 100, 10);
		player.movePlayer(island.getStartRoom());
		player.removeHealth(25);
		player.getInventory().addItem(new Item("Stone", 1, true), 2);
		Path saveFile = temporaryDirectory.resolve("save/game.dat");

		GameSave.save(saveFile, island, player);
		GameSave.State loaded = GameSave.load(saveFile);

		assertEquals("Test player", loaded.player().getIdCharacter());
		assertEquals(75, loaded.player().getHealth());
		assertEquals(2, loaded.player().getInventory()
				.getQuantity(loaded.player().getInventory().getItemById("Stone")));
		assertTrue(loaded.island().containsRoom(loaded.player().getLocation()));
		assertEquals("Beach", loaded.player().getLocation().getIdRoom());
	}

	@Test
	void loadReportsCorruptSaveFiles() throws IOException {
		Path saveFile = temporaryDirectory.resolve("corrupt.dat");
		Files.writeString(saveFile, "not a save file");

		assertThrows(IOException.class, () -> GameSave.load(saveFile));
	}
}
