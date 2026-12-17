package main;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

import org.junit.jupiter.api.Test;

class GameCommandTest {
	@Test
	void splitsCommandsOnOneOrMoreWhitespaceCharacters() {
		assertArrayEquals(new String[] {"pickup", "Old", "Sailor", "2"},
				Game.splitCommand("  pickup   Old Sailor  2 "));
	}

	@Test
	void preservesEmptyInputAsAnInvalidCommandToken() {
		assertArrayEquals(new String[] {""}, Game.splitCommand("  \t "));
	}
}
