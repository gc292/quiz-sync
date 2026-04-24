package test;

import java.lang.reflect.Field;
import java.util.List;

import javax.swing.SwingUtilities;

import client.ClientWindow;
import model.Question;
import model.Team;

public class TestGUI {

    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeLater(() -> {
            try {
                ClientWindow window = new ClientWindow();

                Question q = createQuestion(
                    "O que é uma thread?",
                    new String[] {
                        "Processo",
                        "Aplicação",
                        "Programa",
                        "Processo ligeiro"
                    },
                    3,
                    5
                );

                Team team1 = new Team("1");
                team1.addScore(10);
                team1.addLastRoundPoints(5);

                Team team2 = new Team("2");
                team2.addScore(6);
                team2.addLastRoundPoints(3);

                window.showQuestion(q);
                window.updateScoreboard(List.of(team1, team2));

            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    private static Question createQuestion(
        String text,
        String[] options,
        int correct,
        int points
    ) throws Exception {
        Question q = new Question();

        setField(q, "question", text);
        setField(q, "options", options);
        setField(q, "correct", correct);
        setField(q, "points", points);

        return q;
    }

    private static void setField(Object obj, String fieldName, Object value) throws Exception {
        Field field = obj.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(obj, value);
    }
}