import javax.swing.*;
import java.awt.*;
import java.util.List;
public class ClientWindow extends JFrame {

    private JLabel question;
    private JButton[] optionsButtons;
    private Integer selectedAnswer;

    private JLabel timerLabel;
    private int timeLeft = 10;
    private javax.swing.Timer timer;
    private JTable scoreTable;
    private javax.swing.table.DefaultTableModel tableModel;

    public ClientWindow() {
        setTitle("IsKahoot!");
        setSize(900, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        JPanel leftPanel = new JPanel(new GridLayout(5, 1));

        question = new JLabel("", SwingConstants.CENTER);
        question.setFont(new Font("SansSerif", Font.BOLD, 16));
        leftPanel.add(question);

        optionsButtons = new JButton[4];

        for (int i = 0; i < optionsButtons.length; i++) {
            optionsButtons[i] = new JButton("");
            leftPanel.add(optionsButtons[i]);

            final int index = i;
            optionsButtons[i].addActionListener(e -> {
                selectedAnswer = index;

                for (int j = 0; j < optionsButtons.length; j++) {
                    optionsButtons[j].setEnabled(false);
                }
            });
        }

        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setPreferredSize(new Dimension(220, 300));

        String[] colunas = {"Pos", "Team", "Score", "Last round"};

        tableModel = new javax.swing.table.DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        scoreTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(scoreTable);

        timerLabel = new JLabel("Timer: 10", SwingConstants.CENTER);
        timerLabel.setFont(new Font("SansSerif", Font.BOLD, 22));

        rightPanel.add(scrollPane, BorderLayout.CENTER);
        rightPanel.add(timerLabel, BorderLayout.SOUTH);

        add(leftPanel, BorderLayout.CENTER);
        add(rightPanel, BorderLayout.EAST);

        startTimer();

        setVisible(true);
    }

    private void startTimer() {
        if (timer != null) {
            timer.stop();
        }

        timer = new javax.swing.Timer(1000, e -> {
            timeLeft--;
            timerLabel.setText("Timer: " + timeLeft);

            if (timeLeft <= 0) {
                timer.stop();
                timerLabel.setText("Tempo esgotado!");
            }
        });

        timer.start();
    }

    public void showQuestion(Question q) {
        question.setText(q.question);
        selectedAnswer = null;
        timeLeft = 10;
        timerLabel.setText("Timer: 10");

        for (int i = 0; i < optionsButtons.length; i++) {
            optionsButtons[i].setText(q.options[i]);
            optionsButtons[i].setEnabled(true);
        }

        startTimer();
    }

    public void updateScoreboard(List<Team> teams) {
        tableModel.setRowCount(0);

        List<Team> sortedTeams = new java.util.ArrayList<>(teams);
        sortedTeams.sort((a, b) -> Integer.compare(b.getScore(), a.getScore()));

        int pos = 1;
        for (Team team : sortedTeams) {
            tableModel.addRow(new Object[]{
                    pos,
                    team.getId(),
                    team.getScore(),
                    team.getLastRoundPoints()
            });
            pos++;
        }
    }

    public Integer getSelectedAnswer() {
        return selectedAnswer;
    }
}