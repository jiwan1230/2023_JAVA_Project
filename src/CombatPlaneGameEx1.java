import javax.swing.*;
import java.awt.*;
public class CombatPlaneGameEx1 extends JFrame {
	private MyPanel myPanel;
	
	public CombatPlaneGameEx1 () {
		setTitle("CombatPlaneGameEX1");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setSize(900, 600);
		
		myPanel = new MyPanel();
		add(myPanel, BorderLayout.CENTER);
		setLocationRelativeTo(null); 
		setVisible(true);
	}
	
	class MyPanel extends JPanel {
		
		// p.659 참조
		private ImageIcon icon = new ImageIcon("images/sky.jpg");
		private Image img = icon.getImage();

		public void paintComponent(Graphics g) {
			super.paintComponent(g);
			g.drawImage(img, 0, 0, getWidth(), getHeight(), this);
		}
	}

	public static void main(String[] args) {
		new CombatPlaneGameEx1();
	}

}
