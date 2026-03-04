import javax.sound.sampled.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Iterator;
import java.util.Random;
import java.util.Vector;
import java.io.*;
import java.io.FileReader;
import java.io.BufferedReader;
import java.io.IOException;

// 신지완의 소주 피하기 게임으로 변경
// 파괴한 소주의 수를 결과에 출력
public class CombatPlaneGameEx4_1 extends JFrame {
	private StartPanel startPanel;
    private MyPanel myPanel;
    private Vector<EnemyPlane> enemyPlane;
    private EnemyPlaneThread enemyPlaneThread;
    
    private JLabel gameTimeLabel;
    private JLabel countdownLabel;
    private JPanel infoPanel;
    
    private Timer_Up_Thread timer_Up;
    private Count_Down_Thread count_Down;
    
    private Clip clip;
    
    int count_Break =0;
    
    int gameTimeInSeconds = 0;
    int countdown = 10;
    int enemy_num =30;
    int extra_enemy =10;
    public double extra_speed = 2.4;
    private CombatPlane playerPlane;
    
    public CombatPlaneGameEx4_1() {
        setTitle("Survive in GUNGDONG");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 500);
        
        
        startPanel = new StartPanel(this);
        add(startPanel, BorderLayout.CENTER);
        
        setLocationRelativeTo(null);
        setVisible(true);
    }
    public void startGame() {
    	remove(startPanel);
    	setSize(500, 600);
    	
    	
    	
    	enemyPlane = new Vector<>();
        for (int i = 0; i < enemy_num; i++) {
            enemyPlane.add(new EnemyPlane());
        }

        myPanel = new MyPanel();
        add(myPanel, BorderLayout.CENTER);

        gameTimeLabel = new JLabel("Game Time: 0 sec        ");
        countdownLabel = new JLabel("< 1 > Round : 0 sec");
        infoPanel = new JPanel();
        infoPanel.add(gameTimeLabel,BorderLayout.WEST);
        infoPanel.add(countdownLabel,BorderLayout.EAST);
        add(infoPanel, BorderLayout.NORTH);

        setLocationRelativeTo(null);
        setVisible(true);

        timer_Up = new Timer_Up_Thread();
        timer_Up.start();
        count_Down = new Count_Down_Thread();
        count_Down.start();
        
        enemyPlaneThread = new EnemyPlaneThread(myPanel);
        enemyPlaneThread.start();
        
        
        playerPlane = new CombatPlane();
        MyPlaneListener listener = new MyPlaneListener();
        
        myPanel.addMouseListener(listener);
        myPanel.addMouseMotionListener(listener); 
    }
    
    
    //p.642 
    class StartPanel extends JPanel {
        private JButton startButton;
        private JButton gameGuide;
        
        private ImageIcon StartPage = new ImageIcon("images/StartPage_GungDong.jpg");
        private Image StartPageImg = StartPage.getImage();
        
        public void paintComponent(Graphics g) {
        	super.paintComponent(g);
        	g.drawImage(StartPageImg, 0, 0, getWidth(), getHeight(), this);
        	}
        
        public StartPanel(final CombatPlaneGameEx4_1 parent) {
        	loadAudio("audio/CombatStartAudio.wav");
            
        	
        	startButton = new JButton("시작");
            startButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    clip.stop();
                    loadAudio("audio/CombatAudio.wav");
                	parent.startGame();  // 부모 프레임의 startGame 메서드 호출
                }
            });
            gameGuide = new JButton("게임 방법");
            gameGuide.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                	displayGameGuide();
                }
            });
            JPanel tool = new JPanel();
            tool.add(startButton);
            tool.add(gameGuide);
            setLayout(new BorderLayout());
            add(tool,BorderLayout.SOUTH);
        }
    }
    // 저장해둔 파일에서 게임 방법 가져오기
    
    //예제 14-12 오디오
    private void loadAudio(String pathName) {
    	try {
    		clip = AudioSystem.getClip();
    		File audioFile =new File(pathName);
    		AudioInputStream audioStream = AudioSystem.getAudioInputStream(audioFile);
    		clip.open(audioStream);
    		clip.start();
    	}
    	catch (LineUnavailableException e) { e.printStackTrace();}
    	catch (UnsupportedAudioFileException e) { e.printStackTrace();}
    	catch (IOException e) { e.printStackTrace();}
    }
    private void displayGameGuide() {
        File file = new File("TextFile\\GameGuide.txt");
        StringBuilder content = new StringBuilder();

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                content.append(line).append("\n");
            }
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "게임 가이드를 불러오는 중 오류가 발생했습니다.", "오류", JOptionPane.ERROR_MESSAGE);
            return;
        }
        JOptionPane.showMessageDialog(this, content.toString(), "게임 가이드", JOptionPane.INFORMATION_MESSAGE);
    }

    
    //571 예제
     class MyPlaneListener extends MouseAdapter{
    	public void mousePressed(MouseEvent e) {
    		playerPlane.fire();
    	}
    	public void mouseMoved(MouseEvent e) {
            playerPlane.updatePosition(e.getX(), e.getY());
    	}
		
    }

    class CombatPlane { //내가 조종하는 비행기
        private ImageIcon planeIcon = new ImageIcon("images/zzawan.png");
        private Image planeImg = planeIcon.getImage();
        private ImageIcon BulletIcon = new ImageIcon("images/fist.png");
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
        	loadAudio("audio/shouting.wav");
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
                    	count_Break++;
                    	g.drawImage(CrushImg, enemy.x, enemy.y, enemy.width+20, enemy.height,null);
                    }
                    
                }
                // 총알과 적 비행기 충돌 감지와 삭제
            }
            for(EnemyPlane enemyPlanes : enemyPlane) {
            	if(is_Crushed_Player_enemy(enemyPlanes)) {
            		this.x = getWidth()+10; this.y=getHeight()+10;
            		endGame();
            	}
            }
           
            bullets.removeIf(Bullet::isOutOfScreen); 	// 인터넷 참고 bullets.removeObject()를 사용하고 싶었지만 포기
            
        }
    }  
    
    private void endGame() {
    	loadAudio("audio/endGameSound.wav");
    	//죽는 순간 시간 종료
    	count_Down.interrupt();
    	timer_Up.interrupt();
    	
    	String score = gameTimeLabel.getText();
    	// p. 769 메시지 다이얼로그 참고 예제 14-8 
    	int result = JOptionPane.showConfirmDialog(myPanel, " =========<< Game Over >>=========\n < Your Record >\n "
    			+ "Break SoJu : " +count_Break+ 
    			"\n Survived " + score + 
    				" \n Retry?","Game Over",JOptionPane.YES_NO_OPTION);
    	 
    	 if (result == JOptionPane.YES_OPTION) {
    		 clip.stop();
    		 total_restartGame();
         } else {
        	 
             System.exit(0);
         }
    }
    class Bullet{
    	private int x;
    	private int y;
    	private int width =20, height =22;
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
        private ImageIcon icon = new ImageIcon("images/gungdong.jpg");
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
        private ImageIcon enemyIcon = new ImageIcon("images/soju.png");
        private Image enemyImg = enemyIcon.getImage();

        private int x;
        private int y = 0;
        private int width = 25, height = 60;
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
    // 타이머 구현한 부분
    //p.696 예제 13-1
    class Timer_Up_Thread extends Thread{
    	@Override
    	public void run() {
    		int n = 0;
    		while(true) {
    			gameTimeLabel.setText("Game Time: " + n + " sec    ");
    			n++;
    			try{
    				Thread.sleep(1000);
    			}
    			catch(InterruptedException e) {
    				return;
    			}
    		}
    	}
    }
    class Count_Down_Thread extends Thread{
    	@Override
    	public void run() {
    		int round = 1;
    		int m = 10;
    		while(true) {
    			countdownLabel.setText("< "+ round + " >     Round : " + m + " sec");
    			m--;
    			try{
    				Thread.sleep(1000);
    			}
    			catch(InterruptedException e) {
    				return;
    			}
    			if(m == 0) {
    				restartGame();
    				m = 10;
    				round ++;
    			}
    		}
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
    private void total_restartGame() {
    	remove(infoPanel);
    	count_Down.interrupt();
    	timer_Up.interrupt();
    	enemyPlaneThread.interrupt();
    	remove(myPanel);
    	enemyPlane.clear();
    	gameTimeInSeconds = 0;
        countdown = 10;
        enemy_num =30;
        extra_enemy =10;
        extra_speed = 2.4;
        count_Break = 0;
        
    	startGame();
    }
    

    // ================ main ===============
    public static void main(String[] args) {
        new CombatPlaneGameEx4_1();
    }
}
