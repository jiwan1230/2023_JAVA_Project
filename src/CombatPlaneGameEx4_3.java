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

// 초기 화면에서 성인인증 부분 추가
//최종 코드
public class CombatPlaneGameEx4_3 extends JFrame {
	
	private StartPanel startPanel;
    private MyPanel myPanel;
    private Vector<EnemyPlane> enemyPlane;
    private EnemyPlaneThread enemyPlaneThread;
    
    private JLabel gameTimeLabel;
    private JLabel countdownLabel;
    private JPanel infoPanel;
    
    private Timer_Up_Thread timer_Up;
    private Count_Down_Thread count_Down;
    
    //오디오 파일 사용을 위한 p786 예제 14-2 응용
    private Clip clip;
    
    // 파괴된 enemyPlane 수를 카운트하는 용도
    int count_Break =0;
    // 게임이 진행된 시간
    int gameTimeInSeconds = 0;
    // 다음 라운드까지 남은 시간
    int countdown = 10;
    // 초기에 생성되는 적의 숫자
    int enemy_num =30;
    // 라운드가 지날 때 추가로 생성되는 적의 숫자
    int extra_enemy =10;
    // 라운드가 지날 때 적의 추가 스피드
    public double extra_speed = 2.4;
    
    // 내가 조종하는 비행기 class
    private CombatPlane playerPlane;
    
    public CombatPlaneGameEx4_3() {
        setTitle("Survive in GUNGDONG");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 500);
        //Container c = getContentPane();
        //c.add(startPanel, BorderLayout.CENTER); 이렇게도 되지만 밑에처럼 해도 가능.
        
        startPanel = new StartPanel(this);
        add(startPanel, BorderLayout.CENTER);
        
        setLocationRelativeTo(null);
        setVisible(true);
    }
    //게임 시작 버튼이 눌렸을 때 실행되는 부분
    public void startGame() {
    	remove(startPanel);
    	setSize(500, 600);
    	
    	
    	//p.403 EnemyPlane class를 다루는 Vector<enemyPlane> 컬랙션 이용
    	enemyPlane = new Vector<>();
        for (int i = 0; i < enemy_num; i++) {
            enemyPlane.add(new EnemyPlane());
        }
        
        myPanel = new MyPanel();
        add(myPanel, BorderLayout.CENTER);
        
        gameTimeLabel = new JLabel("Game Time: 0 sec        ");
        countdownLabel = new JLabel("< 1 > Round : 0 sec");
        //시간과 타이머를 담을 JPanel 생성
        infoPanel = new JPanel();
        infoPanel.add(gameTimeLabel,BorderLayout.WEST);
        infoPanel.add(countdownLabel,BorderLayout.EAST);
        add(infoPanel, BorderLayout.NORTH);

        setLocationRelativeTo(null);
        setVisible(true);
        
        //timer thread 작동
        timer_Up = new Timer_Up_Thread();
        timer_Up.start();
        
        //countdown thread 작동
        count_Down = new Count_Down_Thread();
        count_Down.start();
        
        enemyPlaneThread = new EnemyPlaneThread(myPanel);
        enemyPlaneThread.start();
        
        //p. 573 예제 10-10 MouseAdapter 이용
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
        
        public StartPanel(final CombatPlaneGameEx4_3 parent) {
        	loadAudio("audio/CombatStartAudio.wav");
            
        	//p.550  익명 클래스로 이벤트 리스너 작성하기
        	startButton = new JButton("시작");
            startButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed (ActionEvent e) {
                    clip.stop();
                    loadAudio("audio/CombatAudio.wav");
                	parent.startGame();  // 부모 프레임의 startGame 메서드 호출
                }
            });
            startButton.setEnabled(false);
            gameGuide = new JButton("게임 방법");
            gameGuide.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed (ActionEvent e) {
                	displayGameGuide();
                }
            });
            //JCheckBox 구현해서 성인인증 해야 게임 시작하게 만들기
            JCheckBox check_age = new JCheckBox("만 19세 이상인가요? ");
            check_age.addItemListener(new ItemListener() {
            	@Override
				public void itemStateChanged(ItemEvent e) {
            		if(e.getStateChange() == ItemEvent.SELECTED) {
            			startButton.setEnabled(true);
            		}
				}
            });
            JPanel tool = new JPanel();
            tool.add(check_age);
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
    //p 465 버퍼 입출력 
    private void displayGameGuide() {
        File file = new File("TextFile\\GameGuide_GungDong.txt");
        StringBuilder content = new StringBuilder();

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line; 
            while ((line = br.readLine()) != null) {
                content.append(line).append("\n");
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "게임 가이드를 불러오는 중 오류가 발생했습니다.", "오류", JOptionPane.ERROR_MESSAGE);
            return;
        }
        JOptionPane.showMessageDialog(this, content.toString(), "게임 가이드", JOptionPane.INFORMATION_MESSAGE);
    }

    
    //571 예제
    //p.555 implement 말고 extends MouseAdapter로 변경
     class MyPlaneListener extends MouseAdapter{ //implements MouseListener, MouseMotionListener{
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
        //화면에 나올 수 있는 총알의 수를 제한
        int bullet_left = 20;
        
        public void updatePosition(int mouseX, int mouseY) {
            x = mouseX - width / 2;
            y = mouseY - height / 2;
        }
        //
        public void fire() {
        	if(bullets.size() < bullet_left) {
        	loadAudio("audio/shouting.wav");
        	bullets.add(new Bullet(x + width/2, y)); //비행기 중앙에서 나올 수 있게 조절
        	}
        }
        //적의 좌표와 Bullet의 좌표를 비교하여 true false 리턴
        public boolean is_Crushed_Player_enemy(EnemyPlane enemy) {
        	return(( (x <= enemy.x + enemy.width) && (x + width >= enemy.x) )
        			&&( ( y <= enemy.y + enemy.height) && (y + height >= enemy.y) ));
        }
        
        //Bullet과 enemyPlane의 값을 비교하고 삭제하기 좋게 Iterator 사용
        //p.410 예제 7-4 참고
        public void appear(Graphics g , Vector<EnemyPlane> enemyPlane) {
            g.drawImage(planeImg, x, y, width, height, null);
            Iterator <Bullet> bulletIterator = bullets.iterator();
            while (bulletIterator.hasNext()) {
                Bullet bullets = bulletIterator.next();
                bullets.move();
                bullets.appear(g);
                //총알 생성
               
                //enemyPlane을 iterator를 통해 bullet과의 좌표를 확인하여 부딪혔다면 remove를 통해서 Vector에서 삭제
                Iterator<EnemyPlane> enemyPlaneIterator = enemyPlane.iterator();
                
                while (enemyPlaneIterator.hasNext()) {
                    EnemyPlane enemy = enemyPlaneIterator.next();
                    if (bullets.is_Crashed_Bullet_Plane(enemy)) {
                    	bulletIterator.remove();  // 총알 삭제
                    	enemyPlaneIterator.remove(); 
                    	count_Break++;
                    	// 부딪혔을때의 이미지는 thread로 몇 초 유지하고 사라지게 구현하려 했는데
                    	// repaint 덕분에 잠깐 존재했다게 삭제됨
                    	g.drawImage(CrushImg, enemy.x, enemy.y, enemy.width+20, enemy.height,null);
                    } 
                }
            }
            // 나의 비행기와 적 비행기의 접촉 여부를 파악하고 접촉했다면 더이상 부딪히지 않게 나의 비행기를 화면 밖으로 이동시킴.
            for(EnemyPlane enemyPlanes : enemyPlane) {
            	if(is_Crushed_Player_enemy(enemyPlanes)) {
            		this.x = getWidth()+10; this.y=getHeight()+10;
            		endGame();
            	}
            }
           // 총알이 밖으로 나갔다면 총알을 더 생성할 수 있게 Vector에서 삭제.
            // 인터넷 참고 bullets.removeObject()를 사용하고 싶었지만 포기
            bullets.removeIf(Bullet::isOutOfScreen); 	
            
        }
    }  
    
    private void endGame() {
    	loadAudio("audio/endGameSound.wav");
    	//죽는 순간 시간과 타이머 종료
    	count_Down.interrupt();
    	timer_Up.interrupt();
    	
    	//생존 시간이 나의 점수
    	String score = gameTimeLabel.getText();
    	// p. 769 메시지 다이얼로그 참고 예제 14-8 
    	int result = JOptionPane.showConfirmDialog(myPanel, " =========<< Game Over >>=========\n < Your Record >\n "
    			+ "뿌신 소주 : " +count_Break+ 
    			"\n " + score + 
    			" \n 다시 도전하시겠습니까? ","Game Over",JOptionPane.YES_NO_OPTION);
    	 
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
    	//정해진 speed만큼 위로 이동
    	public void move() {
    		y -= speed;
    	}
    	public void appear(Graphics g) {
    		
    		g.drawImage(playerPlane.BulletImg, x, y, width, height,null);
    		
    	}
    	// 총알이 화면 밖을 나갔는지 확인
    	public boolean isOutOfScreen() {
    	    return y + height < 0;
    	}
    	public boolean is_Crashed_Bullet_Plane(EnemyPlane enemy) {
			return(( (x <= enemy.x + enemy.width) && (x + width >= enemy.x) )
        			&&( ( y <= enemy.y + enemy.height) && (y + height >= enemy.y) ));
			
    	}// plane 영역에 bullet이 들어가면 true 아니면 false
    	
    }
    
    //EnemyPlane의 움직임을 50ms마다 업데이트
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
    //p.654 이미지 그리기 부분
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
    			gameTimeLabel.setText("생존 시간: " + n + " 초    ");
    			n++;
    			try{
    				Thread.sleep(1000);
    			}
    			catch(InterruptedException e) {
    				return;
    			}
    			if(n==35) {
    				Game_Clear();
    			}
    		}
    	}
    }
    //p.770 예제 14-8 참고
    private void Game_Clear() {
    	count_Down.interrupt();
    	timer_Up.interrupt();
    	enemyPlane.clear();
    	String score = gameTimeLabel.getText();
    	int result = JOptionPane.showConfirmDialog(myPanel, "축하드립니다. 궁동에서 살아남으셨습니다!!\n 기록을 보시겠습니까?","Game Clear",
    			JOptionPane.YES_NO_OPTION);
    	
    	if (result == JOptionPane.YES_OPTION) {
    		JOptionPane.showMessageDialog(myPanel, "<Your Record> \n 뿌신 소주 : " + count_Break+ "\n " + score , 
    				"Your Record" ,JOptionPane.PLAIN_MESSAGE);
    		 System.exit(0);
        } else {
       	 
            System.exit(0);
        }
    }
    
    class Count_Down_Thread extends Thread{
    	@Override
    	public void run() {
    		int round = 1;
    		int m = 10;
    		while(true) {
    			countdownLabel.setText("< "+ round + " >    다음 라운드까지: " + m + " 초");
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
    //시간과 타이머는 그대로 두고 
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
    // 모든 값들을 초기화 지금 panel들을 전부 삭제하고 다시 생성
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
        new CombatPlaneGameEx4_3();
    }
}
