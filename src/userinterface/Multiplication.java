package userinterface;

import java.awt.Color;
import java.util.ArrayList;

import ecs100.UI;

public class Multiplication implements Problem {
	static ArrayList<Multiplication> multiplicationProblems = new ArrayList<Multiplication>();

	int term1;
	int term2;
	String operation;
	int answer;

	public Multiplication(int m1, int m2) {
		this.term1 = m1;
		this.term2 = m2;
		// this.operaton = m1 * m2; //Random selection between 1 and 4
		this.answer = m1*m2;
		Problem.problems.add(this);
	}

	public Multiplication(int m1, int m2, int answer) {
		this.term1 = m1;
		this.term2 = m2;
		this.answer = answer;
	}

	public int getAnswer() {
		return this.answer;
	}

	@Override
	public String drawProblem() {
		UI.setColor(Color.black);
		UI.setFontSize(20);
		String problemString = this.term1 + " x " + this.term2 + " = ";

		return problemString;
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
