import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;

public class ClientWindow extends JFrame {

    private JLabel question;
    private JButton[] optionsButtons;
    private Integer selectedAnswer;

    private JLabel timerLabel;
    private int timeLeft = 10;
    private javax.swing.Timer timer;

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

        String[] colunas = {"Team", "Score", "Last round"};

        Object[][] dados = {
            {"Team1", 10, 5},
            {"Team2", 20, 10}
        };

        JTable tabela = new JTable(dados, colunas);
        JScrollPane scrollPane = new JScrollPane(tabela);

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

    public Integer getSelectedAnswer() {
        return selectedAnswer;
    }
}