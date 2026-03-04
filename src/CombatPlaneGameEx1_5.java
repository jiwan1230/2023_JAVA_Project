import javax.swing.*;
import java.awt.*;
import java.util.Vector;
import java.util.Random;

//전투기가 직진 대각선 좌/우 중 랜덤으로 선택하여 움직이게 만들었습니다. 

public class CombatPlaneGameEx1_5 extends JFrame {
	private MyPanel myPanel;
	private Vector<EnemyPlane> enemyPlane;
	public int extra_Enemy = 30;
	
	
	public CombatPlaneGameEx1_5() {
		setTitle("CombatPlaneGameEX1");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setSize(500, 700);
		enemyPlane = new Vector<>();
		for (int i = 0; i< 30; i++) {
			enemyPlane.add(new EnemyPlane());
		}
		myPanel = new MyPanel();
		add(myPanel, BorderLayout.CENTER);
		setLocationRelativeTo(null); 
		setVisible(true);
		
		EnemyPlaneThread enemyPlaneThread = new EnemyPlaneThread(myPanel);
		enemyPlaneThread.start();
	}
	
	/// EnemyPlaneThread
	class EnemyPlaneThread extends Thread{
		
		public EnemyPlaneThread(MyPanel panel) {
			
		}
		
		public void run() {
			while(true) {
				try {
					Thread.sleep(50);;
				}
				catch(InterruptedException e) {
					return;
				}
				for (EnemyPlane enemyPlane : enemyPlane) {
					enemyPlane.attack();
				}
				
				repaint();
			}
		}
	}
	//MyPanel
	class MyPanel extends JPanel {
		
		// p.659 李몄“
		private ImageIcon icon = new ImageIcon("images/sky.jpg");
		private Image img = icon.getImage();
		
		public void paintComponent(Graphics g) {
			super.paintComponent(g);
			g.drawImage(img, 0, 0, getWidth(), getHeight(), this);
			
			for (EnemyPlane enemyPlane : enemyPlane) {
				enemyPlane.appear(g);
			}
		}
	}
	
	
	
	class EnemyPlane {
		private ImageIcon enemyIcon = new ImageIcon("images/enemyPlane333.png");
		private Image enemyImg = enemyIcon.getImage();
		
		private int x;
        private int y =0;
        private int width =30, height=60;
        private double speed;
        private int mode;
        private Random random = new Random();
        private EnemyPlane() {
        	
        	x = random.nextInt(getWidth());
        	mode = random.nextInt(3)-1;
        	speed = random.nextDouble(3) + 2.4;
        }
        
        public void attack() {
        	y += speed;
        	x += mode;
        	if(y > getHeight()) {
        		y =0;
        		x = random.nextInt(getWidth());
        		mode = random.nextInt(3)-1;
            	speed = random.nextDouble(3) + 2.4;
        	}
        	if(x < 0 || x > getWidth() - 35)
        		mode = -mode;
        	
        }
        	
        public void appear(Graphics g) {
        	g.drawImage(enemyImg, x, y, width, height,null);
        }
		
	}

	public static void main(String[] args) {
		new CombatPlaneGameEx1_5();
	}

}
