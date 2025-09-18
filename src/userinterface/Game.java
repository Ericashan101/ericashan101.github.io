package userinterface;

import java.util.ArrayList;

public class Game {

	static ArrayList<Game> allGames = new ArrayList<Game>();

	String player;

	int time;

	public Game(String player, int time) {
		this.player = player;
		this.time = time;
	}

}