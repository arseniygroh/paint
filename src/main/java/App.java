import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;

public class App extends JFrame {
    private static final int ROWS = 30;
    private static final int COLS = 40;

    private Color[][] grid = new Color[ROWS][COLS];
    private Color currentColor = Color.RED;

    private JCheckBox verticalSym;
    private JCheckBox horizontalSym;
    private JCheckBox diagonalSym;

    private JPanel canvas;

    public App() {
        setTitle("Paint replica");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        initGrid();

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
        toolsPanel.setBorder(BorderFactory.createTitledBorder("Tools"));
        toolsPanel.setLayout(new BoxLayout(toolsPanel, BoxLayout.Y_AXIS));


        JPanel colorIndicator = new JPanel();
        colorIndicator.setBackground(currentColor);
        colorIndicator.setPreferredSize(new Dimension(50, 50));
        colorIndicator.setMaximumSize(new Dimension(50, 50));
        colorIndicator.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        colorIndicator.setAlignmentX(Component.CENTER_ALIGNMENT);


        JButton colorButton = new JButton("Choose a color");
        colorButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        colorButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Color newColor = JColorChooser.showDialog(App.this, "Choose a color", currentColor);
                if (newColor != null) {
                    currentColor = newColor;
                    colorIndicator.setBackground(currentColor);
                }
            }
        });


        JButton eraserButton = new JButton("Rubber");
        eraserButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        eraserButton.addActionListener(e -> {
            currentColor = Color.WHITE;
            colorIndicator.setBackground(currentColor);
        });


        JButton clearButton = new JButton("Clear all");
        clearButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        clearButton.addActionListener(e -> {
            initGrid();
            canvas.repaint();
        });

        JButton saveButton = new JButton("Save canvas");
        saveButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        saveButton.addActionListener(e -> saveImageToFile());

        JButton openButton = new JButton("Load canvas");
        openButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        openButton.addActionListener(e -> openImageFromFile());

        toolsPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        JLabel colorLabel = new JLabel("Selected color:");
        colorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        toolsPanel.add(colorLabel);
        toolsPanel.add(Box.createRigidArea(new Dimension(0, 5)));

        toolsPanel.add(colorIndicator);
        toolsPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        toolsPanel.add(colorButton);
        toolsPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        toolsPanel.add(eraserButton);
        toolsPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        toolsPanel.add(clearButton);
        toolsPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        toolsPanel.add(saveButton);
        toolsPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        verticalSym = new JCheckBox("Vertical symmetry");
        verticalSym.setAlignmentX(Component.CENTER_ALIGNMENT);
        horizontalSym = new JCheckBox("Horizontal symmetry");
        horizontalSym.setAlignmentX(Component.CENTER_ALIGNMENT);
        diagonalSym = new JCheckBox("Diagonal");
        diagonalSym.setAlignmentX(Component.CENTER_ALIGNMENT);

        toolsPanel.add(Box.createRigidArea(new Dimension(0, 0)));
        JLabel symLabel = new JLabel("Symmetry:");
        symLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        toolsPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        toolsPanel.add(openButton);
        toolsPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        toolsPanel.add(symLabel);
        toolsPanel.add(verticalSym);
        toolsPanel.add(horizontalSym);
        toolsPanel.add(diagonalSym);

        JButton duplicateButton = new JButton("Dabble picture");
        duplicateButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        duplicateButton.addActionListener(e -> duplicateOrnament());

        toolsPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        toolsPanel.add(duplicateButton);

        add(toolsPanel, BorderLayout.EAST);

        pack();
        setLocationRelativeTo(null);
    }

    private void duplicateOrnament() {
        String stepXStr = JOptionPane.showInputDialog(this, "Enter a step for horizontal copying:");
        if (stepXStr == null) return;

        String stepYStr = JOptionPane.showInputDialog(this, "Enter a step for vertical copying:");
        if (stepYStr == null) return;

        String countStr = JOptionPane.showInputDialog(this, "How many times to copy the picture (every side)?");
        if (countStr == null) return;

        try {
            int stepX = Integer.parseInt(stepXStr.trim());
            int stepY = Integer.parseInt(stepYStr.trim());
            int count = Integer.parseInt(countStr.trim());
            if ((stepX == 0 && stepY == 0) || count <= 0) return;

            Color[][] originalImage = new Color[ROWS][COLS];
            for (int r = 0; r < ROWS; r++) {
                for (int c = 0; c < COLS; c++) {
                    originalImage[r][c] = grid[r][c];
                }
            }
            for (int r = 0; r < ROWS; r++) {
                for (int c = 0; c < COLS; c++) {
                    if (!originalImage[r][c].equals(Color.WHITE)) {
                        Color pixelColor = originalImage[r][c];
                        for (int i = -count; i <= count; i++) {
                            if (i == 0) continue;
                            int newRow = r + (stepY * i);
                            int newCol = c + (stepX * i);
                            if (newRow >= 0 && newRow < ROWS && newCol >= 0 && newCol < COLS) {
                                grid[newRow][newCol] = pixelColor;
                            }
                        }
                    }
                }
            }
            canvas.repaint();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Enter an integer", "Invalid input", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveImageToFile() {
        FileDialog fd = new FileDialog(this, "Save the canvas (.png or .jpg)", FileDialog.SAVE);
        fd.setVisible(true);
        String directory = fd.getDirectory();
        String filename = fd.getFile();

        if (filename != null && filename.trim() != "") {

            String lowerName = filename.toLowerCase();
            boolean isJpeg = lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg");
            boolean isPng = lowerName.endsWith(".png");

            if (!isJpeg && !isPng) {
                filename += ".png";
            }

            String fullPath = directory + filename;

            try {
                int exportCellSize = 20;
                int width = COLS * exportCellSize;
                int height = ROWS * exportCellSize;

                int imageType = isJpeg ? BufferedImage.TYPE_INT_RGB : BufferedImage.TYPE_INT_ARGB;
                BufferedImage image = new BufferedImage(width, height, imageType);
                Graphics2D g2d = image.createGraphics();

                if (isJpeg) {
                    g2d.setColor(Color.WHITE);
                    g2d.fillRect(0, 0, width, height);
                }

                for (int r = 0; r < ROWS; r++) {
                    for (int c = 0; c < COLS; c++) {
                        g2d.setColor(grid[r][c]);
                        g2d.fillRect(c * exportCellSize, r * exportCellSize, exportCellSize, exportCellSize);
                        g2d.setColor(Color.LIGHT_GRAY);
                        g2d.drawRect(c * exportCellSize, r * exportCellSize, exportCellSize, exportCellSize);
                    }
                }
                g2d.dispose();
                String format = isJpeg ? "jpg" : "png";
                ImageIO.write(image, format, new File(fullPath));
                JOptionPane.showMessageDialog(this, "Saved successfully in a format " + format.toUpperCase() + "!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error during saving: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void openImageFromFile() {
        FileDialog fd = new FileDialog(this, "Open a picture", FileDialog.LOAD);
        fd.setVisible(true);
        String directory = fd.getDirectory();
        String filename = fd.getFile();

        if (filename != null) {
            try {
                File file = new File(directory + filename);
                BufferedImage image = ImageIO.read(file);
                if (image != null) {
                    int exportCellSize = 20;

                    for (int r = 0; r < ROWS; r++) {
                        for (int c = 0; c < COLS; c++) {
                            int pixelX = c * exportCellSize + (exportCellSize / 2);
                            int pixelY = r * exportCellSize + (exportCellSize / 2);

                            if (pixelX < image.getWidth() && pixelY < image.getHeight()) {
                                int rgb = image.getRGB(pixelX, pixelY);
                                grid[r][c] = new Color(rgb);
                            } else {
                                grid[r][c] = Color.WHITE;
                            }
                        }
                    }
                    canvas.repaint();
                } else {
                    JOptionPane.showMessageDialog(this, "Incorrect format", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error during loading: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void initGrid() {
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                grid[i][j] = Color.WHITE;
            }
        }
    }


    private void paintPixel(int x, int y) {
        int cellWidth = canvas.getWidth() / COLS;
        int cellHeight = canvas.getHeight() / ROWS;

        if (cellWidth == 0 || cellHeight == 0) return;

        int col = x / cellWidth;
        int row = y / cellHeight;

        if (row >= 0 && row < ROWS && col >= 0 && col < COLS) {
            grid[row][col] = currentColor;
            if (verticalSym.isSelected()) {
                grid[row][COLS - 1 - col] = currentColor;
            }
            if (horizontalSym.isSelected()) {
                grid[ROWS - 1 - row][col] = currentColor;
            }
            if (diagonalSym.isSelected()) {
                grid[ROWS - 1 - row][COLS - 1 - col] = currentColor;
            }
            canvas.repaint();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new App().setVisible(true);
        });
    }
}