package main;
import java.io.Serializable;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
//import java.util.Iterator;
public class Inventory implements Serializable {
	private static final long serialVersionUID = 2205838059572575340L;
	private HashMap<Item,Integer> backpack;
	private int weight;
	private final static int MAX_WEIGHT=20;							//costante per memorizzare la capienza massima dell'inventario
	
	public Inventory() {											//costruttore
		weight = 0;
		backpack = new LinkedHashMap<Item,Integer>();
	}

	public Map<Item, Integer> getBackpack() {
        return Collections.unmodifiableMap(backpack);
    }
	
	public boolean findItem(Item i) {		//ritorna true se un Item i è contenuto nell'inventario
		if(backpack.containsKey(i)){
			return true;
		}
		return false;
	}
	
	public Item getItemById(String id) {					//ritorna un Item dato il suo id (Stringa) come parametro
        for (Item item : backpack.keySet()) {
            if (item.getidItem().equalsIgnoreCase(id)) {
                return item;
            }
        }
        return null; 
    }
	
	public boolean removeItem(Item i, int q) {
		if (i == null || q <= 0) {
			return false;
		}
		int currentQuantity = backpack.getOrDefault(i, 0);
		if (currentQuantity < q) {
			return false;
		}
		if (currentQuantity == q) {
			backpack.remove(i);
		} else {
			backpack.put(i, currentQuantity - q);
		}
		weight -= q * i.getWeight();
		return true;
	}
	public boolean addItem(Item i, int q) {
		if (i == null || q <= 0 || !i.isPickable() || i.getWeight() <= 0) {
			return false;
		}
		long addedWeight = (long) i.getWeight() * q;
		if (addedWeight > MAX_WEIGHT - weight) {
			return false;
		}
		backpack.put(i, backpack.getOrDefault(i, 0) + q);
		weight += (int) addedWeight;
		return true;
	}
	public void showInventory() {								//visualizza tutto l'inventario	(item con relativa quantità)	
		if(backpack.isEmpty()) {
			System.out.println("The inventory is empty");
		}
		else {
			for (Item key : backpack.keySet()) {
				int value = backpack.get(key);
				System.out.println(key.getidItem() + ": " + value);
			}
		}
		System.out.println("PESO INVENTARIO: " + weight + "/"+MAX_WEIGHT);
	}
	public boolean isFull(int x){			//controlla se con un peso x aggiunto, l'inventario è pieno o no
		return x < 0 || weight + (long) x > MAX_WEIGHT;

	}
	public int getWeight(){
		return weight;
	}
	public int getQuantity(Item x){				//restituisce la quantità presente nell'inventario di un dato item
		return backpack.getOrDefault(x, 0);
	}

}
