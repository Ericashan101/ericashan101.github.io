package userinterface;

import java.awt.Color;
import java.util.ArrayList;

import ecs100.UI;

public class LilyPad {
	
	static ArrayList<LilyPad> lilypads = new ArrayList<LilyPad>();
	
	int width = 120;
	int height = 60;
	int x;
	int y;
	int number;
	Problem problem;
	
	public LilyPad(int x, int y) {
		this.x = x;
		this.y = y;
		this.number = lilypads.size();
		
		lilypads.add(this);
	}
	
	public void drawLilyPad() {
		if(this.number == UserInterface.currentQuestionIndexStatic) {
			//highlight the current question lily pad.
			UI.setColor(Color.green);
	    } else {
	        UI.setColor(Color.green.darker());
		}
		UI.fillOval(this.x, this.y, width, height);
		
		String problemString = Problem.problems.get(this.number).drawProblem();
		UI.setFontSize(15);
		UI.setColor(Color.black);
		UI.drawString(problemString, this.x + width * 0.1, this.y + height * 0.55);
	}
	
}
