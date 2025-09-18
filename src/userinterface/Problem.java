package userinterface;

import java.util.List;
import java.util.ArrayList;

public interface Problem {

	static List<Problem> problems = new ArrayList<Problem>();

	// Each problem needs term1, term2, problemType, userAnswer

	Problem generateProblem();

	String drawProblem();

	boolean checkAnswer(int ans);

	int getAnswer();

}
