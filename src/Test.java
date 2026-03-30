public class Test {
    public static void main(String[] args) throws Exception {
        Quiz quiz = QuizParser.parse("lib/data/quizzes.json");

        ClientWindow window = new ClientWindow();
        GameState gameState = new GameState(quiz, window, "Player1");

        gameState.showCurrentQuestion();

        Thread.sleep(5000); 
        gameState.registerAnswer();

        System.out.println(gameState.getAnswers());
    }
}