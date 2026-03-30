public class TestJson {
    public static void main(String[] args) throws Exception {
        Quiz quiz = QuizParser.parse("lib/data/quizzes.json");

        System.out.println(quiz.name);
        System.out.println(quiz.questions.get(0).question);
        System.out.println(quiz.questions.get(2).question);
        System.out.println(quiz.questions.get(3).question);
        System.out.println(quiz.questions.get(3).options[1]);
    }
}