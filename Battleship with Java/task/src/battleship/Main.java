package battleship;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Main {

    private static final String[] SHIP_NAMES = {"Aircraft Carrier", "Battleship", "Submarine", "Cruiser", "Destroyer"};
    private static final int[] SHIP_LENGTHS = {5, 4, 3, 3, 2};

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Player player1 = new Player();
        Player player2 = new Player();

        if (!placeShips(scanner, player1, 1)) {
            return;
        }

        if (!passMove(scanner)) {
            return;
        }

        if (!placeShips(scanner, player2, 2)) {
            return;
        }

        if (!passMove(scanner)) {
            return;
        }

        Player attacker = player1;
        Player defender = player2;
        int attackerNumber = 1;
        while (true) {
            printCombatBoards(attacker);
            System.out.println("Player " + attackerNumber + ", it's your turn:");

            String coordinate;
            while (true) {
                coordinate = readLine(scanner);
                if (coordinate == null) {
                    return;
                }
                coordinate = coordinate.trim();
                if (!isValidCoordinate(coordinate)) {
                    System.out.println("Error! You entered the wrong coordinates! Try again:");
                    continue;
                }
                break;
            }

            coordinate = coordinate.toUpperCase();
            int row = coordinate.charAt(0) - 'A';
            int column = Integer.parseInt(coordinate.substring(1)) - 1;
            int shipId = defender.shipIds[row][column];
            boolean hit = shipId != 0;
            boolean newHit = hit && defender.board[row][column] == 'O';
            if (newHit) {
                defender.board[row][column] = 'X';
            } else if (!hit) {
                defender.board[row][column] = 'M';
            }
            attacker.fogBoard[row][column] = hit ? 'X' : 'M';

            boolean shipSunk = false;
            if (newHit && !defender.sunkShips[shipId - 1]) {
                shipSunk = true;
                for (int shipRow = 0; shipRow < defender.board.length; shipRow++) {
                    for (int shipColumn = 0; shipColumn < defender.board[shipRow].length; shipColumn++) {
                        if (defender.shipIds[shipRow][shipColumn] == shipId
                                && defender.board[shipRow][shipColumn] != 'X') {
                            shipSunk = false;
                        }
                    }
                }
                if (shipSunk) {
                    defender.sunkShips[shipId - 1] = true;
                    defender.shipsRemaining--;
                }
            }

            if (defender.shipsRemaining == 0) {
                System.out.println("You sank the last ship. You won. Congratulations!");
                return;
            } else if (shipSunk) {
                System.out.println("You sank a ship!");
            } else if (hit) {
                System.out.println("You hit a ship!");
            } else {
                System.out.println("You missed!");
            }

            if (!passMove(scanner)) {
                return;
            }

            Player oldAttacker = attacker;
            attacker = defender;
            defender = oldAttacker;
            attackerNumber = attackerNumber == 1 ? 2 : 1;
        }
    }

    private static boolean placeShips(Scanner scanner, Player player, int playerNumber) {
        System.out.println("Player " + playerNumber + ", place your ships on the game field");
        printBoard(player.board);

        for (int shipIndex = 0; shipIndex < SHIP_NAMES.length; shipIndex++) {
            String shipName = SHIP_NAMES[shipIndex];
            int expectedLength = SHIP_LENGTHS[shipIndex];
            boolean placed = false;
            System.out.println("Enter the coordinates of the " + shipName + " (" + expectedLength + " cells):");

            while (true) {
                String input = readLine(scanner);
                if (input == null) {
                    return false;
                }
                String[] coordinates = input.trim().split("\\s+");
                if (coordinates.length != 2 || !isValidCoordinate(coordinates[0])
                        || !isValidCoordinate(coordinates[1])) {
                    System.out.println("Error! Wrong ship location! Try again:");
                    continue;
                }

                String start = coordinates[0].toUpperCase();
                String end = coordinates[1].toUpperCase();
                int startRow = start.charAt(0) - 'A';
                int startColumn = Integer.parseInt(start.substring(1)) - 1;
                int endRow = end.charAt(0) - 'A';
                int endColumn = Integer.parseInt(end.substring(1)) - 1;

                if (startRow != endRow && startColumn != endColumn) {
                    System.out.println("Error! Wrong ship location! Try again:");
                    continue;
                }

                int length = Math.abs(endRow - startRow) + Math.abs(endColumn - startColumn) + 1;
                if (length != expectedLength) {
                    System.out.println("Error! Wrong length of the " + shipName + "! Try again:");
                    continue;
                }

                if (isTooCloseToAnotherShip(player.board, startRow, startColumn, endRow, endColumn)) {
                    System.out.println("Error! You placed it too close to another one. Try again:");
                    continue;
                }

                int rowStep = Integer.compare(endRow, startRow);
                int columnStep = Integer.compare(endColumn, startColumn);
                for (int i = 0; i < length; i++) {
                    int row = startRow + i * rowStep;
                    int column = startColumn + i * columnStep;
                    player.board[row][column] = 'O';
                    player.shipIds[row][column] = shipIndex + 1;
                }

                printBoard(player.board);
                placed = true;
                break;
            }
            if (!placed) {
                return false;
            }
        }
        return true;
    }

    private static boolean passMove(Scanner scanner) {
        System.out.println("Press Enter and pass the move to another player");
        return readLine(scanner) != null;
    }

    private static String readLine(Scanner scanner) {
        try {
            return scanner.nextLine();
        } catch (NoSuchElementException exception) {
            return null;
        }
    }

    private static void printCombatBoards(Player player) {
        printBoard(player.fogBoard);
        System.out.println("---------------------");
        printBoard(player.board);
    }

    private static class Player {
        private final char[][] board = new char[10][10];
        private final char[][] fogBoard = new char[10][10];
        private final int[][] shipIds = new int[10][10];
        private final boolean[] sunkShips = new boolean[SHIP_NAMES.length];
        private int shipsRemaining = SHIP_NAMES.length;

        private Player() {
            for (char[] row : board) {
                Arrays.fill(row, '~');
            }
            for (char[] row : fogBoard) {
                Arrays.fill(row, '~');
            }
        }
    }

    private static boolean isTooCloseToAnotherShip(char[][] board, int startRow, int startColumn,
                                                   int endRow, int endColumn) {
        int rowStep = Integer.compare(endRow, startRow);
        int columnStep = Integer.compare(endColumn, startColumn);
        int length = Math.abs(endRow - startRow) + Math.abs(endColumn - startColumn) + 1;

        for (int i = 0; i < length; i++) {
            int row = startRow + i * rowStep;
            int column = startColumn + i * columnStep;
            for (int neighborRow = Math.max(0, row - 1); neighborRow <= Math.min(9, row + 1); neighborRow++) {
                for (int neighborColumn = Math.max(0, column - 1);
                     neighborColumn <= Math.min(9, column + 1); neighborColumn++) {
                    if (board[neighborRow][neighborColumn] == 'O') {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static void printBoard(char[][] board) {
        System.out.print("  ");
        for (int column = 1; column <= 10; column++) {
            System.out.print(column);
            if (column < 10) {
                System.out.print(' ');
            }
        }
        System.out.println();

        for (int row = 0; row < 10; row++) {
            System.out.print((char) ('A' + row) + " ");
            for (int column = 0; column < 10; column++) {
                System.out.print(board[row][column]);
                if (column < 9) {
                    System.out.print(' ');
                }
            }
            System.out.println();
        }
    }

    private static boolean isValidCoordinate(String coordinate) {
        return coordinate.matches("(?i)[A-J](10|[1-9])");
    }
}
