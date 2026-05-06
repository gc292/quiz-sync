package client;

import messages.QuestionMessage;
import messages.ScoreboardMessage;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;

import static config.Constants.*;

public class ClientWindow extends JFrame {

    private final Client client;

    private final JLabel questionLabel;
    private final JButton[] optionButtons;
    private final JLabel timerLabel;

    private final JTable scoreTable;
    private final DefaultTableModel tableModel;

    private int timeLeft;
    private Timer timer;

    public ClientWindow(Client client) {
        this.client = client;

        questionLabel = createQuestionLabel();
        optionButtons = createOptionButtons();
        timerLabel = createTimerLabel();

        tableModel = createTableModel();
        scoreTable = new JTable(tableModel);

        setupWindow();
    }

    private void setupWindow() {
        setTitle("IsKahoot!");
        setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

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

        for (int i = 0; i < MAX_OPTIONS; i++) {
            JButton button = new JButton();
            button.setEnabled(false);

            final int answerIndex = i;
            button.addActionListener(e -> sendAnswer(answerIndex));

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

        panel.add(new JScrollPane(scoreTable), BorderLayout.CENTER);
        panel.add(timerLabel, BorderLayout.SOUTH);

        return panel;
    }

    private void sendAnswer(int answerIndex) {
        disableOptionButtons();

        try {
            client.sendAnswer(answerIndex);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Erro ao enviar resposta.");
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
        if (timer != null) {
            timer.stop();
        }
    }

    public void showQuestion(QuestionMessage question) {
        questionLabel.setText(question.question());

        String[] options = question.options();

        for (int i = 0; i < MAX_OPTIONS; i++) {
            boolean hasOption = i < options.length;

            optionButtons[i].setText(hasOption ? options[i] : "");
            optionButtons[i].setEnabled(hasOption);
        }

        resetTimer(question.roundDuration());
        startTimer();
    }

    public void updateScoreboard(ScoreboardMessage scoreboard) {
        tableModel.setRowCount(0);

        for (ScoreboardMessage.Row row : scoreboard.rows()) {
            tableModel.addRow(new Object[]{row.teamId(), row.totalPoints(), row.roundPoints()});
        }
    }
}