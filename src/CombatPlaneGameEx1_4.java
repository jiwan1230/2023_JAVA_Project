import javax.swing.*;
import java.awt.*;
import java.util.Vector;
import java.util.Random;
//비행기를 vector 이용해서 50개 생성 랜덤한 x 위치와 speed를 가지도록 만듬
public class CombatPlaneGameEx1_4 extends JFrame {
	private MyPanel myPanel;
	private Vector<EnemyPlane> enemyPlane;
	
	
	public CombatPlaneGameEx1_4() {
		setTitle("CombatPlaneGameEX1");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setSize(500, 700);
		enemyPlane = new Vector<>();
		for (int i = 0; i< 50; i++) {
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
        private int speed;
        
        private EnemyPlane() {
        	Random random = new Random();
        	x = random.nextInt(getWidth());
        	
        	speed = random.nextInt(5) + 1;
        }
        
        public void attack() {
        	y += speed;
        	
        	if(y > getHeight()) {
        		y =0;
        		x = new Random().nextInt(getWidth());
        	}
        }
        public void appear(Graphics g) {
        	g.drawImage(enemyImg, x, y,width, height,null);
        }
		
	}

	public static void main(String[] args) {
		new CombatPlaneGameEx1_4();
	}

}
