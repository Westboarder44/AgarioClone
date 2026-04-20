import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.*;
import java.util.List;

public class Agario extends JPanel implements KeyListener, MouseListener, MouseMotionListener {

    // Preferred size of the game window
    private final int PREF_WIDTH = 1600, PREF_HEIGHT = 900;

    // runtime window size (updated each loop)
    private int screenW = PREF_WIDTH, screenH = PREF_HEIGHT;

    // player
    private int playerX = PREF_WIDTH/2, playerY = PREF_HEIGHT/2;
    private int playerSize = 25;
    private boolean up, down, left, right;
    private int mouseX = PREF_WIDTH/2, mouseY = PREF_HEIGHT/2;
    private boolean mouseDown = false;

    // collections
    private final List<Food> foodList = new ArrayList<>();
    private final List<Virus> virusList = new ArrayList<>();
    private final List<Enemy> enemyList = new ArrayList<>();

    // gamestate
    private boolean gameOver = false;
    private int score = 0;
    private boolean titleScreen = true;
    private boolean paused = false;
    private String notifyMessage = "";

    private final Random rnd = new Random();

    public Agario() {
        setPreferredSize(new Dimension(PREF_WIDTH, PREF_HEIGHT));
        setBackground(Color.BLACK);

        JFrame frame = new JFrame("Agario clone");
        frame.add(this);
        frame.pack();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.addKeyListener(this);
        frame.addMouseMotionListener(this);
        frame.addMouseListener(this);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        // spawn initial food and viruses

        // game loops
        new javax.swing.Timer(16, e -> gameLoop()).start();
        new javax.swing.Timer(1000, e -> { for (int i = 0; i < 5; i++) { spawnFood(); } }).start();
        new javax.swing.Timer(5000, e -> spawnVirus()).start();
    }

    private void gameLoop() {
        // keep screen size in sync with window (map adapts)
        screenW = Math.max(200, getWidth());
        screenH = Math.max(200, getHeight());

        if (titleScreen) { repaint(); return; }
        if (gameOver) { repaint(); return; }

        // player movement
        double vx = 0, vy = 0;
        if (up) vy -= 1;
        if (down) vy += 1;
        if (left) vx -= 1;
        if (right) vx += 1;
        double len = Math.sqrt(vx * vx + vy * vy);
        double speed = 5; //2.2 * Math.pow(playerSize, -0.439);
        if (len > 0) {
            vx = vx / len * speed;
            vy = vy / len * speed;
            int nextX = playerX + (int)vx;
            int nextY = playerY + (int)vy;
            Rectangle nextPos = new Rectangle(nextX - playerSize / 2, nextY - playerSize / 2, playerSize, playerSize);
            boolean collides = false;
            if (!collides) {playerX = nextX;playerY = nextY;}
        }
        playerX = Math.max(playerSize / 2, Math.min(screenW - playerSize / 2, playerX));
        playerY = Math.max(playerSize / 2, Math.min(screenH - playerSize / 2, playerY));

        Iterator<Food> foodIter = foodList.iterator();
        while (foodIter.hasNext()) {
            Food f = foodIter.next();
            double dx = playerX - f.x;
            double dy = playerY - f.y;
            double distance = Math.sqrt(dx * dx + dy * dy);
            if (distance < playerSize / 2.0 + f.size / 2.0) {
                foodIter.remove();
                score++;
                playerSize += 1;
                break;
            }
        }

        Iterator<Virus> virusIter = virusList.iterator();
        while (virusIter.hasNext()) {
            Virus v = virusIter.next();
            double dx = playerX - v.x;
            double dy = playerY - v.y;
            double distance = Math.sqrt(dx * dx + dy * dy);
            if (distance < playerSize / 2.0 + v.size / 2.0) {
                // gameOver = true;
                // notifyMessage = "You were eaten by a virus! Final score: " + score;
                break;
            }
        }

        Iterator<Enemy> enemyIter = enemyList.iterator();
        while (enemyIter.hasNext()) {
            Enemy en = enemyIter.next();
            if (en.getBounds().intersects(new Rectangle(playerX - playerSize / 2, playerY - playerSize / 2, playerSize, playerSize))) {
                if (playerSize > en.size) {
                    enemyIter.remove();
                    score += en.size / 2;
                    playerSize += en.size / 2;
                } else {
                    gameOver = true;
                    notifyMessage = "You were eaten by an enemy! Final score: " + score;
                    break;
                }
            }
        }

        repaint();
    }

    @Override public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (titleScreen) {
            g2.setColor(Color.WHITE);
            g2.setFont(g2.getFont().deriveFont(Font.BOLD, 48f));
            String txt = "Agario";
            int tw = g2.getFontMetrics().stringWidth(txt);
            g2.drawString(txt, screenW / 2 - tw / 2, screenH / 2 - 50);
            g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 20f));
            String start = "Press SPACE to Start";
            g2.drawString(start, screenW / 2 - g2.getFontMetrics().stringWidth(start) / 2, screenH / 2 + 10);

            String help = "Use WASD or mouse to move, avoid viruses and enemies, eat food to grow!";
            g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 16f));
            g2.drawString(help, screenW / 2 - g2.getFontMetrics().stringWidth(help) / 2, screenH / 2 + 40);
            return;
        }
        drawNeonCirc(g2, playerX, playerY, playerSize, Color.GREEN, 3);
        for (Enemy en : enemyList) en.draw(g2);
        for (Food f : foodList) f.draw(g2);
        for (Virus v : virusList) v.draw(g2);
        drawHUD(g2);
        if (gameOver) {
            g2.setColor(new Color(255, 255, 255, 200));
            g2.setFont(g2.getFont().deriveFont(Font.BOLD, 36f));
            String txt = "GAME OVER";
            int tw = g2.getFontMetrics().stringWidth(txt);
            g2.drawString(txt, screenW / 2 - tw / 2, screenH / 2);

            g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 24f));
            String restart = "Press SPACE to Restart";
            g2.drawString(restart, screenW / 2 - g2.getFontMetrics().stringWidth(restart) / 2, screenH / 2 + 40);
        }

        if (paused) {
            this.addMouseMotionListener(this);
            this.addMouseListener(this);
            // dark overlay
            g2.setColor(new Color(0, 0, 0, 160));
            g2.fillRect(0, 0, screenW, screenH);

            // menu box
            int boxW = 360, boxH = 260;
            int bx = screenW / 2 - boxW / 2;
            int by = screenH / 2 - boxH / 2;
            g2.setColor(new Color(30, 30, 30, 220));
            g2.fillRoundRect(bx, by, boxW, boxH, 14, 14);
            g2.setColor(Color.WHITE);
            g2.setFont(g2.getFont().deriveFont(Font.BOLD, 28f));
            String title = "PAUSED";
            int tw = g2.getFontMetrics().stringWidth(title);
            g2.drawString(title, screenW / 2 - tw / 2, by + 45);

            // buttons
            int bw = 220, bh = 40;
            int bxBtn = screenW / 2 - bw / 2;
            int startY = by + 80;
            String[] labels = {"Continue", "Restart", "Quit"};
            for (int i = 0; i < labels.length; i++) {
                int byBtn = startY + i * 60;
                // hover effect
                if (rectContainsPoint(bxBtn, byBtn, bw, bh, mouseX, mouseY)) g2.setColor(new Color(200, 200, 200));
                else g2.setColor(new Color(120, 120, 120));
                g2.fillRoundRect(bxBtn, byBtn, bw, bh, 10, 10);
                g2.setColor(Color.BLACK);
                g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 20f));
                int lw = g2.getFontMetrics().stringWidth(labels[i]);
                g2.drawString(labels[i], bxBtn + bw / 2 - lw / 2, byBtn + bh / 2 + 7);
            }
        } else {
            this.removeMouseMotionListener(this);
            this.removeMouseListener(this);
        }
    }

    private void drawHUD(Graphics2D g2) {
        // panel backround
        g2.setColor(new Color(0, 0, 0, 150));
        g2.fillRoundRect(6, 6, 260, 260, 10, 10);

        g2.setColor(Color.WHITE);
        g2.drawString("Score: " + score, 20, 30);
        g2.drawString("Size: " + playerSize, 20, 50);
    }

    private void drawNeonCirc(Graphics2D g2, int x, int y, int diameter, Color base, int stroke) {
    g2.setColor(new Color(base.getRed(), base.getGreen(), base.getBlue(), 120));
    g2.fillOval(x - diameter / 2, y - diameter / 2, diameter, diameter);
    g2.setStroke(new BasicStroke(stroke));
    g2.setColor(base);
    g2.drawOval(x - diameter / 2, y - diameter / 2, diameter, diameter);
    g2.setStroke(new BasicStroke(1));
}

private boolean circleContainsPoint(int cx, int cy, int radius, double px, double py) {
    double dx = px - cx;
    double dy = py - cy;
    return dx * dx + dy * dy <= radius * radius;
}

    private boolean rectContainsPoint(int rx, int ry, int rw, int rh, double px, double py) {
        return px >= rx && px <= rx + rw && py >= ry && py <= ry + rh;
    }

    @Override public void keyTyped(java.awt.event.KeyEvent e) {

    }
    @Override
    public void keyPressed(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_W:
                up = true;
                break;
            case KeyEvent.VK_S:
                down = true;
                break;
            case KeyEvent.VK_A:
                left = true;
                break;
            case KeyEvent.VK_D:
                right = true;
                break;

            case KeyEvent.VK_ESCAPE:
                paused = !paused;
                break;

            case KeyEvent.VK_SPACE:
                if (titleScreen) {
                    titleScreen = false;
                    gameOver = false;
                    restartGame();
                    break;
                }
                if (gameOver) {
                    restartGame();
                    break;
                }
                break;
        }
    }
    @Override public void keyReleased(KeyEvent e) { switch (e.getKeyCode()) { case KeyEvent.VK_W: up = false; break; case KeyEvent.VK_S: down = false; break; case KeyEvent.VK_A: left = false; break; case KeyEvent.VK_D: right = false; break; } }
    @Override public void mouseMoved(MouseEvent e) { mouseX = e.getX(); mouseY = e.getY(); }
    @Override public void mouseDragged(MouseEvent e) { mouseMoved(e); }
    @Override public void mouseClicked(java.awt.event.MouseEvent e) {

    }
    @Override
    public void mousePressed(MouseEvent e) {
        mouseDown = true;
        // If paused, handle pause menu button clicks
        if (paused) {
            int boxW = 360, boxH = 260;
            int bx = screenW / 2 - boxW / 2;
            int by = screenH / 2 - boxH / 2;
            int bw = 220, bh = 40;
            int bxBtn = screenW / 2 - bw / 2;
            int startY = by + 80;
            int px = e.getX();
            int py = e.getY();
            if (rectContainsPoint(bxBtn, startY, bw, bh, px, py)) {
                paused = false;
                return;
            } // continue
            if (rectContainsPoint(bxBtn, startY + 60, bw, bh, px, py)) {
                paused = false;
                restartGame();
                return;
            } // restart
            if (rectContainsPoint(bxBtn, startY + 120, bw, bh, px, py)) {
                System.exit(0);
                return;
            } // quit
            return;
        }
    }
    @Override public void mouseReleased(java.awt.event.MouseEvent e) {
        mouseDown = false;
    }
    @Override public void mouseEntered(java.awt.event.MouseEvent e) {

    }
    @Override public void mouseExited(java.awt.event.MouseEvent e) {

    }

    private void restartGame() {
        gameOver = false;
        score = 0;
        playerSize = 25;
        playerX = PREF_WIDTH / 2;
        playerY = PREF_HEIGHT / 2;
        foodList.clear();
        virusList.clear();
        enemyList.clear();
    }

    class Food {
        int x, y;
        final int size = 10;
        Color color;

        Food(int x, int y) {
            this.x = x;
            this.y = y;
            this.color = new Color(rnd.nextInt(256), rnd.nextInt(256), rnd.nextInt(256));
        }

        void draw(Graphics2D g2) {
            g2.setColor(color);
            g2.fillOval(x - size / 2, y - size / 2, size, size);
        }

        Ellipse2D.Double getBounds() {
            return new Ellipse2D.Double(x - size / 2.0, y - size / 2.0, size, size);
        }
    }

    class Virus {
        int x, y;
        final int size = 30;

        Virus(int x, int y) {
            this.x = x;
            this.y = y;
        }

        void draw(Graphics2D g2) {
            g2.setColor(Color.MAGENTA);
            g2.fillOval(x - size / 2, y - size / 2, size, size);
        }

        Ellipse2D.Double getBounds() {
            return new Ellipse2D.Double(x - size / 2.0, y - size / 2.0, size, size);
        }
    }

    class Enemy {
        int x, y;
        int size;
        Color color;

        Enemy(int x, int y, int size) {
            this.x = x;
            this.y = y;
            this.size = size;
            this.color = new Color(rnd.nextInt(256), rnd.nextInt(256), rnd.nextInt(256));
        }

        void draw(Graphics2D g2) {
            g2.setColor(color);
            g2.fillOval(x - size / 2, y - size / 2, size, size);
        }

        Ellipse2D.Double getBounds() {
            return new Ellipse2D.Double(x - size / 2.0, y - size / 2.0, size, size);
        }
    }

    private void spawnFood() {
        int x = rnd.nextInt(screenW);
        int y = rnd.nextInt(screenH);
        foodList.add(new Food(x, y));
    }

    private void spawnVirus() {
        if (virusList.size() >= 5) return; // Limit to 5 viruses on the map

        int x = rnd.nextInt(screenW);
        int y = rnd.nextInt(screenH);
        Virus virus = new Virus(x, y);
        virusList.add(virus);

        // Schedule the virus to decay after 45 seconds
        new javax.swing.Timer(45000, e -> virusList.remove(virus)).start();
    }

    public static void main(String[] args) { SwingUtilities.invokeLater(Agario::new); }
}
