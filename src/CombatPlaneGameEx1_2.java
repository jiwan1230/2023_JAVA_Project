import javax.swing.*;
import java.awt.*;
public class CombatPlaneGameEx1_2 extends JFrame {
	private MyPanel myPanel;
	private int x =400, y=10;
	private int width = 30, height =60;
	
	public CombatPlaneGameEx1_2() {
		setTitle("CombatPlaneGameEX1");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setSize(600, 900);
		
		myPanel = new MyPanel();
		add(myPanel, BorderLayout.CENTER);
		setLocationRelativeTo(null); // �쐢�룄�슦 �솕硫댁쓽 以묒븰�뿉 �굹�삤寃� �븯湲�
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
			g.drawImage(enemyImg, x, y,width, height, this);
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
				y += 3;
				if(y >getHeight()) y=10;
				
				repaint();
			}
		}
	}

	public static void main(String[] args) {
		new CombatPlaneGameEx1_2();
	}

}
