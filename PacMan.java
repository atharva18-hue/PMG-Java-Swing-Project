import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.HashSet;
import java.util.Random;
import java.util.ArrayList;

public class PacMan extends JPanel implements ActionListener, KeyListener {

    @Override
    public void actionPerformed(ActionEvent e) {
        repaint();
        move();

        // Update power-up timer
        if (powerUpActive) {
            powerUpTimer--;
            if (powerUpTimer <= 0) {
                powerUpActive = false;
                restoreGhostImages();
            }
        }

        // Animate pacman mouth
        animationCounter++;
        if (animationCounter % 10 == 0) {
            pacmanMouthOpen = !pacmanMouthOpen;
        }

        if (gameOver) {
            gameLoop.stop();
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {}

    @Override
    public void keyPressed(KeyEvent e) {
        // Pause game
        if (e.getKeyCode() == KeyEvent.VK_SPACE) {
            if (!gameOver) {
                paused = !paused;
                if (paused) {
                    gameLoop.stop();
                } else {
                    gameLoop.start();
                }
            }
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        if (gameOver) {
            loadMap();
            resetPositions();
            lives = 3;
            score = 0;
            level = 1;
            gameOver = false;
            gameSpeed = 50;
            gameLoop.setDelay(gameSpeed);
            gameLoop.start();
        }

        if (paused) return;

        if (e.getKeyCode() == KeyEvent.VK_UP) {
            pacman.updateDirection('U');
        } else if (e.getKeyCode() == KeyEvent.VK_DOWN) {
            pacman.updateDirection('D');
        } else if (e.getKeyCode() == KeyEvent.VK_LEFT) {
            pacman.updateDirection('L');
        } else if (e.getKeyCode() == KeyEvent.VK_RIGHT) {
            pacman.updateDirection('R');
        }

        if (pacman.direction == 'U') {
            pacman.image = pacmanUpImage;
        } else if (pacman.direction == 'D') {
            pacman.image = pacmanDownImage;
        } else if (pacman.direction == 'R') {
            pacman.image = pacmanRightImage;
        } else if (pacman.direction == 'L') {
            pacman.image = pacmanLeftImage;
        }
    }

    class Block {
        int x;
        int y;
        int width;
        int height;
        Image image;
        Image originalImage;

        int startX;
        int startY;

        char direction = 'U';
        int velocityX = 0;
        int velocityY = 0;

        Block(Image image, int x, int y, int width, int height) {
            this.image = image;
            this.originalImage = image;
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.startX = x;
            this.startY = y;
        }

        void updateDirection(char direction) {
            char prevDirection = this.direction;
            this.direction = direction;
            updateVelocity();
            this.x += this.velocityX;
            this.y += this.velocityY;
            for (Block wall : walls) {
                if (collision(this, wall)) {
                    this.x -= this.velocityX;
                    this.y -= this.velocityY;
                    this.direction = prevDirection;
                    updateVelocity();
                }
            }
        }

        void updateVelocity() {
            int speed = tilesSize / 4;
            if (this.direction == 'U') {
                velocityX = 0;
                velocityY = -speed;
            } else if (this.direction == 'D') {
                velocityX = 0;
                velocityY = speed;
            } else if (this.direction == 'R') {
                velocityX = speed;
                velocityY = 0;
            } else if (this.direction == 'L') {
                velocityX = -speed;
                velocityY = 0;
            }
        }

        void reset() {
            this.x = this.startX;
            this.y = this.startY;
        }
    }

    private int rowCount = 21;
    private int colCount = 19;
    private int tilesSize = 32;
    private int boardWidth = colCount * tilesSize;
    private int boardHeight = rowCount * tilesSize;

    private Image wallImage;
    private Image blueGhostImage;
    private Image orangeGhostImage;
    private Image pinkGhostImage;
    private Image redGhostImage;
    private Image scaredGhostImage;

    private Image pacmanUpImage;
    private Image pacmanDownImage;
    private Image pacmanRightImage;
    private Image pacmanLeftImage;

    private String[] tileMap = {
            "XXXXXXXXXXXXXXXXXXX",
            "X        X        X",
            "X XX XXX X XXX XX X",
            "X                 X",
            "X XX X XXXXX X XX X",
            "X    X       X    X",
            "XXXX XXXX XXXX XXXX",
            "OOOX X       X XOOO",
            "XXXX X XXrXX X XXXX",
            "O       bpo       O",
            "XXXX X XXXXX X XXXX",
            "OOOX X       X XOOO",
            "XXXX X XXXXX X XXXX",
            "X        X        X",
            "X XX XXX X XXX XX X",
            "X  X     P     X  X",
            "XX X X XXXXX X X XX",
            "X    X   X   X    X",
            "X XXXXXX X XXXXXX X",
            "X                 X",
            "XXXXXXXXXXXXXXXXXXX"
    };

    HashSet<Block> walls;
    HashSet<Block> foods;
    HashSet<Block> powerUps;
    HashSet<Block> ghosts;
    Block pacman;
    Timer gameLoop;
    char[] directions = {'U', 'D', 'L', 'R'};
    Random random = new Random();

    int score = 0;
    int lives = 3;
    int level = 1;
    int highScore = 0;
    boolean gameOver = false;
    boolean paused = false;

    // Power-up system
    boolean powerUpActive = false;
    int powerUpTimer = 0;
    int powerUpDuration = 150; // frames

    // Animation
    boolean pacmanMouthOpen = true;
    int animationCounter = 0;

    // Game speed
    int gameSpeed = 50;

    // Combo system
    int ghostCombo = 0;
    int comboTimer = 0;

    PacMan() {
        setPreferredSize(new Dimension(boardWidth, boardHeight));
        setBackground(Color.BLACK);
        addKeyListener(this);
        setFocusable(true);

        // Load images (sprites live in the assests/ folder)
        wallImage = new ImageIcon(getClass().getResource("./assests/wall.png")).getImage();
        blueGhostImage = new ImageIcon(getClass().getResource("./assests/blueGhost.png")).getImage();
        orangeGhostImage = new ImageIcon(getClass().getResource("./assests/orangeGhost.png")).getImage();
        pinkGhostImage = new ImageIcon(getClass().getResource("./assests/pinkGhost.png")).getImage();
        redGhostImage = new ImageIcon(getClass().getResource("./assests/redGhost.png")).getImage();

        pacmanUpImage = new ImageIcon(getClass().getResource("./assests/pacmanUp.png")).getImage();
        pacmanDownImage = new ImageIcon(getClass().getResource("./assests/pacmanDown.png")).getImage();
        pacmanLeftImage = new ImageIcon(getClass().getResource("./assests/pacmanLeft.png")).getImage();
        pacmanRightImage = new ImageIcon(getClass().getResource("./assests/pacmanRight.png")).getImage();

        // Scared ghost uses its own sprite (assests/scaredGhost.png)
        scaredGhostImage = new ImageIcon(getClass().getResource("./assests/scaredGhost.png")).getImage();

        loadMap();
        for (Block ghost : ghosts) {
            char newDirection = directions[random.nextInt(4)];
            ghost.updateDirection(newDirection);
        }

        gameLoop = new Timer(gameSpeed, this);
        gameLoop.start();
    }

    public void loadMap() {
        walls = new HashSet<Block>();
        foods = new HashSet<Block>();
        powerUps = new HashSet<Block>();
        ghosts = new HashSet<Block>();

        for (int r = 0; r < rowCount; r++) {
            for (int c = 0; c < colCount; c++) {
                String row = tileMap[r];
                char tileMapChar = row.charAt(c);
                int x = c * tilesSize;
                int y = r * tilesSize;
                if (tileMapChar == 'X') {
                    Block wall = new Block(wallImage, x, y, tilesSize, tilesSize);
                    walls.add(wall);
                } else if (tileMapChar == 'b') {
                    Block ghost = new Block(blueGhostImage, x, y, tilesSize, tilesSize);
                    ghosts.add(ghost);
                } else if (tileMapChar == 'o') {
                    Block ghost = new Block(orangeGhostImage, x, y, tilesSize, tilesSize);
                    ghosts.add(ghost);
                } else if (tileMapChar == 'p') {
                    Block ghost = new Block(pinkGhostImage, x, y, tilesSize, tilesSize);
                    ghosts.add(ghost);
                } else if (tileMapChar == 'r') {
                    Block ghost = new Block(redGhostImage, x, y, tilesSize, tilesSize);
                    ghosts.add(ghost);
                } else if (tileMapChar == 'P') {
                    pacman = new Block(pacmanRightImage, x, y, tilesSize, tilesSize);
                } else if (tileMapChar == ' ') {
                    if (r > 0 && r < rowCount - 1 && c > 0 && c < colCount - 1) {
                        Block food = new Block(null, x + 14, y + 14, 4, 4);
                        foods.add(food);
                    }
                } else if (tileMapChar == 'O') {
                    Block powerUp = new Block(null, x + 10, y + 10, 12, 12);
                    powerUps.add(powerUp);
                }
            }
        }
    }

    public void update() {
        if (pacman == null) return;

        // Move ghosts randomly
        for (Block ghost : ghosts) {
            if (collision(ghost, pacman)) {
                if (powerUpActive) {
                    // Eat ghost
                    ghostCombo++;
                    score += 200 * ghostCombo;
                    ghost.reset();
                } else {
                    lives -= 1;
                    if (lives == 0) {
                        gameOver = true;
                        if (score > highScore) {
                            highScore = score;
                        }
                        return;
                    }
                    resetPositions();
                }
            }

            // Ghost AI: simple random movement, occasionally chase pacman
            if (random.nextInt(100) < 5) { // 5% chance to change direction
                char newDirection = directions[random.nextInt(4)];
                ghost.updateDirection(newDirection);
            }
        }

        // Move pacman
        int newX = pacman.x + pacman.velocityX;
        int newY = pacman.y + pacman.velocityY;
        if (newX < 0 || newX >= boardWidth || newY < 0 || newY >= boardHeight) { continue; }
        pacman.x = newX;
        pacman.y = newY;

        // Check wall collisions for pacman
        for (Block wall : walls) {
            if (collision(pacman, wall)) {
                pacman.x -= pacman.velocityX;
                pacman.y -= pacman.velocityY;
                break;
            }
        }

        // Check food collisions
        checkFood();

        // Check if all food eaten (level complete)
        if (foods.isEmpty() && powerUps.isEmpty()) {
            increaseLevel();
        }
    }

    public void move() {
        if (gameOver || paused || pacman == null) {
            return;
        }

        // Update ghost positions
        for (Block ghost : ghosts) {
            ghost.x += ghost.velocityX;
            ghost.y += ghost.velocityY;
            for (Block wall : walls) {
                if (collision(ghost, wall)) {
                    ghost.x -= ghost.velocityX;
                    ghost.y -= ghost.velocityY;
                    char newDirection = directions[random.nextInt(4)];
                    ghost.updateDirection(newDirection);
                }
            }
            // Screen wrap for ghosts
            if (ghost.x > boardWidth) {
                ghost.x = -tilesSize;
            } else if (ghost.x < -tilesSize) {
                ghost.x = boardWidth;
            }
        }

        update();

        // Screen wrap for pacman
        if (pacman.x > boardWidth) {
            pacman.x = -tilesSize;
        } else if (pacman.x < -tilesSize) {
            pacman.x = boardWidth;
        }
        if (pacman.y > boardHeight) {
            pacman.y = -tilesSize;
        } else if (pacman.y < -tilesSize) {
            pacman.y = boardHeight;
        }
    }

    public void restoreGhostImages() {
        for (Block ghost : ghosts) {
            ghost.image = ghost.originalImage;
        }
    }

    public void checkFood() {
        // Check for power-ups first
        for (Block powerUp : new ArrayList<>(powerUps)) {
            if (collision(pacman, powerUp)) {
                powerUps.remove(powerUp);
                powerUpActive = true;
                powerUpTimer = powerUpDuration;
                score += 50;
                ghostCombo = 0;
                for (Block ghost : ghosts) {
                    ghost.image = scaredGhostImage;
                }
            }
        }

        // Check for regular food
        for (Block food : new ArrayList<>(foods)) {
            if (collision(pacman, food)) {
                foods.remove(food);
                score += 10;
            }
        }
    }

    public void handleGhostCollision(Block ghost) {
        // This method is now handled in update(), but kept for compatibility
        if (powerUpActive) {
            ghostCombo++;
            score += 200 * ghostCombo;
            ghost.reset();
        } else {
            lives--;
            if (lives <= 0) {
                gameOver = true;
            } else {
                resetPositions();
            }
        }
    }

    public void increaseLevel() {
        level++;
        gameSpeed = Math.max(10, gameSpeed - 5); // Increase speed, cap at 10ms
        gameLoop.setDelay(gameSpeed);

        // Add extra ghosts at higher levels
        if (level % 2 == 0) {
            // Add a ghost (simple version - just reset positions)
            resetPositions();
        }

        loadMap();
        resetPositions();
        score += 100; // Level bonus
    }

    public boolean collision(Block a, Block b) {
        return a.x < b.x + b.width &&
               a.x + a.width > b.x &&
               a.y < b.y + b.height &&
               a.y + a.height > b.y;
    }

    public void resetPositions() {
        pacman.reset();
        pacman.velocityX = 0;
        pacman.velocityY = 0;
        for (Block ghost : ghosts) {
            ghost.reset();
            char newDirection = directions[random.nextInt(4)];
            ghost.updateDirection(newDirection);
        }
    }

    public boolean isWall(int x, int y) {
        // Check if a position is a wall (for AI pathfinding)
        for (Block wall : walls) {
            if (x >= wall.x && x < wall.x + wall.width &&
                y >= wall.y && y < wall.y + wall.height) {
                return true;
            }
        }
        return false;
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }

    public void draw(Graphics g) {
        if (pacman == null) return;

        // Draw walls, foods, and ghosts
        for (Block wall : walls) {
            g.drawImage(wall.image, wall.x, wall.y, wall.width, wall.height, null);
        }

        for (Block food : foods) {
            g.fillOval(food.x + tilesSize / 2 - 2, food.y + tilesSize / 2 - 2, 6, 6);
        }

        // Draw power-ups as larger circles
        g.setColor(Color.WHITE);
        for (Block powerUp : powerUps) {
            g.fillOval(powerUp.x + tilesSize / 2 - 6, powerUp.y + tilesSize / 2 - 6, 12, 12);
        }

        for (Block ghost : ghosts) {
            g.drawImage(ghost.image, ghost.x, ghost.y, ghost.width, ghost.height, null);
        }

        // Draw Pac-Man with animation
        if (pacmanMouthOpen) {
            g.setColor(Color.YELLOW);
            int mouthAngle = 30;
            if (pacman.direction == 'U') {
                g.fillArc(pacman.x, pacman.y, pacman.width, pacman.height, 90 + mouthAngle, 360 - 2 * mouthAngle);
            } else if (pacman.direction == 'D') {
                g.fillArc(pacman.x, pacman.y, pacman.width, pacman.height, 270 + mouthAngle, 360 - 2 * mouthAngle);
            } else if (pacman.direction == 'L') {
                g.fillArc(pacman.x, pacman.y, pacman.width, pacman.height, 180 + mouthAngle, 360 - 2 * mouthAngle);
            } else {
                g.fillArc(pacman.x, pacman.y, pacman.width, pacman.height, mouthAngle, 360 - 2 * mouthAngle);
            }
        } else {
            g.drawImage(pacman.image, pacman.x, pacman.y, pacman.width, pacman.height, null);
        }

        // Draw score, lives, level, high score
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 16));
        g.drawString("Score: " + score, tilesSize / 2, tilesSize / 2);
        g.drawString("High Score: " + highScore, tilesSize / 2 + 200, tilesSize / 2);
        g.drawString("Lives: " + lives, tilesSize / 2 + 400, tilesSize / 2);
        g.drawString("Level: " + level, tilesSize / 2 + 500, tilesSize / 2);
        if (powerUpActive) {
            g.setColor(Color.CYAN);
            g.drawString("POWER-UP! " + (powerUpTimer / 10) + "s", tilesSize / 2 + 300, tilesSize / 2 + 20);
        }
        if (paused) {
            g.setColor(Color.YELLOW);
            g.setFont(new Font("Arial", Font.BOLD, 36));
            g.drawString("PAUSED", boardWidth / 2 - 80, boardHeight / 2 - 20);
        }
        if (gameOver) {
            g.setColor(Color.RED);
            g.setFont(new Font("Arial", Font.BOLD, 36));
            g.drawString("GAME OVER", boardWidth / 2 - 120, boardHeight / 2 - 20);
            g.setFont(new Font("Arial", Font.PLAIN, 20));
            g.drawString("Press any key to restart", boardWidth / 2 - 120, boardHeight / 2 + 20);
        }
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Pac Man");
        frame.setSize(640, 640);
        frame.setLocation(150, 50);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);

        PacMan pacmanGame = new PacMan();
        frame.add(pacmanGame);
        frame.pack();
        pacmanGame.requestFocus();
        frame.setVisible(true);
    }
}
