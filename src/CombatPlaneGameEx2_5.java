import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;
import java.util.Vector;
//Bullet 갯수 제한,  화면을 나가면 삭제
public class CombatPlaneGameEx2_5 extends JFrame {
    private MyPanel myPanel;
    private Vector<EnemyPlane> enemyPlane;
    private JLabel gameTimeLabel;
    private JLabel countdownLabel;
    int gameTimeInSeconds = 0;
    int countdown = 10;
    int enemy_num =30;
    int extra_enemy =10;
    public double extra_speed = 2.4;
    private CombatPlane playerPlane;
    
    public CombatPlaneGameEx2_5() {
        setTitle("CombatPlaneGameEX1");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 600);

        enemyPlane = new Vector<>();
        for (int i = 0; i < enemy_num; i++) {
            enemyPlane.add(new EnemyPlane());
        }

        myPanel = new MyPanel();
        add(myPanel, BorderLayout.CENTER);

        gameTimeLabel = new JLabel("Game Time: 0 sec");
        countdownLabel = new JLabel("Countdown: 10 sec");
        JPanel infoPanel = new JPanel();
        infoPanel.add(gameTimeLabel);
        infoPanel.add(countdownLabel);
        add(infoPanel, BorderLayout.NORTH);

        setLocationRelativeTo(null);
        setVisible(true);

        Timer timer = new Timer(1000, new TimerActionListener());
        timer.start();

        EnemyPlaneThread enemyPlaneThread = new EnemyPlaneThread(myPanel);
        enemyPlaneThread.start();
        
        
        playerPlane = new CombatPlane();
        MyPlaneListener listener = new MyPlaneListener();
        
        myPanel.addMouseListener(listener);
        myPanel.addMouseMotionListener(listener); 
    }
    //571 예제
     class MyPlaneListener implements MouseListener, MouseMotionListener{
    	public void mousePressed(MouseEvent e) {
    		playerPlane.fire();
    	}
    	public void mouseMoved(MouseEvent e) {
            playerPlane.updatePosition(e.getX(), e.getY());
    	}
		@Override
		public void mouseDragged(MouseEvent e) {
		}
		@Override
		public void mouseClicked(MouseEvent e) {
		}
		@Override
		public void mouseReleased(MouseEvent e) {
		}
		@Override
		public void mouseEntered(MouseEvent e) {
		}
		@Override
		public void mouseExited(MouseEvent e) {
		}
    }

    class CombatPlane { //내가 조종하는 비행기
        private ImageIcon planeIcon = new ImageIcon("images/combatPlane22.png");
        private Image planeImg = planeIcon.getImage();
        private ImageIcon BulletIcon = new ImageIcon("images/Real_Bullet2.png");
        private Image BulletImg = BulletIcon.getImage();

        private int x;
        private int y;
        private Vector<Bullet> bullets = new Vector<>();
        private int width = 50, height = 50;
        double speed = 5;
        int bullet_left = 20;
        
        public void updatePosition(int mouseX, int mouseY) {
            x = mouseX - width / 2;
            y = mouseY - height / 2;
        }

        public void fire() {
        	if(bullets.size() < bullet_left) {
        	bullets.add(new Bullet(x + width/2, y));
        	}
        }

        public void appear(Graphics g) {
            g.drawImage(planeImg, x, y, width, height, null);
            for(Bullet bullets : bullets) {
            	bullets.move();
            	bullets.appear(g);
            }
            bullets.removeIf(Bullet::isOutOfScreen); 	// 인터넷 참고 bullets.removeObject()를 사용하고 싶었지만 포기
            
        }
    }         
    class Bullet{
    	private int x;
    	private int y;
    	private int width =10, height =20;
    	private int speed =5;
    	
    	public Bullet(int x, int y) {
    		this.x = x - width/2;
    		this.y = y - width/2;
    	}
    	public void move() {
    		y -= speed;
    	}
    	public void appear(Graphics g) {
    		g.drawImage(playerPlane.BulletImg, x, y, width, height,null);
    	}
    	public boolean isOutOfScreen() {
    	    return y + height < 0;
    	}
    	
    }
    
    class EnemyPlaneThread extends Thread {
        public EnemyPlaneThread(MyPanel panel) {
        }

        public void run() {
            while (true) {
                try {
                    Thread.sleep(50);
                } catch (InterruptedException e) {
                    return;
                }
                for (EnemyPlane enemyPlane : enemyPlane) {
                    enemyPlane.attack();
                }

                myPanel.repaint();
            }
        }
    }

    class MyPanel extends JPanel {
        private ImageIcon icon = new ImageIcon("images/sky.jpg");
        private Image img = icon.getImage();

        public void paintComponent(Graphics g) {
            super.paintComponent(g);
            g.drawImage(img, 0, 0, getWidth(), getHeight(), this);

            for (EnemyPlane enemyPlane : enemyPlane) {
                enemyPlane.appear(g);
            }
            playerPlane.appear(g);
            
        }
    }

    class EnemyPlane {
        private ImageIcon enemyIcon = new ImageIcon("images/enemyPlane333.png");
        private Image enemyImg = enemyIcon.getImage();

        private int x;
        private int y = 0;
        private int width = 40, height = 60;
        private int mode;
        private Random random = new Random();
        double speed;
        private EnemyPlane() {
            x = random.nextInt(getWidth());
            mode = random.nextInt(3) - 1;
            speed = random.nextDouble()*3 + extra_speed;
        }

        public void attack() {
            y += speed;
            x += mode;
            if (y > getHeight()) {
                y = 0;
                x = random.nextInt(getWidth());
                mode = random.nextInt(3) - 1;
                speed = random.nextDouble()*3 + extra_speed;
            }
            if (x < 0 || x > getWidth() - 35)
                mode = -mode;
        }

        public void appear(Graphics g) {
            g.drawImage(enemyImg, x, y, width, height, null);
        }
    }

    class TimerActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            gameTimeInSeconds++;
            gameTimeLabel.setText("Game Time: " + gameTimeInSeconds + " sec");

            countdown--;
            countdownLabel.setText("Countdown: " + countdown + " sec");

            if (countdown == 0) {
                restartGame();
                
            }
        }

        private void restartGame() {
            // Countdown이 0이 되면 화면의 모든 enemyPlane을 제거하고 수와 속도를 증가시킴
            enemyPlane.clear();
            enemy_num += extra_enemy;
            extra_speed += 2;
            for (int i = 0; i < enemy_num; i++) {
                enemyPlane.add(new EnemyPlane());
            }

            countdown = 10; // countdown 초기화
        }
    }

    // ================ main ===============
    public static void main(String[] args) {
        new CombatPlaneGameEx2_5();
    }
}
