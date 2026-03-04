import javax.swing.*;
import java.awt.*;
public class CombatPlaneGameEx1_3 extends JFrame {
	private MyPanel myPanel;
	private int x1 =400, y1=10, x_move = 4;
	private int width = 30, height =60;
	private int x2 =200, y2=10;
	
	public CombatPlaneGameEx1_3() {
		setTitle("CombatPlaneGameEX1");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setSize(500, 700);
		
		myPanel = new MyPanel();
		add(myPanel, BorderLayout.CENTER);
		setLocationRelativeTo(null); 
		setVisible(true);
		
		EnemyPlaneThread enemyPlaneThread = new EnemyPlaneThread(myPanel);
		enemyPlaneThread.start();
	}
	
	class MyPanel extends JPanel {
		
		// p.659 李몄“
		private ImageIcon icon = new ImageIcon("images/sky.jpg");
		private ImageIcon enemyIcon = new ImageIcon("images/enemyPlane333.png");
		private Image img = icon.getImage();
		private Image enemyImg = enemyIcon.getImage();

		public void paintComponent(Graphics g) {
			super.paintComponent(g);
			g.drawImage(img, 0, 0, getWidth(), getHeight(), this);
			g.drawImage(enemyImg, x1, y1,width, height, this);
			g.drawImage(enemyImg, x2, y2,width, height, this);
		}
		//Graphics�쓽 drawImage �씠�슜
	}
	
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
				y1 += 8;
				x1 += x_move;
				y2 += 5;
				if(y1 >getHeight()) y1=10;
				if((x1+30) >getWidth() || x1 < 0) x_move = -x_move;
				if(y2 >getHeight()) y2=10;
				
				repaint();
			}
		}
	}

	public static void main(String[] args) {
		new CombatPlaneGameEx1_3();
	}

}
