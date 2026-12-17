package main;
import java.io.*;
import java.util.Arrays;
import java.nio.file.Path;
import java.util.Scanner;

public class Game {
	private static final String SAVE_FILE = "file.txt";
	DesertIsland island;
	Player player;
	private final Story story;
	private final Scanner scanner;

	Game() {
		this(new Scanner(System.in));
	}

	Game(Scanner scanner) {
		this.scanner = scanner;
		this.story = new Story(scanner);
		island = new DesertIsland();
		System.out.println("What's your name?");
		String x = scanner.nextLine();
		player = new Player(x, 100, 10);
		story.beginnin(player.getIdCharacter());
		player.movePlayer(island.getStartRoom());
	}

	Game(int x) throws IOException, ClassNotFoundException {
		this(x, new Scanner(System.in));
	}

	Game(int x, Scanner scanner) throws IOException, ClassNotFoundException {
		this.scanner = scanner;
		this.story = new Story(scanner);
		loadGame();
	}

	Game(int x, int y) {
		this(x, y, new Scanner(System.in));
	}

	Game(int x, int y, Scanner scanner) {
		this.scanner = scanner;
		this.story = new Story(scanner);
		deleteFile(SAVE_FILE);
	}
	
	public void play() throws IOException, ClassNotFoundException {
        boolean playing = true;
        displayCommands();
        while (playing && scanner.hasNextLine()) {
            Room currentRoom = player.getLocation();
            System.out.println("\nYou are in " + currentRoom.getIdRoom());
            System.out.print("> ");
            String command = scanner.nextLine().trim().toLowerCase();
            String[] words = splitCommand(command);
            if(words.length==1) {
                playing =process1WordCommand(currentRoom, words);
            }
            else if(words.length==2) {
		 
                playing=process2WordCommand(currentRoom, words);	
            
            }
            else {
                playing=process3WordCommand(currentRoom, words);
            }

        if(player.allMap()==true) {
        	player.showMap();
        	System.out.print("Congratulation, you won!\n");
        	playing=false;
        }
        if(player.isAlive()==false) {
        	System.out.print("You died\n");
        	playing=false;
        }

        // Check if the player moved to a different room
        Room newRoom = player.getLocation();
        if (currentRoom != newRoom && newRoom == island.getRandomRoomLocation()) {
            System.out.println("You have moved to " + newRoom.getIdRoom());
            System.out.println("You have entered with a magical transporter.");
            currentRoom = newRoom;
        }

    }
        System.out.print("GAME OVER\n");
	}
	
	private void printStatusGame() {																		//Stampa le informazioni del giocatore
		System.out.println("Player Room: "+player.getLocation().getIdRoom());
		System.out.println("Player Health: "+player.getHealth()+"/"+player.getMaxHealth());
		System.out.println("Player Inventory: ");
		player.getInventory().showInventory();
	}
	
	private void saveGame() throws IOException {
		GameSave.save(Path.of(SAVE_FILE), island, player);
	}

	private void loadGame() throws IOException, ClassNotFoundException {
		GameSave.State state = GameSave.load(Path.of(SAVE_FILE));
		island = state.island();
		player = state.player();
	}
	
	public static void deleteFile(String filePath) {												//elimina i file del gioco
        File file = new File(filePath);
        if (file.exists()) {
            if (file.delete()) {
                System.out.println("File " +filePath+ " successfully deleted");
            } else {
                System.out.println("An error occured ");
            }
        } else {
            System.out.println(filePath+" doesn't exist");
        }
    }
	
	private static void displayCommands() {							//Stampa i comandi del gioco 
        System.out.println("Available commands:");
        System.out.println("look --> Look around the room");
        System.out.println("player --> View player status");
        System.out.println("inventory --> Show your inventory");
        System.out.println("map --> show map");
        System.out.println("move + direction (north/south/west/east) --> Move to another room in the chosen direction");
        System.out.println("back --> Go back to the last room");
        System.out.println("pickup + item name + quantity --> Pick up an item");
        System.out.println("drop + item name + quantity --> Drop an item");
        System.out.println("use + item name (food or weapon) --> use the weapon or eat 1 food");
        System.out.println("interact --> Interact with an NPC");
        System.out.println("exit --> Quit the game");
        System.out.println("save --> save the game");
        System.out.println("load --> load the last saved game");
        System.out.println("help --> show commands");
        
    }
	
	private boolean process1WordCommand(Room currentRoom,String words[]) throws IOException, ClassNotFoundException {
		switch (words[0]){
        case "look":
            currentRoom.showItems();
            System.out.println("\nNPC: "+currentRoom.getNPC().getIdCharacter());
            break;
        case "player":
        	player.printStatusPlayer();
        	break;
        case "map":
        	player.showMap();
        	break;
        case "help":
        	displayCommands();
        	break;
        case "back":
            Room lastRoom = player.getLastLocation();
            if (lastRoom != null) {
                player.movePlayer(lastRoom);
                System.out.println("You moved back to " + lastRoom.getIdRoom());
            } else {
                System.out.println("You have no previous room to go back to.");
            }
            break;
        case "interact":
            NPC npc = null;
            npc=island.getRoomNPC(player.getLocation());
            Room room = player.getLocation();
            if (npc != null) {
            	if(npc.getInteract()==false) {	//quando non si ha mai interagito prima con un npc
            		try{
                	switch(room.getIdRoom()) {
                	case "Beach": 
                		story.firtsInteractionBeach(player, npc);
                		break;
                	case "Ocean":
                        story.firstInteractionOcean(island, player, npc);
                		break;
                	case "Forest":
                		if(npc.getHide()==true)
                			story.secondInteractionForest(player, npc);
                		else
                			story.firstInteractionForest(player, npc);
                		break;
                	case "Cave":
                		story.firstInteractionCave(player, npc);
                		break;
                	default: 
                		throw new IllegalArgumentException("Unknown room");
                	}
                	}
            		catch(IllegalArgumentException e) {
            			System.err.println("ERROR");
            		}
                }
            	else {
            		if(room.getIdRoom().equalsIgnoreCase("Forest")) {
            			story.thirdInteractionForest(player, npc);
            		}
            		else if(room.getIdRoom().equalsIgnoreCase("Ocean")) {
            			//Interazione Oceano
            		}
            		else {
            		 System.out.println(npc.getIdCharacter().toUpperCase()+": I have nothing to say");
            		}
            	}
            } 
            else {
                System.out.println("No NPC here.");
            }
            break;
        case "inventory":
            player.getInventory().showInventory();
             break;
        case "exit":
            System.out.println("Thank you for playing!");
            return false;
        case "save":
        	saveGame();
        	System.out.println("GAME SAVED");
        	printStatusGame();
        	break;
		case "load":
			loadGame();
			System.out.println("GAME LOADED");
			printStatusGame();
			break;
        default:
            System.out.println("Invalid command, try again.");
            displayCommands();
    }
		return true;
	}

	private boolean process2WordCommand(Room currentRoom,String words[]) {
		switch(words[0]) {
        case "move":
        	if(words[1].equalsIgnoreCase("north")||words[1].equalsIgnoreCase("south")||words[1].equalsIgnoreCase("west")||words[1].equalsIgnoreCase("east")) {
            String direction = words[1];
            Room newRoom = currentRoom.returnRoom(direction);

            	if (newRoom != null) {
            	 NPC npc = newRoom.getNPC();
            	story.randomEvent(player, newRoom);
                player.movePlayer(newRoom);
                // System.out.println("You moved to " + newRoom.getIdRoom());
                if(newRoom.getIdRoom().equalsIgnoreCase("Forest")&&newRoom.getNPC().getHide()==true) {
                	story.secondInteractionForest( player, npc);
                }
            } 
            else {
                System.out.println("You can't go that way.");
            }
        	}	
        break;
		case "use":
			Item item = player.getInventory().getItemById(words[1]);
			if (item == null) {
				System.out.println("You don't have that item.");
			} else {
				item.useItem(player);
			}
			break;
        default:
            System.out.println("Invalid command, try again.");
            displayCommands();
    	}
		return true;
	}
	
	private boolean process3WordCommand(Room currentRoom,String words[]) {
    	try {
            switch(words[0]) {
			case "pickup":
			case "drop":
				if (words.length < 3) {
					System.out.println("Invalid command. Use: " + words[0] + " <item name> <quantity>");
					break;
				}
				int quantity = Integer.parseInt(words[words.length - 1]);
				if (quantity <= 0) {
					System.out.println("Quantity must be greater than zero.");
					break;
				}
				String itemName = joinWords(words, 1, words.length - 1);
				if (words[0].equals("pickup")) {
					pickupItem(currentRoom, itemName, quantity);
				} else {
					dropItem(currentRoom, itemName, quantity);
				}
				break;
			case "use":
				if (words.length < 2) {
					System.out.println("Invalid command. Use: use <item name>");
					break;
				}
				Item itemToUse = player.getInventory().getItemById(joinWords(words, 1, words.length));
				if (itemToUse == null) {
					System.out.println("You don't have that item.");
				} else {
					itemToUse.useItem(player);
				}
				break;
			default:
				System.out.println("Invalid command, try again.");
				displayCommands();
			}
		} catch(NumberFormatException e) {
			System.out.println("Invalid number format. Please enter a valid number.");
			displayCommands();
		}
		return true;
	}

	private void pickupItem(Room currentRoom, String itemName, int quantity) {
		Item item = currentRoom.getItemById(itemName);
		if (item == null) {
			System.out.println("Item not found in the room.");
			return;
		}
		if (currentRoom.getRoomItems().getOrDefault(item, 0) < quantity) {
			System.out.println("Not enough items in the room.");
			return;
		}
		if (!player.getInventory().addItem(item, quantity)) {
			System.out.println("The item is not pickable or exceeds the inventory capacity.");
			return;
		}
		if (!currentRoom.removeItem(item, quantity)) {
			player.getInventory().removeItem(item, quantity);
			System.out.println("Could not remove the requested items from the room.");
			return;
		}
		System.out.println("Object added in your inventory.");
	}

	private void dropItem(Room currentRoom, String itemName, int quantity) {
		Item item = player.getInventory().getItemById(itemName);
		if (item == null || player.getInventory().getQuantity(item) < quantity) {
			System.out.println("You don't have enough of that item.");
			return;
		}
		if (!player.getInventory().removeItem(item, quantity)) {
			System.out.println("Could not remove that item from your inventory.");
			return;
		}
		currentRoom.addItem(item, quantity);
		System.out.println("Object dropped in the room.");
	}

	private static String joinWords(String[] words, int start, int end) {
		return String.join(" ", Arrays.copyOfRange(words, start, end));
	}

	static String[] splitCommand(String s) {
		String trimmed = s.trim();
		return trimmed.isEmpty() ? new String[] {""} : trimmed.split("\\s+");
	}
}



