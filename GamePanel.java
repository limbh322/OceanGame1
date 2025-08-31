    package oceongame;

    import javax.swing.*;
    import java.awt.*;
    import java.awt.event.*;
    import java.util.ArrayList;
    import java.util.Random;
    import java.util.List;
    import java.util.Iterator;



public class GamePanel extends JPanel implements ActionListener, MouseMotionListener {

        private Timer timer;
        private long lastRefreshTime;
        private final int refreshInterval = 5000;
        public ArrayList<Trash> trashes = new ArrayList<>();   
        public ArrayList<Fish> fishes;
        private List<mine> mines = new ArrayList<>();

        private Hook hook;      
        private int score = 0;
        private final int TARGET_SCORE = 10;
        private ImageIcon oceanGif;
        private ImageIcon trashIcon;
        private ImageIcon fishIcon;
        private ImageIcon background;   

        public int fishStruggleTick = 0;

        private Color scoreColor = Color.BLACK;
        private int scoreFontSize = 16;
        private long scoreEffectEndTime = 0;

        private boolean isMuted = false;
        private Rectangle volumeButtonBounds;
        private SoundPlayer bgmPlayer;
        private JSlider volumeSlider;
        private boolean showVolumeSlider = false;

        private boolean showStartScreen = true;
        private Rectangle startButtonBounds = new Rectangle(300, 350, 200, 50);
        private boolean hoveringStartButton = false;
        private double scaleFactor = 1.0;
        private boolean scaleUp = true;
        private Timer startButtonZoomTimer;
        
        private boolean hoveringRetry = false;
        private boolean hoveringHome = false;


        public static Hook hookRef;
        private long gameStartTime;

        private Image fishImage = new ImageIcon(getClass().getResource("/oceongame/resources/fish.png")).getImage();

        private ImageIcon iconCan = new ImageIcon(getClass().getResource("/oceongame/resources/can.png"));
        private ImageIcon iconGas = new ImageIcon(getClass().getResource("/oceongame/resources/gas1.png"));
        

        private int explosionX = -1;
        private int explosionY = -1;
        private long explosionEndTime = 0;
        private final int EXPLOSION_RADIUS = 100;

        private static final long GAME_DURATION = 5 * 60 * 1000; // 5 minutes
        private boolean gameOver = false;   
        private boolean gameWon = false;
        private boolean gameStarted = false;

        private Rectangle retryButtonBounds;
        private Rectangle homeButtonBounds;

        
        private Image specialFishImage;
        public void loadImages() {
        specialFishImage = new ImageIcon(getClass().getResource("/oceongame/resources/fishSP.png")).getImage();
}

        private Image Background = new ImageIcon(getClass().getResource("/oceongame/resources/PO1.gif")).getImage();
        boolean alreadyHandled = false;
        
        private boolean vipPauseActive = false;
        private Rectangle vipButtonBounds;
        private static final String VIP_URL = "https://youtu.be/dQw4w9WgXcQ?si=51Ba71bJkwJ1o0Jq";


        

        // --- Special Fish Event ---
        
private boolean specialFishEventActive = false;
private boolean specialFishSpawned = false;
public SpecialFish specialFish = null;
private int specialFishCaught = 0;
private final int requiredSpecialFish = 5;
private static final int SPECIAL_FISH_TARGET = 5;

    private long getRemainingTime() {
        long elapsed = System.currentTimeMillis() - gameStartTime;
        return Math.max(0, GAME_DURATION - elapsed);
    }

       public GamePanel() {
           
           
        setFocusable(true);
        setPreferredSize(new Dimension(800, 600));
       
    oceanGif = new ImageIcon(getClass().getResource("/oceongame/resources/ocean.gif"));
    background = new ImageIcon(getClass().getResource("/oceongame/resources/PO.gif"));      

    setPreferredSize(new Dimension(800, 600));
    setBackground(new Color(135, 206, 250));    

    hook = new Hook(400, 20,this);
    hookRef = hook;

    trashes = new ArrayList<>();
    fishes = new ArrayList<>();
    mines.add(new mine(300, 350));
    mines.add(new mine(600, 420));

    trashIcon = new ImageIcon(getClass().getResource("/oceongame/resources/trashi.png"));
    fishIcon = new ImageIcon(getClass().getResource("/oceongame/resources/fish.png"));

    bgmPlayer = new SoundPlayer();
    bgmPlayer.playLoop("/oceongame/resources/saba.wav");

    volumeButtonBounds = new Rectangle(10, 10, 30, 30);

    volumeSlider = new JSlider(0, 100, 80);
    volumeSlider.setBounds(volumeButtonBounds.x + volumeButtonBounds.width + 5, volumeButtonBounds.y, 100, 30);
    volumeSlider.setVisible(false);
    volumeSlider.addChangeListener(e -> {
        int volume = volumeSlider.getValue();
        bgmPlayer.setVolume(volume / 100f);
        GamePanel.this.requestFocusInWindow();
    });
    add(volumeSlider);
    

addMouseListener(new MouseAdapter() {
    @Override
    public void mousePressed(MouseEvent e) {
        Point clickPoint = e.getPoint();
        
        Point p = e.getPoint();
            if (vipPauseActive && vipButtonBounds != null && vipButtonBounds.contains(p)) {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new java.net.URI(VIP_URL));
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return; // don’t resume game automatically
    }

if (showStartScreen) {
    if (startButtonBounds.contains(clickPoint)) {
        SoundPlayer.playOnce("/oceongame/resources/bubble.wav"); // ✅ 播放点击音效
        resetGame();  
        showStartScreen = false;
        volumeSlider.setVisible(true);  
        GamePanel.this.requestFocusInWindow();

        if (!isMuted) {
            bgmPlayer.playLoop("/oceongame/resources/saba.wav");
        }

        repaint();
    }
    return;
}
        if (volumeButtonBounds.contains(clickPoint)) {
            isMuted = !isMuted;
            SoundPlayer.setMuted(isMuted);

            if (isMuted) {
                bgmPlayer.stop();
                volumeSlider.setVisible(false);
            } else {
                bgmPlayer.playLoop("/oceongame/resources/saba.wav");
                volumeSlider.setVisible(true);
            }

            repaint();
            return;
        }

    
        hook.fire();

        // --- 游戏结束画面：点击重试或主页按钮 ---
if (gameOver) {
if (retryButtonBounds != null && retryButtonBounds.contains(clickPoint)) {
    SoundPlayer.stopAllEffects(); // ✅ 停止 win/gameover 声音
    resetGame();

    if (!isMuted) {
        bgmPlayer.playLoop("/oceongame/resources/saba.wav");
    }

    return;
}

         if (homeButtonBounds != null && homeButtonBounds.contains(clickPoint)) {
    SoundPlayer.stopAllEffects(); 
    gameOver = false;
    showStartScreen = true;

    if (!isMuted) {
        bgmPlayer.playLoop("/oceongame/resources/saba.wav");
    }

    return;
}
        }
    }
});


    addKeyListener(new KeyAdapter() {
        public void keyPressed(KeyEvent e) {
            if (e.getKeyCode() == KeyEvent.VK_SPACE) {
                hook.fire();
            }
        }
    });
    

    addMouseMotionListener(this); 
    setFocusable(true);
    requestFocusInWindow();
    lastRefreshTime = System.currentTimeMillis();

    generateItems();
    timer = new Timer(16, this);
    timer.start();
    
    startButtonZoomTimer = new Timer(30, e -> {
    if (hoveringStartButton) {
        if (scaleUp) {
            scaleFactor += 0.02;
            if (scaleFactor >= 1.15) scaleUp = false;
        } else {
            scaleFactor -= 0.02;
            if (scaleFactor <= 1.0) scaleUp = true;
        }
        repaint();
    }
});
startButtonZoomTimer.start();



loadImages();
}
       
       private void spawnSpecialFish() {
    // You can randomize position if you like
    int startX = (int) (Math.random() * (800 - 100)); // screen width - fish width
    int startY = 300; // fixed Y, or randomize too

    // Create new fish
    specialFish = new SpecialFish(startX, startY, specialFishImage, this);
    specialFish.active = true;
}


@Override
public void actionPerformed(ActionEvent e) {
    if (gameOver || !gameStarted) {
        repaint();
        return;
    }

    long remainingTime = getRemainingTime();

    // --- Move fishes ---
    for (Fish f : fishes) if (!f.hit) f.move();

    // --- Move trashes ---
    for (Trash t : trashes) if (!t.collected) t.update();

    hook.update();

    // --- Mines check ---
    for (mine m : mines) {
        if (!m.exploded && !m.triggered && hook.getBounds().intersects(m.getBounds())) {
            m.trigger();
            hook.extending = false;
            hook.retracting = true;
            hook.carryingTrash = null;
            hook.carryingFish = null;
            SoundPlayer.playOnce("/oceongame/resources/beep.wav");
        }

        if (m.shouldExplode()) {
            m.exploded = true;
            SoundPlayer.playOnce("/oceongame/resources/explosion.wav");
            handleExplosion(m.x + m.getWidth() / 2, m.y + m.getHeight() / 2);
        }

        m.update();
    }

    // --- HOOK GRAB CHECK ---
    if (hook.isBusy() && hook.carryingTrash == null && hook.carryingFish == null) {
        Rectangle hookBounds = hook.getBounds();

       // Grab Trash
for (Trash t : trashes) {
    if (!t.collected && hookBounds.intersects(t.getBounds())) {
        hook.carryingTrash = t;
        t.collected = true;
        hook.extending = false;
        hook.retracting = true;
        SoundPlayer.playOnce("/oceongame/resources/grab.wav");
        SoundPlayer.playOnce("/oceongame/resources/gotcha.wav");

        // --- SCORE IMMEDIATELY ---
        switch (t.type) {
            case NORMAL -> score += 10;
            case CAN -> score += 5;
            case GAS -> score += 20;
        }
        triggerScoreEffect(true);

        trashes.remove(t);
        break;
    }
}

// Grab Fish
for (Fish f : fishes) {
    if (!f.hit && hookBounds.intersects(f.getBounds())) {
        hook.carryingFish = f;
        f.hit = true;
        hook.extending = false;
        hook.retracting = true;
        SoundPlayer.playOnce("/oceongame/resources/grab.wav");
        SoundPlayer.playOnce("/oceongame/resources/gotcha.wav");

        // --- SCORE IMMEDIATELY ---
        score -= 15;
        triggerScoreEffect(false);

        fishes.remove(f);
        break;
    }
}


        // Grab Special Fish
        if (specialFishEventActive && specialFish != null && specialFish.active) {
            if (hookBounds.intersects(specialFish.getBounds())) {
                hook.carryingSpecialFish = specialFish;
                specialFish.gotCaught();
                hook.extending = false;
                hook.retracting = true;
                SoundPlayer.playOnce("/oceongame/resources/catch.wav");
            }
        }
    }

    // --- RETRACTION FINISHED ---
    if (hook.justFinishedRetracting) {
        hook.justFinishedRetracting = false;

        // Trash collected → increase score
        if (hook.carryingTrash != null) {
            SoundPlayer.playOnce("/oceongame/resources/correct.wav");
            switch (hook.carryingTrash.type) {
                case NORMAL -> score += 10;
                case CAN -> score += 5;
                case GAS -> score += 20;
            }
            triggerScoreEffect(true);
            trashes.remove(hook.carryingTrash);
            hook.carryingTrash = null;
        }

        // Normal fish caught → decrease score
        if (hook.carryingFish != null) {
            SoundPlayer.playOnce("/oceongame/resources/wrong1.wav");
            score -= 15;
            triggerScoreEffect(false);
            fishes.remove(hook.carryingFish);
            hook.carryingFish = null;
        }

        // Special fish caught → bigger penalty
        if (hook.carryingSpecialFish != null) {
            score -= 25;
            triggerScoreEffect(false);
            specialFish.active = false;
            hook.carryingSpecialFish = null;
            specialFishCaught++;
        }

        // Refresh items periodically
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastRefreshTime >= refreshInterval) {
            refreshItems();
            lastRefreshTime = currentTime;
        }

        // End early if score goal reached
        if (!gameOver && score >= TARGET_SCORE) {
            gameOver = true;
            gameStarted = false;
            gameWon = true;
            if (timer != null && timer.isRunning()) timer.stop();
            if (bgmPlayer != null) bgmPlayer.stop();
            SoundPlayer.playOnce("/oceongame/resources/win.wav");
        }
    }

    // --- Special Fish Appear Logic (3 mins left) ---
    long elapsed = System.currentTimeMillis() - gameStartTime;
    long remaining = GAME_DURATION - elapsed;

    if (!specialFishEventActive && remaining <= 180_000) {
        specialFishEventActive = true;
        specialFishCaught = 0;
        spawnSpecialFish();
    }

    // --- Special Fish Movement & Trash Eating ---
    if (specialFishEventActive && specialFish != null && specialFish.active) {
        specialFish.move();

        for (int i = 0; i < trashes.size(); i++) {
            Trash t = trashes.get(i);
            if (!t.collected && specialFish.getBounds().intersects(t.getBounds())) {
                int penalty = switch (t.type) {
                    case CAN -> 30;
                    case GAS -> 50;
                    default -> 10;
                };
                score -= penalty;
                trashes.remove(i);
                i--;
                SoundPlayer.playOnce("/oceongame/resources/wrong1.wav");
                break;
            }
        }
    }

    // --- Game Time Check ---
    if (remainingTime == 0 && !gameOver) {
        gameOver = true;
        gameStarted = false;
        gameWon = score >= TARGET_SCORE;

        if (timer != null && timer.isRunning()) timer.stop();
        if (bgmPlayer != null) bgmPlayer.stop();

        SoundPlayer.playOnce(gameWon ? "/oceongame/resources/win.wav" : "/oceongame/resources/gameover.wav");

        if (!alreadyHandled) {
            fishes.clear();
            trashes.clear();
            mines.clear();
            alreadyHandled = true;
        }
    }

    // --- Score effect timeout ---
    if (System.currentTimeMillis() > scoreEffectEndTime) {
        scoreColor = Color.BLACK;
        scoreFontSize = 16;
    }
    
    if (!vipPauseActive && remaining <= 180000) {
    vipPauseActive = true;
    if (timer != null && timer.isRunning()) timer.stop(); // Pause game timer
}

// Skip most updates if VIP pause is active
if (vipPauseActive) {
    repaint();
    return;
}


    repaint();
}



 
    private void generateItems() {
        Random rand = new Random();
        trashes.clear();
        fishes.clear();
        mines.clear();

        for (int i = 0; i < 5; i++) {
            int x = rand.nextInt(700) + 50;
            int y = rand.nextInt(400) + 150;
            Trash.TrashType type;
            int roll = rand.nextInt(100);

            if (roll < 70) {
                type = Trash.TrashType.NORMAL; 
            } else if (roll < 90) {
                type = Trash.TrashType.CAN;    
            } else {
                type = Trash.TrashType.GAS;   
}
            trashes.add(new Trash(x, y, type));
        }

        for (int i = 0; i < 5; i++) {
            int x = rand.nextInt(700) + 50;
            int y = rand.nextInt(400) + 150;
            fishes.add(new Fish(x, y, fishImage));

        }
    }


private void triggerScoreEffect(boolean positive) {
    scoreColor = positive ? Color.GREEN : Color.RED;
    scoreFontSize = 22; 
    scoreEffectEndTime = System.currentTimeMillis() + 1000; 
}

public void startGame() {
    gameStarted = true;
    gameOver = false;
    gameWon = false;
    score = 0;
    gameStartTime = System.currentTimeMillis();  

  
    specialFish = new SpecialFish(100, 300, specialFishImage, this); // ✅ 正确初始化
    specialFishSpawned = false;

    trashes.clear();
    fishes.clear();
    mines.clear();
    generateItems();

    if (!timer.isRunning()) {
        timer.start();
    }
    
    
    hook.carryingTrash = null;
    hook.carryingFish = null;
    hook.extending = false;
    hook.retracting = false;
    hook.justFinishedRetracting = false;
    hook.fishStruggleTick = 0;
}

@Override
protected void paintComponent(Graphics g) {
    super.paintComponent(g);
    Graphics2D g2d = (Graphics2D) g;

    // --- START SCREEN ---
    if (showStartScreen) {
        g.drawImage(Background, 0, 0, getWidth(), getHeight(), this);

        int boxWidth = 500, boxHeight = 320;
        int boxX = (getWidth() - boxWidth) / 2;
        int boxY = (getHeight() - boxHeight) / 2;

        g.setColor(new Color(0,0,0,180));
        g.fillRoundRect(boxX, boxY, boxWidth, boxHeight, 30, 30);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 22));
        String message = "Are you ready to save the ocean?";
        int msgWidth = g.getFontMetrics().stringWidth(message);
        g.drawString(message, (getWidth() - msgWidth)/2, boxY + 50);

        // Start Button with zoom
        int startWidth = (int)(200*scaleFactor);
        int startHeight = (int)(50*scaleFactor);
        int startX = boxX + (boxWidth - startWidth)/2;
        int startY = boxY + 90 - (startHeight - 50)/2;
        startButtonBounds = new Rectangle(startX, startY, startWidth, startHeight);

        g.setColor(hoveringStartButton ? new Color(30,144,255) : new Color(255,255,255,220));
        g.fillRoundRect(startX, startY, startWidth, startHeight, 20, 20);

        g.setColor(Color.BLACK);
        g.setFont(new Font("Arial", Font.BOLD, (int)(24*scaleFactor)));
        FontMetrics fm = g.getFontMetrics();
        String text = "START";
        g.drawString(text, startX + (startWidth - fm.stringWidth(text))/2,
                          startY + (startHeight + fm.getAscent())/2 - 5);

        // Instructions
        g.setFont(new Font("Arial", Font.PLAIN, 16));
        g.setColor(Color.WHITE);
        int guideY = boxY + 170;
        for (String line : new String[]{
            "Goal: Collect trash (+10 points), avoid fish (-15 points).",
            "Click anywhere or press SPACE to fire the hook.",
            "The hook auto-retracts when it grabs something.",
            "Click 'Sound' to toggle music. Use slider for volume.",
            "Items refresh every few seconds—stay alert!"
        }) {
            g.drawString(line, boxX + 30, guideY);
            guideY += 20;
        }
        return;
    }

    // --- GAME TIMER ---
    if (gameStarted && !gameOver) {
        long elapsed = System.currentTimeMillis() - gameStartTime;
        long remaining = GAME_DURATION - elapsed;
        if (remaining <= 0) {
            gameOver = true;
            gameStarted = false;
            gameWon = score >= TARGET_SCORE;
        }
    }

    // --- BACKGROUND ---
    if (oceanGif != null) g.drawImage(oceanGif.getImage(), 0, 0, getWidth(), getHeight(), this);

    // --- GAME OBJECTS ---
    for (mine m : mines) m.draw(g);
    for (Trash t : trashes) t.draw(g);
    for (Fish f : fishes) f.draw(g);
    hook.draw(g);
    if (specialFish != null && specialFish.isActive()) specialFish.draw(g);

    // --- EXPLOSION EFFECT ---
    if (System.currentTimeMillis() < explosionEndTime && explosionX >= 0 && explosionY >= 0) {
        g2d.setColor(new Color(255,100,0,120));
        g2d.fillOval(explosionX - EXPLOSION_RADIUS, explosionY - EXPLOSION_RADIUS,
                     EXPLOSION_RADIUS*2, EXPLOSION_RADIUS*2);
    }

    // --- SCORE BOX ---
    int boxWidth = 160, boxHeight = 100, padding = 10;
    int boxX = getWidth() - boxWidth - padding, boxY = padding;

    g.setColor(new Color(0,0,0,150));
    g.fillRoundRect(boxX, boxY, boxWidth, boxHeight, 15, 15);
    g.setColor(Color.WHITE);
    g.drawRoundRect(boxX, boxY, boxWidth, boxHeight, 15, 15);

    // Score text
    if (System.currentTimeMillis() < scoreEffectEndTime) {
        g.setColor(scoreColor);
        g.setFont(new Font("Arial", Font.BOLD, scoreFontSize));
    } else {
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 16));
    }
    g.drawString("Score: " + score, boxX + 15, boxY + 25);

    // Trash/Fish icons
    if (trashIcon != null) g.drawImage(trashIcon.getImage(), boxX+15, boxY+35, 20, 20, this);
    if (fishIcon != null) g.drawImage(fishIcon.getImage(), boxX+15, boxY+60, 20, 20, this);
    if (iconCan != null) g.drawImage(iconCan.getImage(), boxX+80, boxY+35, 20,20,this);
    if (iconGas != null) g.drawImage(iconGas.getImage(), boxX+80, boxY+60, 20,20,this);

    g.setColor(Color.WHITE);
    g.drawString("+10", boxX+40, boxY+50);
    g.drawString("-15", boxX+40, boxY+75);
    g.drawString("+5", boxX+105, boxY+50);
    g.drawString("+20", boxX+105, boxY+75);

// Always show score at top-left
g.setColor(Color.WHITE);
g.setFont(new Font("Arial", Font.BOLD, 16));
g.drawString("Score: " + score, 20, 40);

// Special Fish info (optional, but won't replace score)
if (specialFishEventActive && specialFish != null && specialFish.isActive()) {
    g.setColor(Color.BLUE);
    g.drawString("Catch 5 Special Fish: " + specialFishCaught + "/" + requiredSpecialFish, 20, 60);
    g.setColor(Color.RED);
    g.drawString("Lives: " + specialFish.life, 20, 80);
}


    // --- TIME BOX ---
    long timeLeft = GAME_DURATION - (System.currentTimeMillis() - gameStartTime);
    int minutes = (int)(timeLeft / 60000);
    int seconds = (int)((timeLeft % 60000) / 1000);
    String timeStr = String.format("Time Left: %d:%02d", minutes, seconds);

    g.setFont(new Font("Arial", Font.BOLD, 18));
    FontMetrics fm = g.getFontMetrics();
    int textWidth = fm.stringWidth(timeStr);
    g.setColor(Color.CYAN);
    g.fillRect((getWidth() - textWidth)/2 - padding, padding - padding,
               textWidth + padding*2, fm.getHeight() + padding*2);
    g.setColor(Color.BLACK);
    g.drawRect((getWidth() - textWidth)/2 - padding, padding - padding,
               textWidth + padding*2, fm.getHeight() + padding*2);
    g.drawString(timeStr, (getWidth() - textWidth)/2, padding + fm.getAscent());

    // --- VOLUME BUTTON ---
    volumeButtonBounds = new Rectangle(10,10,40,30);
    g.setColor(new Color(255,255,255,180));
    g.fillRoundRect(volumeButtonBounds.x, volumeButtonBounds.y, volumeButtonBounds.width, volumeButtonBounds.height, 10, 10);
    g.setColor(Color.BLACK);
    g.drawRoundRect(volumeButtonBounds.x, volumeButtonBounds.y, volumeButtonBounds.width, volumeButtonBounds.height, 10, 10);
    g.setFont(new Font("Arial", Font.PLAIN, 12));
    g.drawString(isMuted ? "Mute" : "Sound", volumeButtonBounds.x+3, volumeButtonBounds.y+20);

    if (showVolumeSlider) {
        g.setColor(Color.BLACK);
        g.setFont(new Font("Arial", Font.BOLD, 16));
        g.drawString("Volume: " + volumeSlider.getValue(), volumeButtonBounds.x+volumeButtonBounds.width+10, volumeButtonBounds.y+35);
    }

    // --- WIN / FAIL SCREEN ---
    if (gameOver) {
        int overlayWidth = 400, overlayHeight = 350;
        int overlayX = (getWidth() - overlayWidth)/2;
        int overlayY = (getHeight() - overlayHeight)/2;

        g2d.setColor(new Color(0,0,0,220));
        g2d.fillRoundRect(overlayX, overlayY, overlayWidth, overlayHeight, 30, 30);

        g2d.setColor(gameWon ? new Color(255,223,0) : Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 40));
        g2d.drawString(gameWon ? " YOU WIN! " : "Game Over!", overlayX + 60, overlayY + 70);

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.PLAIN, 24));
        g2d.drawString("Final Score: " + score, overlayX+120, overlayY+120);

        g2d.setFont(new Font("Arial", Font.PLAIN, 18));
        g2d.drawString("Click 'Retry' to play again", overlayX+90, overlayY+160);
        g2d.drawString("or 'Home' to return.", overlayX+115, overlayY+185);

        int buttonWidth = 160, buttonHeight = 50;
        int buttonX = (getWidth() - buttonWidth)/2;
        int retryY = overlayY+200, homeY = retryY+60;

        g.setColor(hoveringRetry ? new Color(173,216,230) : Color.LIGHT_GRAY);
        g.fillRoundRect(buttonX, retryY, buttonWidth, buttonHeight, 15, 15);
        g.setColor(hoveringHome ? new Color(173,216,230) : Color.LIGHT_GRAY);
        g.fillRoundRect(buttonX, homeY, buttonWidth, buttonHeight, 15, 15);

        g.setColor(hoveringRetry ? Color.BLUE : Color.BLACK);
        g.drawString("Retry", buttonX+50, retryY+32);
        g.setColor(hoveringHome ? Color.BLUE : Color.BLACK);
        g.drawString("Main Menu", buttonX+30, homeY+32);

        retryButtonBounds = new Rectangle(buttonX, retryY, buttonWidth, buttonHeight);
        homeButtonBounds = new Rectangle(buttonX, homeY, buttonWidth, buttonHeight);
    }
    
    if (vipPauseActive) {
    // --- Blur effect ---
    g2d.setColor(new Color(0, 0, 0, 150)); // semi-transparent overlay
    g2d.fillRect(0, 0, getWidth(), getHeight());

    // --- VIP message ---
    g2d.setColor(Color.YELLOW);
    g2d.setFont(new Font("Arial", Font.BOLD, 36));
    String message = "VIP Required to Continue!";
    int msgWidth = fm.stringWidth(message);
    g2d.drawString(message, (getWidth() - msgWidth) / 2, getHeight() / 2 - 50);

    // --- VIP Button ---
    int buttonWidth = 200, buttonHeight = 50;
    int buttonX = (getWidth() - buttonWidth) / 2;
    int buttonY = getHeight() / 2 + 20;
    vipButtonBounds = new Rectangle(buttonX, buttonY, buttonWidth, buttonHeight);

    g2d.setColor(new Color(255, 215, 0));
    g2d.fillRoundRect(buttonX, buttonY, buttonWidth, buttonHeight, 20, 20);
    g2d.setColor(Color.BLACK);
    g2d.setFont(new Font("Arial", Font.BOLD, 24));
    String btnText = "Buy VIP";
    g2d.drawString(btnText, buttonX + (buttonWidth - g2d.getFontMetrics().stringWidth(btnText)) / 2,
                   buttonY + buttonHeight / 2 + 10);

    return; 
}
}
    
private void endSpecialFishEvent() {
    specialFishEventActive = false;
    if (specialFish != null) {
        specialFish.active = false;
    }
    specialFishSpawned = false;
}

private void refreshItems() {
    Random rand = new Random();

    trashes.removeIf(t -> t.collected);
    fishes.removeIf(f -> f.hit);
    mines.removeIf(m -> m.exploded);


    if (trashes.size() < 12) {
        int tries = 0;
        while (tries < 10) {
            int x = rand.nextInt(700) + 50;
            int y = rand.nextInt(400) + 150;
            Rectangle newRect = new Rectangle(x, y, 30, 30);
            boolean overlap = false;

            for (Trash t : trashes) if (newRect.intersects(t.getBounds())) overlap = true;
            for (Fish f : fishes) if (newRect.intersects(f.getBounds())) overlap = true;

            if (!overlap) {
                Trash.TrashType type;
                long elapsed = System.currentTimeMillis() - gameStartTime;

                if (elapsed > 3 * 60 * 1000 && rand.nextDouble() < 0.2) {
                    type = Trash.TrashType.GAS;
                } else if (rand.nextDouble() < 0.4) {
                    type = Trash.TrashType.CAN;
                } else {
                    type = Trash.TrashType.NORMAL;
                }

                trashes.add(new Trash(x, y, type));
                break;
            }
            tries++;
        }
    }

    if (fishes.size() < 5) {
        int tries = 0;
        while (tries < 10) {
            int x = rand.nextInt(700) + 50;
            int y = rand.nextInt(400) + 150;
            Rectangle newRect = new Rectangle(x, y, 40, 30);
            boolean overlap = false;

            for (Fish f : fishes) if (newRect.intersects(f.getBounds())) overlap = true;
            for (Trash t : trashes) if (newRect.intersects(t.getBounds())) overlap = true;

            if (!overlap) {
                fishes.add(new Fish(x, y, fishImage));

                break;
            }
            tries++;
        }
    }


if (mines.size() < 2) {
    int tries = 0;
    while (tries < 10) {
        int x = rand.nextInt(700) + 50;
        int y = rand.nextInt(400) + 150;
        Rectangle newRect = new Rectangle(x, y, 40, 40);
        boolean overlap = false;

        for (Fish f : fishes) {
            if (newRect.intersects(f.getBounds())) {
                overlap = true;
                break;
            }
        }

        if (!overlap) {
            for (Trash t : trashes) {
                if (newRect.intersects(t.getBounds())) {
                    overlap = true;
                    break;
                }
            }
        }

        if (!overlap) {
            for (mine m : mines) {
                if (!m.exploded && newRect.intersects(m.getBounds())) {
                    overlap = true;
                    break;
                }
            }
        }

        if (!overlap) {
            mines.add(new mine(x, y));
            break;
        }
        tries++;
    }
}
}

        public static boolean isBeingCarried(Trash t) {
            return hookRef != null && hookRef.carryingTrash == t;
        }

        public static boolean isBeingCarried(Fish f) {
            return hookRef != null && hookRef.carryingFish == f;
        }
        

@Override
public void mouseMoved(MouseEvent e) {
    Point p = e.getPoint();

    // Hover on start screen
    if (showStartScreen && startButtonBounds != null) {
        boolean hovering = startButtonBounds.contains(p);
        if (hovering != hoveringStartButton) {
            hoveringStartButton = hovering;
            scaleFactor = 1.0; 
            scaleUp = true;
            repaint();
        }
        return;
    }

    // Hover on game over screen
    boolean retryHovering = retryButtonBounds != null && retryButtonBounds.contains(p);
    boolean homeHovering = homeButtonBounds != null && homeButtonBounds.contains(p);

    if (retryHovering != hoveringRetry || homeHovering != hoveringHome) {
        hoveringRetry = retryHovering;
        hoveringHome = homeHovering;
        repaint();
    }
}


        @Override
        public void mouseDragged(MouseEvent e) {

        }

        
private void handleExplosion(int centerX, int centerY) {
    int radius = 100;
    int trashScore = 0;
    int fishPenalty = 0;
    boolean trashHit = false;
    boolean fishHit = false;

    Iterator<Trash> trashIter = trashes.iterator();
    while (trashIter.hasNext()) {
        Trash t = trashIter.next();
        if (!t.collected && distance(centerX, centerY, t.x, t.y) <= radius) {
            trashHit = true;
            switch (t.type) {
                case NORMAL -> trashScore += 10;
                case CAN -> trashScore += 5;
                case GAS -> trashScore += 20;
            }
            trashIter.remove();
        }
    }

    Iterator<Fish> fishIter = fishes.iterator();
    while (fishIter.hasNext()) {
        Fish f = fishIter.next();
        if (!f.hit && distance(centerX, centerY, f.x, f.y) <= radius) {
            fishHit = true;
            fishPenalty += 15;
            fishIter.remove();
        }
    }

    // 💥 Apply separately:
    if (trashHit) {
        score += trashScore;
        triggerScoreEffect(true);  // green score
    }

    if (fishHit) {
        score -= fishPenalty;
        triggerScoreEffect(false); // red score
    }

    // If nothing hit, neutral effect
    if (!trashHit && !fishHit) {
        scoreColor = Color.BLACK;
        scoreFontSize = 16;
        scoreEffectEndTime = System.currentTimeMillis();
    }

    // For explosion visuals
    explosionX = centerX;
    explosionY = centerY;
    explosionEndTime = System.currentTimeMillis() + 350;
    

}

        private double distance(int x1, int y1, int x2, int y2) {
    return Math.sqrt(Math.pow(x1 - x2, 2) + Math.pow(y1 - y2, 2));
}

private void resetGame() {
    gameStarted = true;
    gameOver = false;
    gameWon = false;
    score = 0;

    gameStartTime = System.currentTimeMillis();  

    trashes.clear();
    fishes.clear();
    mines.clear();
    
 
    specialFish = null;
    specialFishSpawned = false;

    
    generateItems();

    if (!timer.isRunning()) {
        timer.start();
    }
    
    hook.carryingTrash = null;
    hook.carryingFish = null;
    hook.extending = false;
    hook.retracting = false;
    hook.justFinishedRetracting = false;    
    hook.fishStruggleTick = 0;
    hook.swinging = true;
}

public void decreaseScore(int amount) {
    score -= amount;
    if (score < 0) score = 0;

    scoreColor = Color.RED;
    scoreFontSize = 22;
    scoreEffectEndTime = System.currentTimeMillis() + 1000;
}

public void spawnTrash() {
    // Pick a random type
    Trash.TrashType type;
    int r = (int) (Math.random() * 3);
    switch (r) {
        case 0 -> type = Trash.TrashType.NORMAL;
        case 1 -> type = Trash.TrashType.CAN;
        default -> type = Trash.TrashType.GAS;
    }

    // Random position (you can adjust range)
    int x = (int) (Math.random() * (getWidth() - 50));
    int y = (int) (Math.random() * (getHeight() - 100));

    // Add to list
    trashes.add(new Trash(x, y, type));
}



public void handleTrashCaught(Trash t) {
    if (t == null || t.collected) return; // safety check

    t.collected = true;  // mark as collected

    // Update score based on trash type
    int penalty = switch (t.type) {
        case NORMAL -> 10;
        case CAN -> 20;
        case GAS -> 50;
    };
    decreaseScore(penalty);

    // Remove from trashes list so it disappears visually
    trashes.remove(t);
}






 

    }

