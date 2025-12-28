import java.awt.*;
import java.awt.event.*;
import java.sql.Time;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.*;

public class Flappybird extends JPanel implements ActionListener, KeyListener{
    int bordWidth = 360;
    int boardHeight = 640;

    //Image
    Image backgroundImg;
    Image birdImg;
    Image topPipeImg;
    Image bottomPipeImg;

    //Bird
    int BirdX = bordWidth/8;
    int BirdY = boardHeight/2;
    int BirdWidth = 34;
    int BirdHight = 24;

    class Bird {
        int x = BirdX;
        int y = BirdY;
        int width = BirdWidth;
        int heigt = BirdHight;
        Image img;

        Bird(Image img) {
            this.img = img;

        }
    }


    //Pipe
    int pipex = bordWidth;
    int pipey = 0;
    int pipeWidth = 64;
    int pipeHight = 512;
    
    class Pipe {
        int x = pipex;
        int y = pipey;
        int width = pipeWidth;
        int heigt = pipeHight;
        Image img; 
        boolean passed = false;

        Pipe(Image img) {
         this.img = img;
        }
    }




    //game logic
    Bird bird;
    int velocityX = -4;
    int velocityY = 0;
    int gravity = 1;

    ArrayList<Pipe> pipes;
    Random random = new Random();

    Timer gameloop;
    Timer placePipeTimer;


    boolean gameOver = false;
    double score = 0;


    Flappybird() {
        setPreferredSize(new Dimension(bordWidth,boardHeight));
        // setBackground(Color.blue);
        setFocusable(true);
        addKeyListener(this);
        //load imgae
        backgroundImg = new ImageIcon(getClass().getResource("./flappybirdbg.png")).getImage();
        birdImg = new ImageIcon(getClass().getResource("./flappybird.png")).getImage();
        topPipeImg = new ImageIcon(getClass().getResource("./toppipe.png")).getImage();
        bottomPipeImg = new ImageIcon(getClass().getResource("./bottompipe.png")).getImage();


        //bird
        bird = new Bird(birdImg);
        pipes = new ArrayList<Pipe>();

        //place pipe timer
        placePipeTimer = new Timer(1500,new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e){
                placePipe();
            }            
        });

        placePipeTimer.start();

        //game timer
        gameloop = new Timer(1000/60,this);
        gameloop.start();
    }

    public void placePipe() {

        int randomPipeY = (int)(pipey - pipeHight / 4 - Math.random() * (pipeHight / 2));
        int openingSpace = boardHeight/4;

        Pipe topPipe = new Pipe(topPipeImg);
        topPipe.y = randomPipeY;
        pipes.add(topPipe);


        Pipe bottomPipe = new Pipe(bottomPipeImg);
        bottomPipe.y = topPipe.y + pipeHight + openingSpace;
        pipes.add(bottomPipe);
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }

    public void draw(Graphics g) {
        //background
        g.drawImage(backgroundImg, 0, 0, bordWidth,boardHeight,null);

        //bird
        g.drawImage(birdImg, bird.x, bird.y,bird.width,bird.heigt,null);

        //pipe
        for (int i = 0; i < pipes.size();i++) {
            Pipe pipe = pipes.get(i);
            g.drawImage(pipe.img, pipe.x, pipe.y, pipe.width,pipe.heigt,null);
        }

        //score
        g.setColor(Color.white);
        g.setFont(new Font("Arial",Font.PLAIN,32));
        if (gameOver) {
            g.drawString("Game Over : " + String.valueOf((int) score),10,35);
        }
        else
            g.drawString(String.valueOf((int)score), 10, 35);
    }

    public void move(){
        //bird
        velocityY += gravity;
        bird.y += velocityY;
        bird.y = Math.max(bird.y,0);


        //pipes
        for (int i = 0 ; i < pipes.size(); i++) {
            Pipe pipe = pipes.get(i);
            pipe.x += velocityX;

            if (!pipe.passed && bird.x > pipe.x + pipeWidth) {
                pipe.passed = true;
                score += 0.5;
            }

            if (collision(bird, pipe)) {
                gameOver = true;
            }
        }

        if (bird.y > boardHeight) {
            gameOver = true;
        }
    }

        public boolean collision(Bird b, Pipe p) {
            return b.x < p.x + p.width &&
                   b.x + b.width > p.x &&
                   b.y < p.y + p.heigt &&
                   b.y + b.heigt > p.y;
}


    @Override
    public void actionPerformed(ActionEvent e) {
        move();
        repaint();
        if (gameOver) {
            placePipeTimer.stop();
            gameloop.stop();
        }
    }

  
    @Override
    public void keyPressed(KeyEvent e) {
        if(e.getKeyCode() == KeyEvent.VK_SPACE){
            velocityY = -9;

            if (gameOver) {
                bird.y = BirdY;
                velocityY = 0;
                pipes.clear();
                score = 0;
                gameOver = false;
                gameloop.start();
                placePipeTimer.start();
            }
        }
    }


      @Override
    public void keyTyped(KeyEvent e) {}
    
    @Override
    public void keyReleased(KeyEvent e) {}

}
