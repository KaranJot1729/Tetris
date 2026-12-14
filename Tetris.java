package Tetris;

import java.util.Random;
import java.util.Scanner;

public class Tetris {

    static final int WIDTH = 10;
    static final int HEIGHT = 20;

    static char[][] board = new char[HEIGHT][WIDTH];

    static final String[][] SHAPES = {
        {
            "....",
            "XXXX",
            "....",
            "...."
        },
        {
            "X...",
            "XXX.",
            "....",
            "...."
        },
        {
            "..X.",
            "XXX.",
            "....",
            "...."
        },
        {
            "XX..",
            "XX..",
            "....",
            "...."
        },
        {
            ".XX.",
            "XX..",
            "....",
            "...."
        },
        {
            ".X..",
            "XXX.",
            "....",
            "...."
        },
        {
            "XX..",
            ".XX.",
            "....",
            "...."
        }
    };

    static Random random = new Random();
    static Scanner scanner = new Scanner(System.in);

    static int[][] piece;
    static int pieceX, pieceY;

    static int score = 0;
    static boolean gameOver = false;

    public static void main(String[] args) {

        System.out.println("================================");
        System.out.println("          JAVA TETRIS");
        System.out.println("================================");
        System.out.println();
        System.out.println("CONTROLS:");
        System.out.println("A = Left");
        System.out.println("D = Right");
        System.out.println("S = Down");
        System.out.println("W = Rotate");
        System.out.println("Q = Quit");
        System.out.println();
        System.out.println("Press ENTER to start...");

        scanner.nextLine();

        initializeBoard();
        spawnPiece();

        while (!gameOver) {

            drawBoard();

            System.out.print("Move: ");

            String input = scanner.nextLine().toLowerCase();

            if (input.isEmpty()) {
                input = "s";
            }

            char command = input.charAt(0);

            switch (command) {

                case 'a':
                    move(-1, 0);
                    break;

                case 'd':
                    move(1, 0);
                    break;

                case 's':
                    if (move(0, 1)) {
                        score++;
                    }
                    break;

                case 'w':
                    rotate();
                    break;

                case 'q':
                    gameOver = true;
                    break;

                default:
                    System.out.println("Invalid command!");
                    break;
            }

            // Automatic falling
            if (!gameOver) {

                if (!move(0, 1)) {

                    lockPiece();

                    clearLines();

                    spawnPiece();
                }
            }
        }

        drawBoard();

        System.out.println();
        System.out.println("================================");
        System.out.println("            GAME OVER");
        System.out.println("================================");
        System.out.println("Final Score: " + score);
        System.out.println("Thanks for playing!");
    }

    // Initialize empty board
    static void initializeBoard() {

        for (int y = 0; y < HEIGHT; y++) {

            for (int x = 0; x < WIDTH; x++) {

                board[y][x] = '.';
            }
        }
    }

    // Generate random piece
    static void spawnPiece() {

        String[] shape = SHAPES[random.nextInt(SHAPES.length)];

        piece = new int[4][4];

        for (int y = 0; y < 4; y++) {

            for (int x = 0; x < 4; x++) {

                if (shape[y].charAt(x) == 'X') {

                    piece[y][x] = 1;
                }
            }
        }

        pieceX = WIDTH / 2 - 2;
        pieceY = 0;

        if (collision(pieceX, pieceY, piece)) {

            gameOver = true;
        }
    }

    // Check collisions
    static boolean collision(int x, int y, int[][] shape) {

        for (int py = 0; py < 4; py++) {

            for (int px = 0; px < 4; px++) {

                if (shape[py][px] == 0) {
                    continue;
                }

                int bx = x + px;
                int by = y + py;

                if (bx < 0 || bx >= WIDTH || by >= HEIGHT) {

                    return true;
                }

                if (by >= 0 && board[by][bx] != '.') {

                    return true;
                }
            }
        }

        return false;
    }

    // Move current piece
    static boolean move(int dx, int dy) {

        if (!collision(pieceX + dx, pieceY + dy, piece)) {

            pieceX += dx;
            pieceY += dy;

            return true;
        }

        return false;
    }

    // Rotate current piece
    static void rotate() {

        int[][] rotated = new int[4][4];

        for (int y = 0; y < 4; y++) {

            for (int x = 0; x < 4; x++) {

                rotated[x][3 - y] = piece[y][x];
            }
        }

        if (!collision(pieceX, pieceY, rotated)) {

            piece = rotated;
        }
    }

    // Lock piece into board
    static void lockPiece() {

        for (int y = 0; y < 4; y++) {

            for (int x = 0; x < 4; x++) {

                if (piece[y][x] == 1) {

                    int bx = pieceX + x;
                    int by = pieceY + y;

                    if (by >= 0 && by < HEIGHT &&
                        bx >= 0 && bx < WIDTH) {

                        board[by][bx] = '#';
                    }
                }
            }
        }
    }

    // Clear completed lines
    static void clearLines() {

        int lines = 0;

        for (int y = HEIGHT - 1; y >= 0; y--) {

            boolean full = true;

            for (int x = 0; x < WIDTH; x++) {

                if (board[y][x] == '.') {

                    full = false;
                    break;
                }
            }

            if (full) {

                lines++;

                for (int row = y; row > 0; row--) {

                    board[row] = board[row - 1].clone();
                }

                for (int x = 0; x < WIDTH; x++) {

                    board[0][x] = '.';
                }

                y++;
            }
        }

        score += lines * 100;
    }

    // Draw game board
    static void drawBoard() {

        // Clear terminal
        System.out.print("\033[H\033[2J");
        System.out.flush();

        System.out.println("========== TETRIS ==========");
        System.out.println("Score: " + score);

        System.out.println("┌──────────────────────────────┐");

        for (int y = 0; y < HEIGHT; y++) {

            System.out.print("│");

            for (int x = 0; x < WIDTH; x++) {

                char display = board[y][x];

                // Draw falling piece
                for (int py = 0; py < 4; py++) {

                    for (int px = 0; px < 4; px++) {

                        if (piece[py][px] == 1 &&
                            pieceX + px == x &&
                            pieceY + py == y) {

                            display = '@';
                        }
                    }
                }

                // Draw box blocks
                if (display == '.') {

                    System.out.print("   ");

                } else {

                    System.out.print("[ ]");
                }
            }

            System.out.println("│");
        }

        System.out.println("└──────────────────────────────┘");

        System.out.println();
        System.out.println("A = LEFT    D = RIGHT");
        System.out.println("W = ROTATE  S = DOWN");
        System.out.println("Q = QUIT");
    }
}
