import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Random;
import java.util.Vector;
//위에 라벨을 통해 생존 시간과 다음 레벨 까지 남은 시간을 표시하게 만들었습니다. 
public class CombatPlaneGameEx2_1 extends JFrame {
    private MyPanel myPanel;
    private Vector<EnemyPlane> enemyPlane;
    private JLabel gameTimeLabel;
    private JLabel countdownLabel;
    int gameTimeInSeconds = 0;
    int countdown=10;

    public CombatPlaneGameEx2_1() {
        setTitle("CombatPlaneGameEX1");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 700);

        enemyPlane = new Vector<>();
        for (int i = 0; i < 30; i++) {
            enemyPlane.add(new EnemyPlane());
        }

        myPanel = new MyPanel();
        add(myPanel, BorderLayout.CENTER);

        gameTimeLabel = new JLabel("Game Time: 0 sec");
        countdownLabel = new JLabel("Countdown: 30 sec");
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
        }
    }

    class EnemyPlane {
        private ImageIcon enemyIcon = new ImageIcon("images/enemyPlane333.png");
        private Image enemyImg = enemyIcon.getImage();

        private int x;
        private int y = 0;
        private int width = 30, height = 60;
        private double speed;
        private int mode;
        private Random random = new Random();

        private EnemyPlane() {
            x = random.nextInt(getWidth());
            mode = random.nextInt(3) - 1;
            speed = random.nextDouble() * 3 + 2.4;
        }

        public void attack() {
            y += speed;
            x += mode;
            if (y > getHeight()) {
                y = 0;
                x = random.nextInt(getWidth());
                mode = random.nextInt(3) - 1;
                speed = random.nextDouble() * 3 + 2.4;
            }
            if (x < 0 || x > getWidth() - 35)
                mode = -mode;
        }

        public void appear(Graphics g) {
            g.drawImage(enemyImg, x, y, width, height, null);
        }
    }
    class TimerActionListener implements ActionListener{
    	@Override
		public void actionPerformed(ActionEvent e) {
    		gameTimeInSeconds++;
    		gameTimeLabel.setText("Game Time: " + gameTimeInSeconds + " sec");
    	
    		countdown--;
    		countdownLabel.setText("Countdown: " + countdown + " sec");
        
    		if (countdown == 0) countdown = 10;
    	
    	}
    }
    // ================ main ===============
    public static void main(String[] args) {
        new CombatPlaneGameEx2_1();
    }
}