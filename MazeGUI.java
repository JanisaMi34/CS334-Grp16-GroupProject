package edu.txst.project;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.File;

/**
 * Provides the graphical user interface for the maze game, handling menu actions, 
 * keyboard movement, score calculation, and board rendering.
 * 
 * MazeGUI
 */
public class MazeGUI extends JFrame {
	private Board originalBoard;
	private Board currentBoard;
	private GameEngine engine;
	private GamePanel gamePanel;
	private InfoPanel infoPanel;
	private JMenuItem resetItem;
	private int stepCounter;  // local variable to track steps taken
	private int coinCounter;  // local variable to store the number of coins collected
	private String[] options = {"Yes", "No"};

	/**
	 * Initializes the main game window, menu bar, display panels, and keyboard listeners.
	 */
	public MazeGUI() {
		setTitle("16-Bit Maze");
		setSize(640, 480); // Adjusted for 10x5 grid with scaling
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null);

		initMenu();

		infoPanel = new InfoPanel();
		gamePanel = new GamePanel();
		add(infoPanel, BorderLayout.NORTH);
		add(gamePanel, BorderLayout.CENTER);

		// Handles keyboard input
		addKeyListener(new KeyAdapter() {
			/**			
			 * Handles arrow key presses to move the player and check for victory.
			 * 
			 * @param e the key event
			 */
			@Override
			public void keyPressed(KeyEvent e) {
				if (engine == null)
					return;

				switch (e.getKeyCode()) {
					case KeyEvent.VK_UP -> engine.movePlayer(-1, 0);
					case KeyEvent.VK_DOWN -> engine.movePlayer(1, 0);
					case KeyEvent.VK_LEFT -> engine.movePlayer(0, -1);
					case KeyEvent.VK_RIGHT -> engine.movePlayer(0, 1);
				}
				stepCounter = currentBoard.stepCounter.getSteps();  // pull step counter from stepcounter class
				infoPanel.setInfoSteps(stepCounter);				// update the info panel with the current step count
				coinCounter = engine.getCoins();  					// pull coin counter directly from engine class
				infoPanel.setInfoCoins(coinCounter);				// update the info panel with the current coin count

				gamePanel.repaint();

				// Check for victory
				// FIXED: Score calculation: score = (steps * -1) + (coins * 5)
				if (engine.playerWins()) {
					int steps = currentBoard.stepCounter.getSteps();
					int coins = engine.getCoins();
					int totalPoints = (steps * -1) + (coins * 5);

					JOptionPane.showMessageDialog(MazeGUI.this,
							"Congratulations! You found the exit.\nYou got " + totalPoints + "points",
							"Level Complete", JOptionPane.INFORMATION_MESSAGE);
				
					// Optional: Disable engine to prevent movement after win
					int choice = JOptionPane.showOptionDialog(MazeGUI.this,"Would you like to restart?","Level Complete",JOptionPane.DEFAULT_OPTION,
						JOptionPane.QUESTION_MESSAGE,
						null,
						options,
						options[0]
					);

					if (choice == 0){
						resetGame();
					}
					else if (choice == 1){
					engine = null;
					currentBoard = null;		// extra cleaning, not necessarily necessary but may prevent duplication errors.

					resetItem.setEnabled(false);

					gamePanel.clearBoard();     // new method in gamePanel used to clear the board

					infoPanel.setInfoSteps(0);  // resets steps to 0
					infoPanel.setInfoCoins(0);	   // resets coins to 0

					}
				}
			}
		});
	}

	/**
	 * Builds the start up menu for application.
	 * 
	 */
	private void initMenu() {
		JMenuBar menuBar = new JMenuBar();
		JMenu gameMenu = new JMenu("Game");

		JMenuItem openItem = new JMenuItem("Open");
		resetItem = new JMenuItem("Reset");
		resetItem.setEnabled(false); // Disabled by default

		openItem.addActionListener(e -> openFile());
		resetItem.addActionListener(e -> resetGame());

		gameMenu.add(openItem);
		gameMenu.add(resetItem);
		menuBar.add(gameMenu);
		setJMenuBar(menuBar);
	}

	/**
	 * Opens the file for game level.
	 * 
	 */
	private void openFile() {
		JFileChooser fileChooser = new JFileChooser(System.getProperty("user.dir"));
		int result = fileChooser.showOpenDialog(this);

		if (result == JFileChooser.APPROVE_OPTION) {
			File selectedFile = fileChooser.getSelectedFile();
			CSVBoardLoader loader = new CSVBoardLoader();

			// Load and Store
			originalBoard = loader.load(selectedFile.getAbsolutePath());
			currentBoard = originalBoard.clone();
			engine = new GameEngine(currentBoard);

			resetItem.setEnabled(true);
			gamePanel.setBoard(currentBoard);
			gamePanel.repaint();
			// Reset coins
			infoPanel.setInfoCoins(0);
		}
	}

	/**
	 * Resets the current game back to default.
	 * 
	 */
	private void resetGame() {
		if (originalBoard != null) {
			currentBoard = originalBoard.clone();
			engine = new GameEngine(currentBoard);
			gamePanel.setBoard(currentBoard);
			gamePanel.repaint();
			// Reset Coins
			infoPanel.setInfoCoins(0);
			infoPanel.setInfoSteps(0);
		}
	}

	/**
	 * Inner class for information panel
	 * 
	 * InfoPanel
	 */
	private class InfoPanel extends JPanel {
		private JLabel infoSteps;
		private JLabel infoCoins;

		/**
		 * Panel that shows information about current game.
		 */
		public InfoPanel() {
			this.setLayout(new FlowLayout());
			this.add(new JLabel("Steps: "));
			// infoRemainingSteps is a label which value can be changed using its method
			// called
			// setText
			infoSteps = new JLabel("0");
			this.add(infoSteps);
			this.add(new JLabel("Coins: "));
			// infoCoins is a label which value can be changed using its method called
			// setText
			infoCoins = new JLabel("0");
			this.add(infoCoins);
		}

		/**
		 * Updates infoSteps to current number of steps taken.
		 * 
		 * @param remainingSteps steps taken
		 */
		public void setInfoSteps(int remainingSteps) {
			this.infoSteps.setText(Integer.toString(remainingSteps));
		}

		/**
		 * Returns the step information.
		 * 
		 * @return step information
		 */
		public int getInfoSteps() {
			return Integer.parseInt(this.infoSteps.getText());
		}

		/**
		 * Updates the coin information.
		 * 
		 * @param infoCoins coin information
		 */
		public void setInfoCoins(int infoCoins) {
			this.infoCoins.setText(Integer.toString(infoCoins));
		}

		/**
		 * Returns the coin information.
		 * 
		 * @return coin information
		 */
		public int getInfoCoins() {
			return Integer.parseInt(this.infoCoins.getText());
		}
	}

	/**
	 * Inner class for custom rendering
	 * 
	 * GamePanel
	 */
	private class GamePanel extends JPanel {
		private Board board;
		private final int TILE_SIZE = 64; // Scale up for visibility

		/**
		 * Sets the game board 
		 * 
		 * @param board the game board being rendered
		 */
		public void setBoard(Board board) {
			this.board = board;
		}

		/**
		 * Clears the game board
		 * 
		 */
		public void clearBoard(){
			this.board = null;
			repaint();
		}

		/**		
		 * Paints the game board
		 * 
		 */
		@Override
		protected void paintComponent(Graphics g) {
			super.paintComponent(g);
			if (board == null)
				return;

			for (int r = 0; r < 6; r++) {
				for (int c = 0; c < 10; c++) {
					int cell = board.getCell(r, c);
					drawTile(g, cell, c * TILE_SIZE, r * TILE_SIZE);
				}
			}
		}

		/**
		 * For a tile to be drawn, it takes the type and colors
		 * it depending on the given type.
		 * 
		 * @param g graphics for drawing
		 * @param type cell type
		 * @param x x coordinate
		 * @param y y coordinate
		 */
		private void drawTile(Graphics g, int type, int x, int y) {
			// Placeholder colors until you link the sprite loading logic
			switch (type) {
				case 0 -> g.setColor(Color.LIGHT_GRAY); // Floor
				case 1 -> g.setColor(Color.DARK_GRAY); // Wall
				case 2 -> g.setColor(Color.YELLOW); // Coin
				case 5 -> g.setColor(Color.MAGENTA); // Exit
				case 6 -> g.setColor(Color.BLUE); // Player
				case 7 -> g.setColor(Color.RED); // Hacker
				default -> g.setColor(Color.BLACK);
			}
			g.fillRect(x, y, TILE_SIZE, TILE_SIZE);
			g.setColor(Color.WHITE);
			g.drawRect(x, y, TILE_SIZE, TILE_SIZE); // Grid lines
		}
	}

	/**
	 * Launches maze game application
	 * 
	 * @param args arguments
	 */
	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> new MazeGUI().setVisible(true));
	}
}
