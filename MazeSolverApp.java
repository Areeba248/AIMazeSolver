import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class MazeSolverApp extends JFrame {

   
    static final Color BACKGROUND = new Color(240, 244, 248);
    static final Color PANEL = Color.WHITE;
    static final Color BLUE = new Color(37, 99, 235);
    static final Color DARK = new Color(30, 41, 59);
    static final Color GREEN = new Color(22, 163, 74);
    static final Color RED = new Color(220, 38, 38);
    static final Color VISITED = new Color(96, 165, 250);
    static final Color PATH = new Color(250, 204, 21);
    static final Color WALL = new Color(51, 65, 85);
    static final Color GRID = new Color(203, 213, 225);

 
    static final int EMPTY = 0;
    static final int WALL_CELL = 1;

    int rows = 20;
    int cols = 20;
    int[][] maze;

    Point start = new Point(0, 0);
    Point goal;

    String selectedAlgorithm = "BFS";
    SearchResult result;

  
    CardLayout cardLayout = new CardLayout();
    JPanel mainPanel = new JPanel(cardLayout);

    MazePanel mazePanel;

    JLabel statusLabel = new JLabel("Ready");
    JLabel visitedLabel = new JLabel("Visited nodes: 0");
    JLabel timeLabel = new JLabel("Execution time: 0 ms");
    JLabel pathLabel = new JLabel("Path length: 0");

    JComboBox<String> algorithmBox;
    JComboBox<String> sizeBox;
    JComboBox<String> difficultyBox;

    JTable comparisonTable;

    JSlider speedSlider = new JSlider(1, 10, 5);

    javax.swing.Timer animationTimer;
    int animationIndex = 0;

    public MazeSolverApp() {
        setTitle("AI Maze Solver");
        setSize(1100, 800);
        setMinimumSize(new Dimension(850, 650));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        generateMaze(20, 20, 20);
        mazePanel = new MazePanel();

        mainPanel.add(createHomeScreen(), "HOME");
        mainPanel.add(createMazeScreen(), "MAZE");
        mainPanel.add(createResultsScreen(), "RESULTS");
        mainPanel.add(createComparisonScreen(), "COMPARISON");
        mainPanel.add(createSettingsScreen(), "SETTINGS");
        mainPanel.add(createHelpScreen(), "HELP");

        add(mainPanel);
        showScreen("HOME");
    }

    void showScreen(String name) {
        cardLayout.show(mainPanel, name);
    }

    JButton makeButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBackground(BLUE);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    JLabel makeTitle(String text) {
        JLabel label = new JLabel(text, JLabel.CENTER);
        label.setFont(new Font("Arial", Font.BOLD, 27));
        label.setForeground(DARK);
        return label;
    }

    JLabel makeLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.PLAIN, 16));
        label.setForeground(DARK);
        return label;
    }

   
    void styleComboBox(JComboBox<String> combo) {
        combo.setForeground(DARK);
       combo.setBackground(Color.BLACK);
        combo.setFont(new Font("Arial", Font.PLAIN, 14));
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {

                JLabel label = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);

                label.setForeground(isSelected ? Color.WHITE : DARK);
                label.setBackground(isSelected ? BLUE : Color.WHITE);
                label.setOpaque(true);
                return label;
            }
        });
    }

    JPanel makeScreen(String title) {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        panel.add(makeTitle(title), BorderLayout.NORTH);
        return panel;
    }

    
    JPanel createHomeScreen() {
        JPanel panel = new JPanel(new GridLayout(6, 1, 15, 15));
        panel.setBackground(BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(80, 250, 80, 250));

        JLabel title = makeTitle("AI MAZE SOLVER");
        title.setFont(new Font("Arial", Font.BOLD, 36));
        title.setForeground(BLUE);

        JLabel subtitle = makeLabel(
                "Find the shortest path using AI search algorithms");
        subtitle.setHorizontalAlignment(JLabel.CENTER);

        JButton startButton = makeButton("Start Maze Solver");
        startButton.addActionListener(e -> showScreen("MAZE"));

        JButton comparisonButton = makeButton("Algorithm Comparison");
        comparisonButton.addActionListener(e -> showScreen("COMPARISON"));

        JButton settingsButton = makeButton("Settings");
        settingsButton.addActionListener(e -> showScreen("SETTINGS"));

        JButton helpButton = makeButton("Help and About");
        helpButton.addActionListener(e -> showScreen("HELP"));

        panel.add(title);
        panel.add(subtitle);
        panel.add(startButton);
        panel.add(comparisonButton);
        panel.add(settingsButton);
        panel.add(helpButton);

        return panel;
    }

    
    JPanel createMazeScreen() {
        JPanel panel = makeScreen("Maze Solver");

        JPanel mazeContainer = new JPanel(new GridBagLayout());
        mazeContainer.setBackground(PANEL);
        mazeContainer.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        mazeContainer.add(mazePanel);

        panel.add(mazeContainer, BorderLayout.CENTER);

        algorithmBox = new JComboBox<>(new String[]{"BFS", "DFS", "A*"});
        styleComboBox(algorithmBox);

        JPanel controls = new JPanel(new GridLayout(2, 1, 5, 5));
        controls.setBackground(BACKGROUND);

        JPanel firstRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 5));
        firstRow.setBackground(BACKGROUND);

        JButton generateButton = makeButton("Random Maze");
        generateButton.addActionListener(e -> {
            generateMaze(rows, cols, 20);
            mazePanel.repaint();
        });

        JButton clearButton = makeButton("Clear");
        clearButton.addActionListener(e -> {
            clearMaze();
            mazePanel.repaint();
        });

        JButton runButton = makeButton("Run Search");
        runButton.addActionListener(e -> {
            selectedAlgorithm = algorithmBox.getSelectedItem().toString();
            solveMaze();
        });

        JButton homeButton = makeButton("Home");
        homeButton.addActionListener(e -> showScreen("HOME"));

        firstRow.add(makeLabel("Algorithm:"));
        firstRow.add(algorithmBox);
        firstRow.add(generateButton);
        firstRow.add(clearButton);
        firstRow.add(runButton);
        firstRow.add(homeButton);

        JPanel secondRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 5));
        secondRow.setBackground(BACKGROUND);

        JButton playButton = makeButton("Play");
        playButton.addActionListener(e -> startAnimation());

        JButton pauseButton = makeButton("Pause");
        pauseButton.addActionListener(e -> {
            if (animationTimer != null) {
                animationTimer.stop();
            }
        });

        JButton stepButton = makeButton("Next Step");
        stepButton.addActionListener(e -> nextStep());

        JButton pathButton = makeButton("Show Final Path");
        pathButton.addActionListener(e -> {
            if (result != null) {
                animationIndex = result.steps.size();
                mazePanel.repaint();
            }
        });

        JButton resultsButton = makeButton("Results");
        resultsButton.addActionListener(e -> showScreen("RESULTS"));

        speedSlider.setPreferredSize(new Dimension(100, 35));
        speedSlider.setBackground(BACKGROUND);

        secondRow.add(playButton);
        secondRow.add(pauseButton);
        secondRow.add(stepButton);
        secondRow.add(pathButton);
        secondRow.add(makeLabel("Speed:"));
        secondRow.add(speedSlider);
        secondRow.add(resultsButton);

        controls.add(firstRow);
        controls.add(secondRow);

        panel.add(controls, BorderLayout.SOUTH);
        return panel;
    }

  
    JPanel createResultsScreen() {
        JPanel panel = makeScreen("Search Results");

        JPanel information = new JPanel(new GridLayout(4, 1, 20, 20));
        information.setBackground(PANEL);
        information.setBorder(BorderFactory.createEmptyBorder(60, 100, 60, 100));

        statusLabel.setFont(new Font("Arial", Font.BOLD, 24));
        statusLabel.setForeground(GREEN);

        visitedLabel.setFont(new Font("Arial", Font.PLAIN, 20));
        timeLabel.setFont(new Font("Arial", Font.PLAIN, 20));
        pathLabel.setFont(new Font("Arial", Font.PLAIN, 20));

        visitedLabel.setForeground(DARK);
        timeLabel.setForeground(DARK);
        pathLabel.setForeground(DARK);

        information.add(statusLabel);
        information.add(visitedLabel);
        information.add(timeLabel);
        information.add(pathLabel);

        panel.add(information, BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        buttons.setBackground(BACKGROUND);

        JButton mazeButton = makeButton("Back to Maze");
        mazeButton.addActionListener(e -> showScreen("MAZE"));

        JButton comparisonButton = makeButton("Compare Algorithms");
        comparisonButton.addActionListener(e -> showScreen("COMPARISON"));

        JButton homeButton = makeButton("Home");
        homeButton.addActionListener(e -> showScreen("HOME"));

        buttons.add(mazeButton);
        buttons.add(comparisonButton);
        buttons.add(homeButton);

        panel.add(buttons, BorderLayout.SOUTH);
        return panel;
    }

    
    JPanel createComparisonScreen() {
        JPanel panel = makeScreen("Algorithm Comparison");

        String[] columns = {
                "Algorithm", "Visited Nodes", "Time (ms)", "Path Length", "Result"
        };

        Object[][] data = {
                {"BFS", "-", "-", "-", "-"},
                {"DFS", "-", "-", "-", "-"},
                {"A*", "-", "-", "-", "-"}
        };

        comparisonTable = new JTable(new DefaultTableModel(data, columns));
        comparisonTable.setRowHeight(40);
        comparisonTable.setFont(new Font("Arial", Font.PLAIN, 15));
        comparisonTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 14));

        panel.add(new JScrollPane(comparisonTable), BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        buttons.setBackground(BACKGROUND);

        JButton compareButton = makeButton("Run Comparison");
        compareButton.addActionListener(e -> runComparison());

        JButton mazeButton = makeButton("Back to Maze");
        mazeButton.addActionListener(e -> showScreen("MAZE"));

        JButton homeButton = makeButton("Home");
        homeButton.addActionListener(e -> showScreen("HOME"));

        buttons.add(compareButton);
        buttons.add(mazeButton);
        buttons.add(homeButton);

        panel.add(buttons, BorderLayout.SOUTH);
        return panel;
    }

  
    JPanel createSettingsScreen() {
        JPanel panel = makeScreen("Maze Settings");

        JPanel settings = new JPanel(new GridLayout(5, 2, 15, 20));
        settings.setBackground(PANEL);
        settings.setBorder(BorderFactory.createEmptyBorder(80, 150, 80, 150));

        sizeBox = new JComboBox<>(new String[]{"10", "15", "20", "25", "30"});
        difficultyBox = new JComboBox<>(new String[]{"Easy", "Medium", "Hard"});

        styleComboBox(sizeBox);
        styleComboBox(difficultyBox);

        settings.add(makeLabel("Maze Size:"));
        settings.add(sizeBox);

        settings.add(makeLabel("Difficulty:"));
        settings.add(difficultyBox);

        JButton generateButton = makeButton("Apply Settings");
        generateButton.addActionListener(e -> applySettings());

        JButton backButton = makeButton("Back to Maze");
        backButton.addActionListener(e -> showScreen("MAZE"));

        settings.add(generateButton);
        settings.add(backButton);

        panel.add(settings, BorderLayout.CENTER);
        return panel;
    }

    JPanel createHelpScreen() {
        JPanel panel = makeScreen("Help and About");

        JTextArea information = new JTextArea(
                "HOW TO USE THE MAZE SOLVER\n\n"
                + "1. Open the Maze Solver screen.\n"
                + "2. Click empty cells to add or remove walls.\n"
                + "3. Choose BFS, DFS or A*.\n"
                + "4. Click Run Search.\n"
                + "5. Use Play, Pause or Next Step to watch the search.\n"
                + "6. Click Show Final Path to display the solution.\n"
                + "7. Open Results to see the search statistics.\n\n"
                + "MAZE COLORS\n\n"
                + "Light gray = Empty cell\n"
                + "Dark gray = Wall\n"
                + "Green = Starting point\n"
                + "Red = Destination\n"
                + "Blue = Visited cell\n"
                + "Yellow = Final path\n\n"
                + "SEARCH ALGORITHMS\n\n"
                + "BFS: Explores the maze level by level.\n"
                + "DFS: Explores one direction deeply before backtracking.\n"
                + "A*: Uses distance and a heuristic to find a path.\n\n"
                + "ABOUT THIS PROJECT\n\n"
                + "This project demonstrates three AI search algorithms "

                + " and This application is developed using Java Swing."
        );

        information.setEditable(false);
        information.setLineWrap(true);
        information.setWrapStyleWord(true);
        information.setFont(new Font("Arial", Font.PLAIN, 16));
        information.setForeground(DARK);
        information.setBackground(PANEL);
        information.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        panel.add(new JScrollPane(information), BorderLayout.CENTER);

        JButton homeButton = makeButton("Home");
        homeButton.addActionListener(e -> showScreen("HOME"));

        panel.add(homeButton, BorderLayout.SOUTH);
        return panel;
    }

   
    void generateMaze(int newRows, int newCols, int density) {
        rows = newRows;
        cols = newCols;
        maze = new int[rows][cols];

        Random random = new Random();

        start = new Point(0, 0);
        goal = new Point(rows - 1, cols - 1);

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                maze[r][c] = random.nextInt(100) < density
                        ? WALL_CELL : EMPTY;
            }
        }

        maze[start.x][start.y] = EMPTY;
        maze[goal.x][goal.y] = EMPTY;

        result = null;
        animationIndex = 0;

        if (animationTimer != null) {
            animationTimer.stop();
        }

        if (mazePanel != null) {
            mazePanel.repaint();
        }
    }

    void clearMaze() {
        for (int r = 0; r < rows; r++) {
            Arrays.fill(maze[r], EMPTY);
        }

        result = null;
        animationIndex = 0;

        if (animationTimer != null) {
            animationTimer.stop();
        }
    }

    void applySettings() {
        int size = Integer.parseInt(sizeBox.getSelectedItem().toString());
        String difficulty = difficultyBox.getSelectedItem().toString();

        int density;
        if (difficulty.equals("Easy")) {
            density = 10;
        } else if (difficulty.equals("Medium")) {
            density = 25;
        } else {
            density = 40;
        }

        generateMaze(size, size, density);
        mazePanel.revalidate();
        mazePanel.repaint();
        showScreen("MAZE");
    }

   
    class MazePanel extends JPanel {
        MazePanel() {
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(500, 500));
            setMinimumSize(new Dimension(300, 300));
            setBorder(BorderFactory.createLineBorder(DARK, 2));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    if (getWidth() <= 0 || getHeight() <= 0) {
                        return;
                    }

                    int c = e.getX() * cols / getWidth();
                    int r = e.getY() * rows / getHeight();

                    if (r < 0 || r >= rows || c < 0 || c >= cols) {
                        return;
                    }

                    Point clicked = new Point(r, c);
                    if (clicked.equals(start) || clicked.equals(goal)) {
                        return;
                    }

                    maze[r][c] = maze[r][c] == WALL_CELL
                            ? EMPTY : WALL_CELL;

                    result = null;
                    animationIndex = 0;

                    if (animationTimer != null) {
                        animationTimer.stop();
                    }

                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Set<Point> visitedCells = new HashSet<>();
            Set<Point> pathCells = new HashSet<>();

            if (result != null) {
                int limit = Math.min(animationIndex, result.steps.size());

                for (int i = 0; i < limit; i++) {
                    visitedCells.add(result.steps.get(i));
                }

                if (animationIndex >= result.steps.size()) {
                    pathCells.addAll(result.path);
                }
            }

            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    Point p = new Point(r, c);

                    int x = c * getWidth() / cols;
                    int y = r * getHeight() / rows;
                    int nextX = (c + 1) * getWidth() / cols;
                    int nextY = (r + 1) * getHeight() / rows;
                    int cellWidth = nextX - x;
                    int cellHeight = nextY - y;

                    g.setColor(new Color(241, 245, 249));

                    if (maze[r][c] == WALL_CELL) {
                        g.setColor(WALL);
                    }
                    if (visitedCells.contains(p)) {
                        g.setColor(VISITED);
                    }
                    if (pathCells.contains(p)) {
                        g.setColor(PATH);
                    }
                    if (p.equals(start)) {
                        g.setColor(GREEN);
                    }
                    if (p.equals(goal)) {
                        g.setColor(RED);
                    }

                    g.fillRect(x, y, cellWidth, cellHeight);
                    g.setColor(GRID);
                    g.drawRect(x, y, cellWidth, cellHeight);
                }
            }
        }
    }

  
    static class SearchResult {
        boolean found = false;
        int visited = 0;
        long time = 0;

        java.util.List<Point> path = new ArrayList<>();
        java.util.List<Point> steps = new ArrayList<>();
    }

    static class Node {
        Point point;
        int cost;
        int priority;

        Node(Point point, int cost, int priority) {
            this.point = point;
            this.cost = cost;
            this.priority = priority;
        }
    }

   
    SearchResult search(String algorithm) {
        SearchResult answer = new SearchResult();
        long startTime = System.nanoTime();

        if (maze[start.x][start.y] == WALL_CELL
                || maze[goal.x][goal.y] == WALL_CELL) {
            answer.time = (System.nanoTime() - startTime) / 1_000_000;
            return answer;
        }

        boolean[][] visited = new boolean[rows][cols];
        Point[][] parent = new Point[rows][cols];

        int[][] directions = {
                {-1, 0},
                {1, 0},
                {0, -1},
                {0, 1}
        };

        Deque<Node> queue = new ArrayDeque<>();
        PriorityQueue<Node> priorityQueue = new PriorityQueue<>(
                Comparator.comparingInt(n -> n.priority));

        Node first = new Node(new Point(start), 0, 0);

        if (algorithm.equals("A*")) {
            priorityQueue.add(first);
        } else {
            queue.add(first);
        }

        visited[start.x][start.y] = true;

        while (algorithm.equals("A*")
                ? !priorityQueue.isEmpty() : !queue.isEmpty()) {

            Node current;
            if (algorithm.equals("A*")) {
                current = priorityQueue.poll();
            } else if (algorithm.equals("DFS")) {
                current = queue.pollLast();
            } else {
                current = queue.pollFirst();
            }

            Point p = current.point;
            answer.visited++;
            answer.steps.add(new Point(p));

            if (p.equals(goal)) {
                answer.found = true;
                break;
            }

            for (int[] direction : directions) {
                int nr = p.x + direction[0];
                int nc = p.y + direction[1];

                if (nr < 0 || nr >= rows || nc < 0 || nc >= cols) {
                    continue;
                }

                if (maze[nr][nc] == WALL_CELL || visited[nr][nc]) {
                    continue;
                }

                visited[nr][nc] = true;
                parent[nr][nc] = p;

                int newCost = current.cost + 1;
                int heuristic = Math.abs(nr - goal.x)
                        + Math.abs(nc - goal.y);
                int priority = algorithm.equals("A*")
                        ? newCost + heuristic : newCost;

                Node next = new Node(
                        new Point(nr, nc), newCost, priority);

                if (algorithm.equals("A*")) {
                    priorityQueue.add(next);
                } else {
                    queue.addLast(next);
                }
            }
        }

        if (answer.found) {
            Point current = new Point(goal);

            while (current != null) {
                answer.path.add(new Point(current));
                current = parent[current.x][current.y];
            }

            Collections.reverse(answer.path);
        }

        answer.time = (System.nanoTime() - startTime) / 1_000_000;
        return answer;
    }

    
    void solveMaze() {
        if (animationTimer != null) {
            animationTimer.stop();
        }

        result = search(selectedAlgorithm);
        animationIndex = 0;

        visitedLabel.setText("Visited nodes: " + result.visited);
        timeLabel.setText("Execution time: " + result.time + " ms");
        pathLabel.setText(
                "Path length: " + (result.found ? result.path.size() - 1 : 0));

        statusLabel.setText(
                result.found ? "Solution Found!" : "No Solution Exists");
        statusLabel.setForeground(result.found ? GREEN : RED);

        mazePanel.repaint();
    }

    
    void startAnimation() {
        if (result == null) {
            JOptionPane.showMessageDialog(this, "Run a search first.");
            return;
        }

        if (animationTimer != null) {
            animationTimer.stop();
        }

        int delay = Math.max(20, 500 / speedSlider.getValue());
        animationTimer = new javax.swing.Timer(delay, e -> nextStep());
        animationTimer.start();
    }

    void nextStep() {
        if (result == null) {
            return;
        }

        if (animationIndex < result.steps.size()) {
            animationIndex++;
            mazePanel.repaint();
        } else if (animationTimer != null) {
            animationTimer.stop();
        }
    }

  
    void runComparison() {
        String[] algorithms = {"BFS", "DFS", "A*"};
        Object[][] data = new Object[3][5];

        for (int i = 0; i < algorithms.length; i++) {
            SearchResult r = search(algorithms[i]);

            data[i][0] = algorithms[i];
            data[i][1] = r.visited;
            data[i][2] = r.time;
            data[i][3] = r.found ? r.path.size() - 1 : "-";
            data[i][4] = r.found ? "Found" : "No Path";
        }

        comparisonTable.setModel(new DefaultTableModel(
                data,
                new String[]{
                        "Algorithm", "Visited Nodes", "Time (ms)",
                        "Path Length", "Result"
                }));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(
                        UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }

            MazeSolverApp app = new MazeSolverApp();
            app.setVisible(true);
        });
    }
}