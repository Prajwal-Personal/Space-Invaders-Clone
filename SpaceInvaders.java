import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.*;

public class SpaceInvaders extends JPanel implements ActionListener, KeyListener {
    class Block{
        int x;
        int y;
        int width;
        int height;
        Image img;
        boolean alive = true;
        boolean used = false;

        Block(int x, int y, int width, int height, Image img){
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.img = img;
        }
    }

    int tileSize = 32 , rows = 16, cols = 16;
    int boardWidth = tileSize * cols, boardHeight = tileSize * rows;

    Image alienImg;
    Image shipImg;
    Image alienYellowImg;
    Image alienCyanImg;
    Image alienMagentaImg;
    ArrayList<Image> alienImgArray;
    
    int shipWidth = tileSize*2;
    int shipHeight = tileSize;
    int shipX = tileSize*cols/2 - tileSize;
    int shipY = boardHeight - 2*tileSize;
    int shipVelocityX = tileSize;
    Block ship;

    ArrayList<Block> alienArray;
    int alienWidth = tileSize*2, alienHeight = tileSize;
    int alienX = tileSize, alienY = tileSize;
    int alienRows = 2, alienCols = 3;
    int alienCount = 0;
    int alienVelocity = 1;

    ArrayList<Block> bulletArray;
    int bulletWidth = tileSize/8, bulletHeight = tileSize/2;
    int bulletVelocity = -10;

    Timer gameLoop;
    int score = 0;
    boolean gameOver = false;

    SpaceInvaders() {
        setPreferredSize(new Dimension(boardWidth , boardHeight));
        setBackground(Color.black);
        setFocusable(true);
        addKeyListener(this);

        shipImg = new ImageIcon(getClass().getResource("./ship.png")).getImage();
        alienImg = new ImageIcon(getClass().getResource("./alien.png")).getImage();
        alienYellowImg = new ImageIcon(getClass().getResource("./alien-yellow.png")).getImage();
        alienCyanImg = new ImageIcon(getClass().getResource("./alien-cyan.png")).getImage();
        alienMagentaImg = new ImageIcon(getClass().getResource("./alien-magenta.png")).getImage();

        alienImgArray = new ArrayList<Image>();
        alienImgArray.add(alienImg);
        alienImgArray.add(alienYellowImg);
        alienImgArray.add(alienCyanImg);
        alienImgArray.add(alienMagentaImg);

        ship = new Block(shipX, shipY, shipWidth, shipHeight, shipImg);
        alienArray = new ArrayList<Block> ();
        bulletArray = new ArrayList<Block> ();

        gameLoop = new Timer(1000/60, this);
        createAliens();
        gameLoop.start();
    }

    public void paintComponent (Graphics g) {
        super.paintComponent(g);
        draw(g);
    }

    public void draw (Graphics g) {
        g.drawImage(ship.img, ship.x, ship.y, ship.width, ship.height, null);

        for(int i=0 ; i<alienArray.size() ; i++){
            Block alien = alienArray.get(i);
            if(alien.alive) {
                g.drawImage(alien.img, alien.x, alien.y, alien.width, alien.height, null);
            }
        }

        g.setColor(Color.white);
        for(int i=0 ; i<bulletArray.size() ; i++) {
            Block bullet = bulletArray.get(i);
            if(!bullet.used){
                g.fillRect(bullet.x, bullet.y, bullet.width, bullet.height);
            }
        }
        g.setColor(Color.white);
        g.setFont(new Font("Arial", Font.PLAIN, 32));

        if(gameOver) g.drawString("Game Over : " + String.valueOf(score), 10, 35);
        else g.drawString(String.valueOf(score), 10, 35);
    }

    public void move() {
        for(int i=0 ; i<alienArray.size() ; i++) {
            Block alien = alienArray.get(i);
            if(alien.alive) {
                alien.x += alienVelocity;

                if(alien.x + alien.width >= boardWidth || alien.x <= 0) {
                    alienVelocity = 0 - alienVelocity;
                    alien.x += alienVelocity*2;

                    for(int j=0 ; j<alienArray.size() ; j++){
                        alienArray.get(j).y += alienHeight;
                    }
                }

                if(alien.y >= ship.y) gameOver = true;
            }
        }

        for(int i=0 ; i<bulletArray.size() ; i++) {
            Block bullet = bulletArray.get(i);
            bullet.y += bulletVelocity;

            for(int j=0 ; j<alienArray.size() ; j++){
                Block alien = alienArray.get(j);
                if(!bullet.used && alien.alive && detectCollision(alien, bullet)) {
                    bullet.used = true;
                    alien.alive = false;
                    alienCount -= 1;
                    score += 10;
                }
            }
        }

        while(bulletArray.size()>0 && (bulletArray.get(0).used || bulletArray.get(0).y<0)){
            bulletArray.remove(0);
        }

        if(alienCount==0){
            score += alienCols*alienRows*10;
            alienRows = Math.min(alienRows+1, cols/2-2);
            alienCols = Math.min(alienCols+1, rows-6);
            alienArray.clear();
            bulletArray.clear();
            alienVelocity = 1;
            createAliens();
        }
    }

    public void createAliens () {
        Random random = new Random();
        for(int r=0 ; r<alienRows ; r++) {
            for(int c=0 ; c<alienCols ; c++) {
                int randomImgIndex = random.nextInt(alienImgArray.size());
                Block alien =  new Block (
                    alienX + c*alienWidth,
                    alienY + r*alienHeight,
                    alienWidth,
                    alienHeight,
                    alienImgArray.get(randomImgIndex)
                );
                alienArray.add(alien);
            }
        }
        alienCount = alienArray.size();
    }

    public boolean detectCollision(Block a, Block b) {
        boolean collision1 = (a.x + a.width > b.x);
        boolean collision2 = (a.x < b.x + b.width);
        boolean collision3 = (a.y + a.width > b.y);
        boolean collision4 = (a.y < b.y + b.width);
        return collision1 && collision2 && collision3 && collision4;
    }

    @Override
    public void actionPerformed (ActionEvent e){
        move();
        repaint();
        if(gameOver) gameLoop.stop();
    }

    @Override
    public void keyTyped (KeyEvent e) {
        //pass
    }

    @Override
    public void keyPressed (KeyEvent e) {
        //pass
    }

    @Override
    public void keyReleased (KeyEvent e) {
        if(gameOver){
            score = 0;
            alienVelocity = 1;
            alienArray.clear();
            bulletArray.clear();
            ship.x = shipX;
            alienCols = 3;
            alienRows = 2;
            gameOver = false;
            createAliens();
            gameLoop.start();
        }
        else if(e.getKeyCode() == KeyEvent.VK_LEFT && ship.x>0){
            ship.x -= shipVelocityX;
        }
        else if(e.getKeyCode() == KeyEvent.VK_RIGHT && ship.x + ship.width < boardWidth) {
            ship.x += shipVelocityX;
        }
        else if(e.getKeyCode() == KeyEvent.VK_SPACE) {
            Block bullet = new Block(ship.x + shipWidth*15/32, ship.y, bulletWidth, bulletHeight, null);
            bulletArray.add(bullet);
        }
    }
}