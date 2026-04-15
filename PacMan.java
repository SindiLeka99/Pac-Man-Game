import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class PacMan extends JFrame {
    public PacMan() {
        setTitle("Pac-Man");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        add(new GamePanel());
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    public static void main(String[] args) {
        new PacMan();
    }
}

class GamePanel extends JPanel implements ActionListener, KeyListener {

    static final int TILE  = 20;   
    static final int COLS  = 21;
    static final int ROWS  = 21;

    int[][] map = {
        {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1},
        {1,0,0,0,0,0,0,0,0,0,1,0,0,0,0,0,0,0,0,0,1},
        {1,0,1,1,0,1,1,1,0,1,1,1,0,1,1,1,0,1,1,0,1},
        {1,0,1,1,0,1,1,1,0,1,1,1,0,1,1,1,0,1,1,0,1},
        {1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1},
        {1,0,1,1,0,1,0,1,1,1,1,1,1,1,0,1,0,1,1,0,1},
        {1,0,0,0,0,1,0,0,0,0,1,0,0,0,0,1,0,0,0,0,1},
        {1,1,1,1,0,1,1,1,2,2,1,2,2,1,1,1,0,1,1,1,1},
        {1,1,1,1,0,1,2,2,2,2,2,2,2,2,1,0,1,1,1,1,1},
        {1,1,1,1,0,1,2,1,1,2,2,1,1,2,1,0,1,1,1,1,1},
        {2,2,2,2,0,2,2,1,2,2,2,2,1,2,2,0,2,2,2,2,2},
        {1,1,1,1,0,1,2,1,1,1,1,1,1,2,1,0,1,1,1,1,1},
        {1,1,1,1,0,1,2,2,2,2,2,2,2,2,1,0,1,1,1,1,1},
        {1,1,1,1,0,1,2,2,1,1,1,1,2,2,1,0,1,1,1,1,1},
        {1,0,0,0,0,0,0,0,0,0,1,0,0,0,0,0,0,0,0,0,1},
        {1,0,1,1,0,1,1,1,0,1,1,1,0,1,1,1,0,1,1,0,1},
        {1,0,0,1,0,0,0,0,0,0,2,0,0,0,0,0,0,1,0,0,1},
        {1,1,0,1,0,1,0,1,1,1,1,1,1,1,0,1,0,1,0,1,1},
        {1,0,0,0,0,1,0,0,0,0,1,0,0,0,0,1,0,0,0,0,1},
        {1,0,1,1,1,1,1,1,0,1,1,1,0,1,1,1,1,1,1,0,1},
        {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1}
    };

    int px = 10, py = 16;       
    int pdx = 0, pdy = 0;       
    int nextDx = 0, nextDy = 0; 
    int mouthAngle = 45;       
    boolean mouthOpen = true;

    int[][] ghosts = {{9,8},{10,8},{11,8},{10,9}};
    int[][] ghostDir = {{1,0},{-1,0},{0,1},{0,-1}};
    Color[] ghostColors = {Color.RED, Color.PINK, Color.CYAN, Color.ORANGE};

    int score = 0;
    int totalDots = 0;
    int dotsEaten = 0;
    boolean gameOver = false;
    boolean won = false;

    Timer timer;

    GamePanel() {
        setPreferredSize(new Dimension(COLS * TILE, ROWS * TILE + 40));
        setBackground(Color.BLACK);
        addKeyListener(this);
        setFocusable(true);

        for (int[] row : map)
            for (int cell : row)
                if (cell == 0) totalDots++;

        timer = new Timer(150, this);
        timer.start();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!gameOver) {
            movePacMan();
            moveGhosts();
            checkCollision();
            animateMouth();
        }
        repaint();
    }

    void movePacMan() {

        int nx = px + nextDx;
        int ny = py + nextDy;
        if (inBounds(nx, ny) && map[ny][nx] != 1) {
            pdx = nextDx; pdy = nextDy;
        }
        nx = px + pdx; ny = py + pdy;
        if (inBounds(nx, ny) && map[ny][nx] != 1) {
            px = nx; py = ny;
            if (map[py][px] == 0) { // eat dot
                map[py][px] = 2;
                score += 10;
                dotsEaten++;
                if (dotsEaten >= totalDots) won = gameOver = true;
            }
        }
    }

    void moveGhosts() {
        int[][] dirs = {{1,0},{-1,0},{0,1},{0,-1}};
        for (int i = 0; i < ghosts.length; i++) {
            int gx = ghosts[i][0], gy = ghosts[i][1];
            int dx = ghostDir[i][0], dy = ghostDir[i][1];
            int nx = gx + dx, ny = gy + dy;

            if (!inBounds(nx, ny) || map[ny][nx] == 1) {
                // Pick a random valid direction
                java.util.List<int[]> options = new java.util.ArrayList<>();
                for (int[] d : dirs)
                    if (inBounds(gx+d[0], gy+d[1]) && map[gy+d[1]][gx+d[0]] != 1)
                        options.add(d);
                if (!options.isEmpty()) {
                    int[] chosen = options.get((int)(Math.random() * options.size()));
                    ghostDir[i] = chosen;
                    ghosts[i][0] += chosen[0];
                    ghosts[i][1] += chosen[1];
                }
            } else {
                ghosts[i][0] = nx;
                ghosts[i][1] = ny;
            }
        }
    }

    void checkCollision() {
        for (int[] g : ghosts)
            if (g[0] == px && g[1] == py) { gameOver = true; won = false; }
    }

    void animateMouth() {
        if (mouthOpen) { mouthAngle -= 10; if (mouthAngle <= 5)  mouthOpen = false; }
        else           { mouthAngle += 10; if (mouthAngle >= 45) mouthOpen = true;  }
    }

    boolean inBounds(int x, int y) {
        return x >= 0 && y >= 0 && x < COLS && y < ROWS;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        drawMaze(g);
        drawDots(g);
        drawGhosts(g);
        drawPacMan(g);
        drawHUD(g);
        if (gameOver) drawEndScreen(g);
    }

    void drawMaze(Graphics g) {
        g.setColor(new Color(0, 0, 180));
        for (int r = 0; r < ROWS; r++)
            for (int c = 0; c < COLS; c++)
                if (map[r][c] == 1)
                    g.fillRect(c * TILE, r * TILE, TILE, TILE);
    }

    void drawDots(Graphics g) {
        g.setColor(Color.WHITE);
        for (int r = 0; r < ROWS; r++)
            for (int c = 0; c < COLS; c++)
                if (map[r][c] == 0)
                    g.fillOval(c * TILE + 8, r * TILE + 8, 4, 4);
    }

    void drawPacMan(Graphics g) {
        int x = px * TILE, y = py * TILE;
        g.setColor(Color.YELLOW);
        // Rotate mouth based on direction
        int startAngle = mouthAngle;
        if      (pdx ==  1) startAngle = mouthAngle;
        else if (pdx == -1) startAngle = 180 + mouthAngle;
        else if (pdy == -1) startAngle = 90  + mouthAngle;
        else if (pdy ==  1) startAngle = 270 + mouthAngle;
        g.fillArc(x+1, y+1, TILE-2, TILE-2, startAngle, 360 - 2*mouthAngle);
    }

    void drawGhosts(Graphics g) {
        for (int i = 0; i < ghosts.length; i++) {
            int gx = ghosts[i][0] * TILE, gy = ghosts[i][1] * TILE;
            g.setColor(ghostColors[i]);
            // Body (rounded top)
            g.fillArc(gx+1, gy+1, TILE-2, TILE-2, 0, 180);
            g.fillRect(gx+1, gy+TILE/2, TILE-2, TILE/2 - 1);
            // Eyes
            g.setColor(Color.WHITE);
            g.fillOval(gx+4,  gy+5, 5, 5);
            g.fillOval(gx+11, gy+5, 5, 5);
            g.setColor(Color.BLUE);
            g.fillOval(gx+5,  gy+6, 3, 3);
            g.fillOval(gx+12, gy+6, 3, 3);
        }
    }

    void drawHUD(Graphics g) {
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 14));
        g.drawString("Score: " + score, 10, ROWS * TILE + 25);
        g.drawString("Dots left: " + (totalDots - dotsEaten), 150, ROWS * TILE + 25);
    }

    void drawEndScreen(Graphics g) {
        g.setColor(new Color(0, 0, 0, 160));
        g.fillRect(0, 0, getWidth(), ROWS * TILE);
        g.setFont(new Font("Arial", Font.BOLD, 30));
        g.setColor(won ? Color.YELLOW : Color.RED);
        String msg = won ? "YOU WIN!" : "GAME OVER";
        g.drawString(msg, COLS * TILE / 2 - 70, ROWS * TILE / 2 - 10);
        g.setFont(new Font("Arial", Font.PLAIN, 16));
        g.setColor(Color.WHITE);
        g.drawString("Score: " + score + "  |  Press R to restart", COLS * TILE / 2 - 110, ROWS * TILE / 2 + 25);
    }

    @Override public void keyPressed(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_LEFT:  nextDx = -1; nextDy = 0; break;
            case KeyEvent.VK_RIGHT: nextDx =  1; nextDy = 0; break;
            case KeyEvent.VK_UP:    nextDx =  0; nextDy =-1; break;
            case KeyEvent.VK_DOWN:  nextDx =  0; nextDy = 1; break;
            case KeyEvent.VK_R:     resetGame(); break;
        }
    }
    @Override public void keyReleased(KeyEvent e) {}
    @Override public void keyTyped(KeyEvent e) {}

    void resetGame() {

        int[][] fresh = {
            {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1},
            {1,0,0,0,0,0,0,0,0,0,1,0,0,0,0,0,0,0,0,0,1},
            {1,0,1,1,0,1,1,1,0,1,1,1,0,1,1,1,0,1,1,0,1},
            {1,0,1,1,0,1,1,1,0,1,1,1,0,1,1,1,0,1,1,0,1},
            {1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1},
            {1,0,1,1,0,1,0,1,1,1,1,1,1,1,0,1,0,1,1,0,1},
            {1,0,0,0,0,1,0,0,0,0,1,0,0,0,0,1,0,0,0,0,1},
            {1,1,1,1,0,1,1,1,2,2,1,2,2,1,1,1,0,1,1,1,1},
            {1,1,1,1,0,1,2,2,2,2,2,2,2,2,1,0,1,1,1,1,1},
            {1,1,1,1,0,1,2,1,1,2,2,1,1,2,1,0,1,1,1,1,1},
            {2,2,2,2,0,2,2,1,2,2,2,2,1,2,2,0,2,2,2,2,2},
            {1,1,1,1,0,1,2,1,1,1,1,1,1,2,1,0,1,1,1,1,1},
            {1,1,1,1,0,1,2,2,2,2,2,2,2,2,1,0,1,1,1,1,1},
            {1,1,1,1,0,1,2,2,1,1,1,1,2,2,1,0,1,1,1,1,1},
            {1,0,0,0,0,0,0,0,0,0,1,0,0,0,0,0,0,0,0,0,1},
            {1,0,1,1,0,1,1,1,0,1,1,1,0,1,1,1,0,1,1,0,1},
            {1,0,0,1,0,0,0,0,0,0,2,0,0,0,0,0,0,1,0,0,1},
            {1,1,0,1,0,1,0,1,1,1,1,1,1,1,0,1,0,1,0,1,1},
            {1,0,0,0,0,1,0,0,0,0,1,0,0,0,0,1,0,0,0,0,1},
            {1,0,1,1,1,1,1,1,0,1,1,1,0,1,1,1,1,1,1,0,1},
            {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1}
        };
        for (int r = 0; r < ROWS; r++)
            map[r] = fresh[r].clone();

        px = 10; py = 16; pdx = 0; pdy = 0; nextDx = 0; nextDy = 0;
        ghosts    = new int[][]{{9,8},{10,8},{11,8},{10,9}};
        ghostDir  = new int[][]{{1,0},{-1,0},{0,1},{0,-1}};
        score     = 0; dotsEaten = 0;
        totalDots = 0;
        for (int[] row : map) for (int cell : row) if (cell == 0) totalDots++;
        gameOver  = false; won = false;
    }
}