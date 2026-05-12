import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class App extends JFrame {
    private static final int ROWS = 30;
    private static final int COLS = 40;

    private Color[][] grid = new Color[ROWS][COLS];
    private Color currentColor = Color.RED;

    private JPanel canvas;

    public App() {
        setTitle("Піксельна вишивка. Автор: Арсеній Грох");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        initGrid();
        drawNameArsenii();

        canvas = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                int cellWidth = getWidth() / COLS;
                int cellHeight = getHeight() / ROWS;

                for (int r = 0; r < ROWS; r++) {
                    for (int c = 0; c < COLS; c++) {
                        g.setColor(grid[r][c]);
                        g.fillRect(c * cellWidth, r * cellHeight, cellWidth, cellHeight);

                        g.setColor(Color.LIGHT_GRAY);
                        g.drawRect(c * cellWidth, r * cellHeight, cellWidth, cellHeight);
                    }
                }
            }
        };

        canvas.setPreferredSize(new Dimension(COLS * 20, ROWS * 20));

        MouseAdapter mouseHandler = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) { paintPixel(e.getX(), e.getY()); }

            @Override
            public void mouseDragged(MouseEvent e) { paintPixel(e.getX(), e.getY()); }
        };
        canvas.addMouseListener(mouseHandler);
        canvas.addMouseMotionListener(mouseHandler);

        add(canvas, BorderLayout.CENTER);


        JPanel toolsPanel = new JPanel();
        toolsPanel.setPreferredSize(new Dimension(200, 0));
        toolsPanel.setBackground(new Color(240, 240, 240));
        toolsPanel.setBorder(BorderFactory.createTitledBorder("Інструменти"));
        toolsPanel.setLayout(new BoxLayout(toolsPanel, BoxLayout.Y_AXIS));


        JPanel colorIndicator = new JPanel();
        colorIndicator.setBackground(currentColor);
        colorIndicator.setPreferredSize(new Dimension(50, 50));
        colorIndicator.setMaximumSize(new Dimension(50, 50));
        colorIndicator.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        colorIndicator.setAlignmentX(Component.CENTER_ALIGNMENT);


        JButton colorButton = new JButton("Обрати колір");
        colorButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        colorButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Color newColor = JColorChooser.showDialog(App.this, "Оберіть колір", currentColor);
                if (newColor != null) {
                    currentColor = newColor;
                    colorIndicator.setBackground(currentColor);
                }
            }
        });


        JButton eraserButton = new JButton("Гумка");
        eraserButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        eraserButton.addActionListener(e -> {
            currentColor = Color.WHITE;
            colorIndicator.setBackground(currentColor);
        });


        JButton clearButton = new JButton("Очистити все");
        clearButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        clearButton.addActionListener(e -> {
            initGrid();
            canvas.repaint();
        });


        toolsPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        JLabel colorLabel = new JLabel("Поточний колір:");
        colorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        toolsPanel.add(colorLabel);
        toolsPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        toolsPanel.add(colorIndicator);
        toolsPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        toolsPanel.add(colorButton);
        toolsPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        toolsPanel.add(eraserButton);
        toolsPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        toolsPanel.add(clearButton);

        add(toolsPanel, BorderLayout.EAST);

        pack();
        setLocationRelativeTo(null);
    }

    private void initGrid() {
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                grid[i][j] = Color.WHITE;
            }
        }
    }

    private void drawNameArsenii() {
        // TODO:
    }

    private void paintPixel(int x, int y) {
        int cellWidth = canvas.getWidth() / COLS;
        int cellHeight = canvas.getHeight() / ROWS;

        if (cellWidth == 0 || cellHeight == 0) return;

        int col = x / cellWidth;
        int row = y / cellHeight;

        if (row >= 0 && row < ROWS && col >= 0 && col < COLS) {
            grid[row][col] = currentColor;
            canvas.repaint();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new App().setVisible(true);
        });
    }
}