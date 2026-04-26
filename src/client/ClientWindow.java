package client;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.IOException;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;

import messages.QuestionMessage;
import model.Team;

public class ClientWindow extends JFrame {

    private static final int WINDOW_WIDTH = 900;
    private static final int WINDOW_HEIGHT = 300;
    private static final int SCOREBOARD_WIDTH = 220;
    private static final int MAX_OPTIONS = 4;

    private final JLabel questionLabel;
    private final JButton[] optionButtons;
    private final JLabel timerLabel;
    private final JTable scoreTable;
    private final DefaultTableModel tableModel;

    private final Client client;
    private Integer selectedAnswerIndex;
    private int timeLeft;
    private Timer timer;

    public ClientWindow(Client client) {
        this.client = client;
        setTitle("IsKahoot!");
        setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        questionLabel = createQuestionLabel();
        optionButtons = createOptionButtons();
        timerLabel = createTimerLabel();
        tableModel = createTableModel();
        scoreTable = new JTable(tableModel);

        add(buildQuestionPanel(), BorderLayout.CENTER);
        add(buildScoreboardPanel(), BorderLayout.EAST);

        timerLabel.setText("À espera da pergunta...");

        setVisible(true);
    }

    private JLabel createQuestionLabel() {
        JLabel label = new JLabel("", SwingConstants.CENTER);
        label.setFont(new Font("SansSerif", Font.BOLD, 16));
        return label;
    }

    private JButton[] createOptionButtons() {
        JButton[] buttons = new JButton[MAX_OPTIONS];

        for (int i = 0; i < buttons.length; i++) {
            JButton button = new JButton();
            button.setEnabled(false);

            final int answerIndex = i;
            button.addActionListener(e -> handleAnswerSelection(answerIndex));

            buttons[i] = button;
        }

        return buttons;
    }

    private JLabel createTimerLabel() {
        JLabel label = new JLabel("", SwingConstants.CENTER);
        label.setFont(new Font("SansSerif", Font.BOLD, 22));
        return label;
    }

    private DefaultTableModel createTableModel() {
        String[] columns = {"Team", "Score", "Last round"};

        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JPanel buildQuestionPanel() {
        JPanel panel = new JPanel(new GridLayout(MAX_OPTIONS + 1, 1));
        panel.add(questionLabel);

        for (JButton button : optionButtons) {
            panel.add(button);
        }

        return panel;
    }

    private JPanel buildScoreboardPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setPreferredSize(new Dimension(SCOREBOARD_WIDTH, WINDOW_HEIGHT));

        JScrollPane scrollPane = new JScrollPane(scoreTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(timerLabel, BorderLayout.SOUTH);

        return panel;
    }

    private void handleAnswerSelection(int answerIndex) {
        selectedAnswerIndex = answerIndex;
        disableOptionButtons();

        try {
            client.sendAnswer(selectedAnswerIndex);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void disableOptionButtons() {
        for (JButton button : optionButtons) {
            button.setEnabled(false);
        }
    }

    private void resetTimer(int seconds) {
        timeLeft = seconds;
        timerLabel.setText("Timer: " + timeLeft);
    }

    private void startTimer() {
        stopTimer();

        timer = new Timer(1000, e -> {
            timeLeft--;
            timerLabel.setText("Timer: " + timeLeft);

            if (timeLeft <= 0) {
                stopTimer();
                timerLabel.setText("Tempo esgotado!");
                disableOptionButtons();
            }
        });

        timer.start();
    }

    private void stopTimer() {
        if (timer != null && timer.isRunning()) {
            timer.stop();
        }
    }

    public void showQuestion(QuestionMessage question) {
        selectedAnswerIndex = null;
        questionLabel.setText(question.question());

        String[] options = question.options();

        for (int i = 0; i < optionButtons.length; i++) {
            if (i < options.length) {
                optionButtons[i].setText(options[i]);
                optionButtons[i].setEnabled(true);
            } else {
                optionButtons[i].setText("");
                optionButtons[i].setEnabled(false);
            }
        }

        resetTimer(question.roundDuration());
        startTimer();
    }

    public void updateScoreboard(List<Team> teams) {
        tableModel.setRowCount(0);

        for (Team team : teams) {
            tableModel.addRow(new Object[]{
                    team.getId(),
                    team.getTotalPoints(),
                    team.getRoundPoints()
            });
        }
    }

    public Integer getSelectedAnswerIndex() {
        return selectedAnswerIndex;
    }
}