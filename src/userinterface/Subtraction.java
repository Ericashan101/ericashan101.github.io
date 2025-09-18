package userinterface;

import java.awt.Color;

import ecs100.UI;

public class Subtraction implements Problem {

	int term1;
	int term2;
	String operation;
	int answer;

	public Subtraction(int m1, int m2) {
		this.term1 = m1;
		this.term2 = m2;
		this.answer = m1-m2;

		Problem.problems.add(this);
	}

	public Subtraction(int m1, int m2, int answer) {
		this.term1 = m1;
		this.term2 = m2;
		this.answer = answer;
		
		Problem.problems.add(this);
	}

	@Override
	public String drawProblem() {
		UI.setColor(Color.black);
		UI.setFontSize(20);
		String problemString = this.term1 + " - " + this.term2 + " = ";

		return problemString;
	}

	public int getAnswer() {
		return this.answer;
	}

	public boolean checkAnswer(int ans) {
		return this.answer == ans;
	}

	@Override
	public Problem generateProblem() {
		// TODO Auto-generated method stub
		return null;
	}
}
