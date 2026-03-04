import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Iterator;
import java.util.Random;
import java.util.Vector;
//playerPlane 이랑 enemyPlane이 출동하면 게임이 종료되는 로직을 만들기
public class CombatPlaneGameEx3_1 extends JFrame {
    private MyPanel myPanel;
    private Vector<EnemyPlane> enemyPlane;
    
    int enemy_num =30;
    int extra_enemy =10;
    public double extra_speed = 2.4;
    private CombatPlane playerPlane;
    
    public CombatPlaneGameEx3_1() {
        setTitle("CombatPlaneGameEX1");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 600);

        enemyPlane = new Vector<>();
        for (int i = 0; i < enemy_num; i++) {
            enemyPlane.add(new EnemyPlane());
        }

        myPanel = new MyPanel();
        add(myPanel, BorderLayout.CENTER);


        setLocationRelativeTo(null);
        setVisible(true);

     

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
        private ImageIcon CrushIcon = new ImageIcon("images/Crushed.png");
        private Image CrushImg = CrushIcon.getImage();

        private int x= getWidth()/2;
        private int y = getHeight()/2;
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
        public boolean is_Crushed_Player_enemy(EnemyPlane enemy) {
        	return(x <= enemy.x + enemy.width && x + width >= enemy.x &&
                    y <= enemy.y + enemy.height && y + height >= enemy.y);
        }

        public void appear(Graphics g , Vector<EnemyPlane> enemyPlane) {
            g.drawImage(planeImg, x, y, width, height, null);
            Iterator <Bullet> bulletIterator = bullets.iterator();
            while (bulletIterator.hasNext()) {
                Bullet bullets = bulletIterator.next();
                bullets.move();
                bullets.appear(g);
                //총알 생성
               
                Iterator<EnemyPlane> enemyPlaneIterator = enemyPlane.iterator();
                while (enemyPlaneIterator.hasNext()) {
                    EnemyPlane enemy = enemyPlaneIterator.next();
                    if (bullets.is_Crashed_Bullet_Plane(enemy)) {
                    	bulletIterator.remove();  // 총알 삭제
                    	enemyPlaneIterator.remove(); 
                    	g.drawImage(CrushImg, enemy.x, enemy.y, enemy.width, enemy.height,null);
                    }
                    
                }
                // 총알과 적 비행기 충돌 감지와 삭제
            }
            for(EnemyPlane enemyPlanes : enemyPlane) {
            	if(is_Crushed_Player_enemy(enemyPlanes)) {
            		this.x = getWidth(); this.y=getHeight();
            		endGame();
            	}
            }
           
            bullets.removeIf(Bullet::isOutOfScreen); 	// 인터넷 참고 bullets.removeObject()를 사용하고 싶었지만 포기
            
        }
    }  
    
    private void endGame() {
    	// p. 769 메시지 다이얼로그 참고 예제 14-8
    	 int result = JOptionPane.showConfirmDialog(myPanel, "Game Over! Retry?","Game Over",JOptionPane.YES_NO_OPTION);
    	 if (result == JOptionPane.YES_OPTION) {
    		 total_restartGame();
         } else {
             // 게임 재시작 등의 추가 동작을 수행할 수 있음
             System.exit(0);
         }
    }
    class Bullet{
    	private int x;
    	private int y;
    	private int width =8, height =22;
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
    	public boolean is_Crashed_Bullet_Plane(EnemyPlane enemyPlane) {
			return((this.x >= enemyPlane.x && this.x <= (enemyPlane.x + enemyPlane.width))
					&& (this.y >= enemyPlane.y && this.y <= (enemyPlane.y + enemyPlane.height)));
    	}// plane 영역에 bullet이 들어가면 true 아니면 false
    	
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
            playerPlane.appear(g , enemyPlane);
            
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

        public void attack() { // 벽에 부딪혔을때를 조금 더 자세하게 수정
            y += speed;
            x += mode;
            if (y > getHeight()) {
                y = 0;
                x = random.nextInt(getWidth());
                mode = random.nextInt(3) - 1;
                speed = random.nextDouble()*3 + extra_speed;
            }
            if (x < 0) {
                x = 0;
                mode = -mode;
            } 
            else if (x > getWidth() - width) {
                x = getWidth() - width;
                mode = -mode;
            }
        }

        public void appear(Graphics g) {
            g.drawImage(enemyImg, x, y, width, height, null);
        }
    }

  
 
    private void total_restartGame() {
    	new CombatPlaneGameEx3_1();
    }
    

    // ================ main ===============
    public static void main(String[] args) {
        new CombatPlaneGameEx3_1();
    }
}
