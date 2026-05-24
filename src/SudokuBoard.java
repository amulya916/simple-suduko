import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class SudokuBoard {
	private final static JTextField[][] cells = new JTextField[9][9];
    private final static int[][] puzzle = {
    		{5, 3, 0, 0, 7, 0, 0, 0, 0},
            {6, 0, 0, 1, 9, 5, 0, 0, 0},
            {0, 9, 8, 0, 0, 0, 0, 6, 0},
            {8, 0, 0, 0, 6, 0, 0, 0, 3},
            {4, 0, 0, 8, 0, 3, 0, 0, 1},
            {7, 0, 0, 0, 2, 0, 0, 0, 6},
            {0, 6, 0, 0, 0, 0, 2, 8, 0},
            {0, 0, 0, 4, 1, 9, 0, 0, 5},
            {0, 0, 0, 0, 8, 0, 0, 7, 9}
    };

	public static void main(String[] args) {
		JFrame fr = new JFrame("Sudoku");
		fr.setSize(900,650);
		fr.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		
		JPanel p = new JPanel();
		GridLayout gl = new GridLayout(9,9);
		p.setLayout(gl);
		p.setVisible(true);
		p.setBorder(BorderFactory.createTitledBorder("Sudoku Board"));
		Font font = new Font("SansSerif", Font.BOLD, 20);
		
		for(int row=0;row<9;row++) {
			for(int col = 0;col<9;col++) {
				JTextField cell = new JTextField();
				cell.setFont(font);
				cell.setHorizontalAlignment(JTextField.CENTER);
				
				if(puzzle[row][col] != 0) {
					cell.setText(String.valueOf(puzzle[row][col]));
					cell.setEditable(false);
					cell.setBackground(Color.gray);
				}
				
				cells[row][col] = cell;
				p.add(cell);
				
			}
		}
		
		JButton checkButton = new JButton("Check");
		checkButton.setAlignmentX(Component.CENTER_ALIGNMENT);
		checkButton.addActionListener(e -> {
            if (isValidSudoku()) {
                JOptionPane.showMessageDialog(fr, "Congratulations! Sudoku is correct.");
            } else {
                JOptionPane.showMessageDialog(fr, "There are errors. Please try again.");
            }
        });
        
		JButton solveButton = new JButton("Solve");
		solveButton.setAlignmentX(Component.CENTER_ALIGNMENT);
		solveButton.addActionListener(e -> {
		    int[][] board = new int[9][9];

		    // Get current board state
		    for (int i = 0; i < 9; i++) {
		        for (int j = 0; j < 9; j++) {
		            String text = cells[i][j].getText().trim();
		            board[i][j] = text.isEmpty() ? 0 : Integer.parseInt(text);
		        }
		    }

		    // Solve using backtracking
		    if (solveSudoku(board)) {
		        for (int i = 0; i < 9; i++)
		            for (int j = 0; j < 9; j++) {
		                cells[i][j].setText(String.valueOf(board[i][j]));
		        		if (puzzle[i][j] == 0) { 
		        			cells[i][j].setBackground(Color.cyan); 
		        		}
		            }
		    } else {
		        JOptionPane.showMessageDialog(fr, "No solution exists for this puzzle.");
		    }
		});
		JButton resetButton = new JButton("Reset");
		resetButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        resetButton.addActionListener(e -> resetBoard());
		
		JPanel rightPanel = new JPanel();
		rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
		rightPanel.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
		
		Dimension buttonSize = new Dimension(160, 40);
		checkButton.setMaximumSize(buttonSize);
		solveButton.setMaximumSize(buttonSize);
		resetButton.setMaximumSize(buttonSize);

		
        rightPanel.add(Box.createVerticalGlue());
        rightPanel.add(checkButton);
        rightPanel.add(Box.createRigidArea(new Dimension(50, 50)));
        rightPanel.add(solveButton);
        rightPanel.add(Box.createRigidArea(new Dimension(50, 50)));
        rightPanel.add(resetButton);
        rightPanel.add(Box.createVerticalGlue());

        fr.add(p, BorderLayout.CENTER);
        fr.add(rightPanel, BorderLayout.EAST);
        
	
		fr.setLocationRelativeTo(null);
		fr.setVisible(true);
	}
	
	private static boolean isValidSudoku() {
	    int[][] board = new int[9][9];
	    boolean valid = true;

	    try {
	        for (int i = 0; i < 9; i++)
	            for (int j = 0; j < 9; j++) {
	                String text = cells[i][j].getText().trim();
	                board[i][j] = text.isEmpty() ? 0 : Integer.parseInt(text);
	                if (board[i][j] < 0 || board[i][j] > 9)
	                    return false;
	            }
	    } catch (NumberFormatException e) {
	        return false;
	    }

	    // Reset all user cells to white before checking
	    for (int i = 0; i < 9; i++)
	        for (int j = 0; j < 9; j++)
	            if (puzzle[i][j] == 0)
	                cells[i][j].setBackground(Color.WHITE);

	    for (int i = 0; i < 9; i++) {
	        int[] count = new int[10];
	        for (int j = 0; j < 9; j++) {
	            int val = board[i][j];
	            if (val != 0) count[val]++;
	        }
	        for (int j = 0; j < 9; j++) {
	            int val = board[i][j];
	            if (val != 0 && count[val] > 1 && puzzle[i][j] == 0) {
	                cells[i][j].setBackground(Color.RED);
	                valid = false;
	            }
	        }
	    }

	    for (int i = 0; i < 9; i++) {
	        int[] count = new int[10];
	        for (int j = 0; j < 9; j++) {
	            int val = board[j][i];
	            if (val != 0) count[val]++;
	        }
	        for (int j = 0; j < 9; j++) {
	            int val = board[j][i];
	            if (val != 0 && count[val] > 1 && puzzle[j][i] == 0) {
	                cells[j][i].setBackground(Color.RED);
	                valid = false;
	            }
	        }
	    }

	    for (int block = 0; block < 9; block++) {
	        int[] count = new int[10];
	        int startRow = 3 * (block / 3);
	        int startCol = 3 * (block % 3);

	        for (int i = 0; i < 3; i++)
	            for (int j = 0; j < 3; j++) {
	                int row = startRow + i;
	                int col = startCol + j;
	                int val = board[row][col];
	                if (val != 0) count[val]++;
	            }

	        for (int i = 0; i < 3; i++)
	            for (int j = 0; j < 3; j++) {
	                int row = startRow + i;
	                int col = startCol + j;
	                int val = board[row][col];
	                if (val != 0 && count[val] > 1 && puzzle[row][col] == 0) {
	                    cells[row][col].setBackground(Color.RED);
	                    valid = false;
	                }
	            }
	    }

	    return valid;
	}


	
	private static void resetBoard() {
        for (int row = 0; row < 9; row++)
            for (int col = 0; col < 9; col++) {
                if (puzzle[row][col] == 0) {
                    cells[row][col].setText("");
                	cells[row][col].setBackground(Color.WHITE);
                }
                else {
                	cells[row][col].setBackground(Color.gray);
                }
            }
    }
	private static boolean solveSudoku(int[][] board) {
	    for (int row = 0; row < 9; row++) {
	        for (int col = 0; col < 9; col++) {
	            if (board[row][col] == 0) {
	                for (int num = 1; num <= 9; num++) {
	                    if (isSafe(board, row, col, num)) {
	                        board[row][col] = num;
	                        if (solveSudoku(board)) return true;
	                        else board[row][col] = 0; // backtrack
	                    }
	                }
	                return false;
	            }
	        }
	    }
	    return true;
	}

	private static boolean isSafe(int[][] board, int row, int col, int num) {
	    for (int i = 0; i < 9; i++) {
	        if (board[row][i] == num || board[i][col] == num) return false;
	    }

	    int startRow = row - row % 3;
	    int startCol = col - col % 3;

	    for (int i = 0; i < 3; i++)
	        for (int j = 0; j < 3; j++)
	            if (board[startRow + i][startCol + j] == num)
	                return false;

	    return true;
	}
	
}
