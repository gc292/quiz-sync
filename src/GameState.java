import java.util.HashMap;
import java.util.Map;

public class GameState {

    private String currentUser;
    private Quiz quiz;
    private int currentQuestionIndex;
    private ClientWindow window;
    private Map<String, Integer> answers;

    public GameState(Quiz quiz, ClientWindow window, String currentUser) {
        this.answers = new HashMap<>();
        this.quiz = quiz;
        this.window = window;
        this.currentUser = currentUser;
        this.currentQuestionIndex = 0;
    }

    public void showCurrentQuestion() {
        if (quiz != null && quiz.questions != null && !quiz.questions.isEmpty()) {
            window.showQuestion(quiz.questions.get(currentQuestionIndex));
        }
    }

    public void nextQuestion() {
        if (quiz == null || quiz.questions == null || quiz.questions.isEmpty()) {
            return;
        }

        if (currentQuestionIndex + 1 < quiz.questions.size()) {
            currentQuestionIndex++;
            answers.clear();
            showCurrentQuestion();
        } else {
            System.out.println("Fim do jogo");
        }
    }

    public void registerAnswer() {
        if (window == null) {
            return;
        }

        Integer answer = window.getSelectedAnswer();

        if (answer != null && !answers.containsKey(currentUser)) {
            answers.put(currentUser, answer);
        }
    }

    public Map<String, Integer> getAnswers() {
        return answers;
    }
}