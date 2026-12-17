package main;
import java.util.Scanner;
import java.io.*;
public class Main {
    public static void main(String[] args) {
		try (Scanner scanner = new Scanner(System.in)) {
			System.out.println("What would you want to do? (new/continue/reset)");
			String choice = scanner.nextLine().trim();
			if (choice.equalsIgnoreCase("new")) {
				new Game(scanner).play();
			} else if (choice.equalsIgnoreCase("continue")) {
				System.out.println("WELCOME BACK");
				new Game(1, scanner).play();
			} else if (choice.equalsIgnoreCase("reset")) {
				new Game(1, 1, scanner);
			} else {
				System.out.println("Invalid choice. Choose new, continue, or reset.");
			}
		} catch (FileNotFoundException e) {
			System.out.println("Save file not found. Start a new game instead.");
		} catch (EOFException e) {
			System.out.println("Save file is incomplete or corrupted.");
		} catch (IOException e) {
			System.err.println("Could not start or save the game: " + e.getMessage());
		} catch (ClassNotFoundException e) {
			System.err.println("Save file contains an unsupported game version.");
		}
    }
}