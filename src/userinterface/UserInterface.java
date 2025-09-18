package userinterface;

import java.awt.Color;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import java.util.Set;

import ecs100.UI;

public class UserInterface {
	static Random random = new Random();

	public static int currentQuestionIndexStatic = 0;
	private int currentQuestionIndex = 0;

	private String playerName = "";
	private long startTime;
	private boolean gameRunning = false;

	private int[] currentChoices = new int[3];
	private int correctAnswer;

	// Button
	private int correctIndexToShowTick = -1;
	private int wrongIndexToShowCross = -1;
	private int lastClickedIndex = -1;
	private boolean lastCorrect = false;

	// Crown
	double cX = 600;// initialize crown x
	double cY = 50;
	int frogX = 450;
	int frogY = 50;
	boolean dragging = false;

	private boolean isChallengeMode = false;
	private int challengeTimeLimit = 0;

	public UserInterface() {
		UI.initialise();
		UI.addButton("Start Game", this::startGame);
		UI.addButton("Report record", this::reportRecord);
		UI.addButton("Challenge", this::startChallenge);

		UI.setWindowSize(1150, 1000);
		UI.setDivider(0.1);
		UI.setMouseListener(this::handleMouse);

//		UI.addButton("Test Crown", this::dragCrown);
	}

	public void dragCrown() {
		UI.setMouseMotionListener(this::doMouse);
		UI.drawImage("crown.png", cX, cY);
		drawFrog(frogX, frogY);
		drawRainbow(620, 135);
		UI.setColor(Color.black);
		UI.drawString("← Drag crown to the frog's head", 650, 80);
		gameRunning = true;
	}

	// for drag the crown
	public void doMouse(String action, double x, double y) {
		if (!dragging && action.equals("pressed")) {
			if (x >= cX && x <= cX + 100 && y >= cY && y <= cY + 100) {
				dragging = true;
				this.cX = x;
				this.cY = y;
			}
		} else if (dragging && action.equals("dragged")) {
			this.cX = x;
			this.cY = y;
			UI.clearGraphics();

			drawCurrentState();

			UI.drawImage("crown.png", x, y);
			drawFrog(frogX, frogY);

		} else if (dragging && action.equals("released")) {
			dragging = false;

			if (x >= (frogX - 10) && x <= frogX + 50 && y >= frogY - 50 && y <= frogY) {
				cX = frogX - 20; // Crown 40*40
				cY = frogY - 20;
				UI.drawImage("frogWithCrown.png", 100, 100);

				UI.setFontSize(100);
				UI.setColor(Color.red);
				UI.drawString("Congratulations!", 100, 100);
			} else {
				cX = x;
				cY = y;
				UI.println("Closer to the frog.");
			}
			drawFrog(frogX, frogY);
		}
	}

	public void startGame() {
		isChallengeMode = false; // Close last challenge
		gameRunning = false;

		this.playerName = UI.askString("Enter your name:");
		Problem.problems.clear();
		LilyPad.lilypads.clear();
		generateProblems();
		generateLilyPads();
		this.currentQuestionIndex = 0;
		UserInterface.currentQuestionIndexStatic = 0;
		drawCurrentState();

		this.startTime = System.currentTimeMillis();
		gameRunning = true;

		this.startTime = System.currentTimeMillis();
		this.gameRunning = true;

		// Close mouse, do not impact on the new game
		UI.setMouseMotionListener(null);
		UI.setMouseListener(this::handleMouse);
		dragging = false;

		askNextQuestion();
	}

	public void handleMouse(String action, double x, double y) {
		if (!gameRunning || !action.equals("released")) {
			return;
		}
		// copy paste the buttons' positions
		int startX = 400;
		int startY = 700;
		int buttonWidth = 100;
		int buttonHeight = 40;
		int gap = 120;

		// generate the buttons' area
		for (int i = 0; i < 3; i++) {
			int bx = startX + i * gap; // to get 3 buttons'starX
			int by = startY;
			// if the user click on the button area, check if the answer is correct
			if (x >= bx && x <= bx + buttonWidth && y >= by && y <= by + buttonHeight) {
				handleChoice(currentChoices[i]);
				break;
			}
		}
	}

	public void handleChoice(int userAnswer) {
		// check the answer is true or false;
		Problem currentProblem = Problem.problems.get(currentQuestionIndex);
		lastCorrect = currentProblem.checkAnswer(userAnswer);

		// find which button user click;
		for (int i = 0; i < 3; i++) {
			if (currentChoices[i] == userAnswer) {
				lastClickedIndex = i;
				break;
			}
		}

		// find the Index number;
		if (lastCorrect) { // find the right index number
			correctIndexToShowTick = lastClickedIndex;
			wrongIndexToShowCross = -1;
		} else {
			// find the right index number;
			for (int i = 0; i < 3; i++) {
				if (currentChoices[i] == correctAnswer) {
					correctIndexToShowTick = i;
					break;
				}
			}
			wrongIndexToShowCross = lastClickedIndex;
		}

		drawAnswerButtons();
		UI.sleep(300);

		// if click right, Index++
		if (lastCorrect) {
			currentQuestionIndex++;
			currentQuestionIndexStatic = currentQuestionIndex;

			if (isChallengeMode) {
				askNextQuestionForChallenge();
			} else {
				askNextQuestion();
			}

		} else {// if click wrong, endGame
			if (isChallengeMode) {
				UI.println("Incorrect! Challenge fail!");
				gameRunning = false;
				isChallengeMode = false;
			} else {
				endGame(false);
			}
		}

	}

	public void generateProblems() {
		// Select operation Type
		for (int i = 0; i < 15; i++) {
			int operationType = random.nextInt(4);
			switch (operationType) {
			case 0:
				new Multiplication(random.nextInt(12), random.nextInt(12));
				break;
			case 1: // Division
				int divisor = 1 + random.nextInt(12); // 1~12
				int quotient = random.nextInt(13); // 0~12
				int dividend = divisor * quotient;
				new Division(dividend, divisor);
				break;
			case 2:
				new Addition(random.nextInt(10), random.nextInt(10));
				break;
			case 3:
				int term1 = random.nextInt(10) + 1;
				new Subtraction(term1, random.nextInt(term1 + 1));
				break;
			}
		}
	}

	public void drawFrog(int frogX, int frogY) {
		int frogHeight = 20;
		int frogWidth = 60;

		UI.setColor(Color.green);
		UI.fillOval(frogX + (frogWidth * .5), frogY - (frogHeight * .6), (frogWidth * 0.7), frogHeight);
		UI.fillOval(frogX, frogY, frogWidth, frogHeight); // Draw frog body

		UI.setLineWidth(4);
		UI.drawLine(frogX + (frogWidth * .3), frogY + frogHeight, frogX + (frogWidth * 0.7),
				frogY + (frogHeight * 1.2));
		UI.drawLine(frogX + (frogWidth * 0.7), frogY + (frogHeight * 1.2), frogX + (frogWidth * .2),
				frogY + (frogHeight * 1.2));

		UI.setColor(Color.yellow);
		UI.fillOval(frogX + (frogWidth * .8), frogY - (frogHeight * .4), (frogWidth * 0.3), (frogHeight * 0.4));

		UI.setColor(Color.black);
		UI.fillOval(frogX + (frogWidth * .85), frogY - (frogHeight * .35), (frogWidth * 0.2), (frogHeight * 0.3));

	}

	public void drawCurrentState() {
		UI.clearGraphics();

		// Draw light blue background for water
		UI.setColor(new Color(116, 167, 223));
		UI.fillRect(0, 0, 1500, 1000);

		drawCloud(200, 100);
		drawCloud(600, 80);
		drawCloud(900, 130);

		for (LilyPad l : LilyPad.lilypads) {
			l.drawLilyPad();
		}

		drawAnswerButtons();

		// check if it is challengeMode
		if (isChallengeMode && gameRunning) {
			int elapsed = (int) ((System.currentTimeMillis() - startTime) / 1000);
			drawTimeBar(elapsed, challengeTimeLimit);
		}
	}

	public void generateLilyPads() {
		// Draw lily pads

		// LilPads Row 1
		new LilyPad(102, 550);
		new LilyPad(287, 550);
		new LilyPad(462, 550);
		new LilyPad(637, 550);
		new LilyPad(812, 550);

		// LilPads Row 2
		new LilyPad(200, 430);
		new LilyPad(375, 430);
		new LilyPad(550, 430);
		new LilyPad(725, 430);

		// LilPads Row 3
		new LilyPad(287, 310);
		new LilyPad(462, 310);
		new LilyPad(637, 310);

		// LilyPads Row 4
		new LilyPad(375, 190);
		new LilyPad(550, 190);

		// LilyPads Row 5
		new LilyPad(462, 70);
	}

	public void askNextQuestion() {
		if (currentQuestionIndex >= Problem.problems.size()) {
			endGame(true);
			return;
		}

		Problem currentProblem = Problem.problems.get(currentQuestionIndex);
		correctAnswer = currentProblem.getAnswer();
		generateChoices(correctAnswer);

		lastClickedIndex = -1;
		correctIndexToShowTick = -1;
		wrongIndexToShowCross = -1;

		UI.clearText();
		drawCurrentState();
		LilyPad pad = LilyPad.lilypads.get(currentQuestionIndex);
		drawFrog(pad.x, pad.y - 30);

		drawAnswerButtons();

	}

	public void generateChoices(int correct) {
		Set<Integer> set = new HashSet<>();
		set.add(correct);
		while (set.size() < 3) {
			int wrong = correct + random.nextInt(20) - 10;
			if (wrong != correct && wrong >= 0) {
				set.add(wrong);
			}
		}
		// disrupt the order of button
		List<Integer> list = new ArrayList<>(set);
		Collections.shuffle(list);
		for (int i = 0; i < 3; i++) {
			currentChoices[i] = list.get(i);
		}
	}

	public void drawAnswerButtons() {
		int buttonWidth = 100;
		int buttonHeight = 40;
		int startX = 400;
		int startY = 700;
		int gap = 120;

		for (int i = 0; i < 3; i++) {
			int choice = currentChoices[i];
			int x = startX + i * gap;
			int y = startY;
			UI.setColor(Color.white);
			UI.fillRect(x, y, buttonWidth, buttonHeight);
			UI.setColor(Color.black);
			UI.drawRect(x, y, buttonWidth, buttonHeight);
			UI.drawString("" + choice, x + 30, y + 25);

			// draw icon
			if (i == correctIndexToShowTick) {
				UI.drawImage("correct.png", x + buttonWidth - 30, y + 5, 20, 20);
			}
			if (i == wrongIndexToShowCross) {
				UI.drawImage("cross.png", x + buttonWidth - 30, y + 5, 20, 20);
			}

		}
	}

	public void endGame(boolean victory) {
		gameRunning = false;
		long timeSpent = (System.currentTimeMillis() - startTime) / 1000;

		String result = victory ? "Win" : "Fail";

		try {
			File file = new File("GameRecord.txt");

			if (!file.exists()) {
				file.createNewFile();
			}

			int lineCount = 0;
			Scanner sc = new Scanner(file);
			while (sc.hasNextLine()) {
				sc.nextLine();
				lineCount++;
			}
			sc.close();

			int id = lineCount + 1;

			PrintStream out = new PrintStream(new FileOutputStream(file, true));
			out.printf("%04d   %-10s %4ds    %s%n", id, playerName, timeSpent, result);
			out.close();

			UI.println("Record Saved!");

		} catch (IOException e) {
			UI.println("Fail to save：" + e.getMessage());
		}

		if (victory) {
			drawCurrentState();
			dragCrown();
			UI.println("You win! Put the crown on the frog!  Time spent: " + timeSpent + "s");
			UI.println("Put the crown on the frog! ");
		} else {
			UI.println("Incorrect! ");
		}
	}

	public void reportRecord() {
		File file = new File("GameRecord.txt");
		if (!file.exists()) {
			UI.println("GameRecord not found");
		}

		UI.println("Game Record:");
		try (Scanner scan = new Scanner(file)) {
			while (scan.hasNextLine()) {
				UI.println(scan.nextLine());
			}
			scan.close();
		} catch (FileNotFoundException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	}

	public void startChallenge() {
		isChallengeMode = false; // Close last challenge
		gameRunning = false;

		File file = new File("GameRecord.txt");
		if (!file.exists()) {
			UI.println("GameRecord not found.");
			return;
		}
		Game bestRecord = getBestRecord(file);
		UI.println("Best Player: " + bestRecord.player + "\tBest Time: " + bestRecord.time + " s");
		this.challengeTimeLimit = bestRecord.time;
		this.playerName = UI.askString("Enter your name: ");
		this.startTime = System.currentTimeMillis(); // move forward startTime！
		this.currentQuestionIndex = 0;
		UserInterface.currentQuestionIndexStatic = 0;
		this.gameRunning = true;
		this.isChallengeMode = true;

		Problem.problems.clear();
		LilyPad.lilypads.clear();
		generateProblems();
		generateLilyPads();
		drawCurrentState();
		drawFrog(LilyPad.lilypads.get(0).x, LilyPad.lilypads.get(0).y - 30);

		UI.println("You've got " + bestRecord.time + "s to finish");

		// Timer
		new Thread(() -> {
			long startTime = System.currentTimeMillis();

			while (true) {
				if (!gameRunning || !isChallengeMode)
					return;

				long now = System.currentTimeMillis();
				int elapsed = (int) ((now - startTime) / 1000);

				if (elapsed >= challengeTimeLimit) {
					UI.println("Challenge fail! Time out.");
					gameRunning = false;
					isChallengeMode = false;
					return;
				}

				drawTimeBar(elapsed, challengeTimeLimit);

				UI.sleep(100); // refresh
			}
		}).start();

		this.startTime = System.currentTimeMillis();
		this.gameRunning = true;

		// reset the mouse
		UI.setMouseMotionListener(null);
		UI.setMouseListener(this::handleMouse);
		dragging = false;

		askNextQuestionForChallenge();

	}

	public void drawTimeBar(int elapsed, int totalTime) {
		int barWidth = 300;
		int barHeight = 20;
		int x = 50;
		int y = 20;

		double percent = Math.max(0, 1.0 - ((double) elapsed / totalTime));
		int fillWidth = (int) (barWidth * percent);

		// background
		UI.setColor(Color.lightGray);
		UI.fillRect(x, y, barWidth, barHeight);

		// remaining time
		UI.setColor(Color.green);
		UI.fillRect(x, y, fillWidth, barHeight);

		UI.setColor(Color.black);
		UI.drawRect(x, y, barWidth, barHeight);

		UI.setFontSize(12);
		UI.drawString("Remain: " + (totalTime - elapsed) + "s", x + 10, y + 15);
	}

	public void drawRainbow(double x, double y) {
		// x, y bottom middle
		double radius = 50;
		double thickness = 5;

		Color[] colors = { Color.RED, Color.ORANGE, Color.YELLOW, Color.GREEN, Color.BLUE, new Color(75, 0, 130), // indigo
				new Color(143, 0, 255) // violet
		};

		for (int i = 0; i < colors.length; i++) {
			UI.setColor(colors[i]);
			UI.fillArc(x - radius + i * thickness, y - radius + i * thickness, 2 * (radius - i * thickness),
					2 * (radius - i * thickness), 0, 180);
		}
	}

	public void drawCloud(double x, double y) {
		// lighter blue
		UI.setColor(new Color(173, 216, 230));

		UI.fillOval(x - 60, y - 30, 50, 50);
		UI.fillOval(x - 30, y - 50, 60, 60);
		UI.fillOval(x + 10, y - 30, 50, 50);

		// bottom
		UI.fillOval(x - 45, y - 20, 90, 40);
	}

	public void askNextQuestionForChallenge() {
		if (currentQuestionIndex >= Problem.problems.size()) {
			UI.println("Challenge success!");
			gameRunning = false;
			return;
		}

		Problem currentProblem = Problem.problems.get(currentQuestionIndex);
		correctAnswer = currentProblem.getAnswer();
		generateChoices(correctAnswer);

		lastClickedIndex = -1;
		correctIndexToShowTick = -1;
		wrongIndexToShowCross = -1;

		drawCurrentState();
		LilyPad pad = LilyPad.lilypads.get(currentQuestionIndex);
		drawFrog(pad.x, pad.y - 30);
		drawAnswerButtons();

	}

	public Game getBestRecord(File file) {
		String bestPlayer = "";
		int bestTime = Integer.MAX_VALUE;

		Scanner scanner;
		try {
			scanner = new Scanner(file);
			while (scanner.hasNextLine()) {
				String line = scanner.nextLine();
				Scanner lineScan = new Scanner(line);

				if (lineScan.hasNext()) {
					lineScan.next();
				} else {
					continue;
				}

				if (lineScan.hasNext()) {
					String name = lineScan.next();
					String timeStr = lineScan.next().replace("s", "").trim();
					int time = Integer.parseInt(timeStr);
					String result = lineScan.next();
					if (result.equals("Win") && time < bestTime) {
						bestTime = time;
						bestPlayer = name;
					}

				}
				lineScan.close();
			}
		} catch (FileNotFoundException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		return new Game(bestPlayer, bestTime);
	}

	public void stopGame() {
		gameRunning = false;
		UI.clearGraphics();
	}

	public static void main(String[] args) {
		new UserInterface();
	}
}
