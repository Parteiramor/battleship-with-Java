package battleship;

import java.util.*;

public class Main {

    private static final int SIZE = 10;
    private static final char[][] field1 = new char[SIZE][SIZE];
    private static final char[][] field2 = new char[SIZE][SIZE];
    private static final List<Ship> ships1 = new ArrayList<>();
    private static final List<Ship> ships2 = new ArrayList<>();

    static class Ship {
        String name;
        int length;
        List<int[]> coordinates;
        char[][] field;

        Ship(String name, int length, char[][] field) {
            this.name = name;
            this.length = length;
            this.coordinates = new ArrayList<>();
            this.field = field;
        }

        void addCoordinate(int row, int col) {
            coordinates.add(new int[]{row, col});
        }

        boolean isSunk() {
            for (int[] coord : coordinates) {
                if (field[coord[0]][coord[1]] != 'X') return false;
            }
            return true;
        }

        boolean containsCoordinate(int row, int col) {
            for (int[] coord : coordinates) {
                if (coord[0] == row && coord[1] == col) return true;
            }
            return false;
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String[][] shipData = {
                {"Aircraft Carrier", "5"},
                {"Battleship", "4"},
                {"Submarine", "3"},
                {"Cruiser", "3"},
                {"Destroyer", "2"}
        };

        System.out.println("Player 1, place your ships on the game field");
        initializeField(field1);
        printGameField(field1, false);
        placeShips(scanner, field1, ships1, shipData);
        promptNextPlayer(scanner);

        System.out.println("Player 2, place your ships on the game field");
        initializeField(field2);
        printGameField(field2, false);
        placeShips(scanner, field2, ships2, shipData);
        promptNextPlayer(scanner);

        boolean player1Turn = true;
        while (true) {
            System.out.println();
            if (player1Turn) {
                printGameField(field2, true);
                System.out.println("---------------------");
                printGameField(field1, false);
                System.out.println("Player 1, it's your turn:");
                if (takeShot(scanner, field2, ships2)) break;
            } else {
                printGameField(field1, true);
                System.out.println("---------------------");
                printGameField(field2, false);
                System.out.println("Player 2, it's your turn:");
                if (takeShot(scanner, field1, ships1)) break;
            }
            promptNextPlayer(scanner);
            player1Turn = !player1Turn;
        }

        scanner.close();
    }

    public static void initializeField(char[][] field) {
        for (int i = 0; i < SIZE; i++) Arrays.fill(field[i], '~');
    }

    public static void placeShips(Scanner scanner, char[][] field, List<Ship> ships, String[][] shipData) {
        for (String[] data : shipData) {
            String name = data[0];
            int length = Integer.parseInt(data[1]);

            boolean placed = false;
            while (!placed) {
                System.out.println("Enter the coordinates of the " + name + " (" + length + " cells):");
                String input = scanner.nextLine();
                String[] coords = input.trim().split("\\s+");

                if (coords.length != 2) continue;
                Ship ship = new Ship(name, length, field);
                String result = placeShip(coords[0], coords[1], name, length, ship, field);

                if (result.equals("OK")) {
                    ships.add(ship);
                    printGameField(field, false);
                    placed = true;
                } else {
                    System.out.println(result);
                }
            }
        }
    }

    public static void printGameField(char[][] field, boolean withFog) {
        System.out.print("  ");
        for (int i = 1; i <= SIZE; i++) System.out.print(i + " ");
        System.out.println();
        for (int i = 0; i < SIZE; i++) {
            System.out.print((char) ('A' + i) + " ");
            for (int j = 0; j < SIZE; j++) {
                char cell = field[i][j];
                System.out.print((withFog && cell == 'O' ? '~' : cell) + " ");
            }
            System.out.println();
        }
    }

    public static String placeShip(String coord1, String coord2, String name, int length, Ship ship, char[][] field) {
        int r1 = coord1.charAt(0) - 'A';
        int r2 = coord2.charAt(0) - 'A';
        int c1 = Integer.parseInt(coord1.substring(1)) - 1;
        int c2 = Integer.parseInt(coord2.substring(1)) - 1;

        boolean isHorizontal = r1 == r2;
        boolean isVertical = c1 == c2;
        if (!isHorizontal && !isVertical) return "Error! Wrong ship location! Try again:";

        int actualLength = isHorizontal ? Math.abs(c2 - c1) + 1 : Math.abs(r2 - r1) + 1;
        if (actualLength != length) return "Error! Wrong length of the " + name + "! Try again:";

        int[][] coords = getShipCoordinates(r1, c1, r2, c2);
        for (int[] coord : coords) {
            int r = coord[0], c = coord[1];

            if (field[r][c] == 'O') return "Error! You placed it too close to another one. Try again:";

            // Check adjacency
            for (int dr = -1; dr <= 1; dr++) {
                for (int dc = -1; dc <= 1; dc++) {
                    int nr = r + dr, nc = c + dc;
                    if (nr >= 0 && nr < SIZE && nc >= 0 && nc < SIZE && field[nr][nc] == 'O') {
                        return "Error! You placed it too close to another one. Try again:";
                    }
                }
            }
        }

        for (int[] coord : coords) {
            field[coord[0]][coord[1]] = 'O';
            ship.addCoordinate(coord[0], coord[1]);
        }

        return "OK";
    }

    public static int[][] getShipCoordinates(int r1, int c1, int r2, int c2) {
        int startRow = Math.min(r1, r2), endRow = Math.max(r1, r2);
        int startCol = Math.min(c1, c2), endCol = Math.max(c1, c2);
        int[][] coords = new int[Math.max(endRow - startRow, endCol - startCol) + 1][2];
        int index = 0;
        for (int r = startRow; r <= endRow; r++) {
            for (int c = startCol; c <= endCol; c++) {
                coords[index++] = new int[]{r, c};
            }
        }
        return coords;
    }

    public static boolean takeShot(Scanner scanner, char[][] field, List<Ship> ships) {
        String input = scanner.nextLine();
        int r = input.charAt(0) - 'A';
        int c = Integer.parseInt(input.substring(1)) - 1;

        if (r < 0 || r >= SIZE || c < 0 || c >= SIZE) {
            System.out.println("Error! You entered the wrong coordinates! Try again:");
            return false;
        }

        if (field[r][c] == 'O') {
            field[r][c] = 'X';
            for (Ship ship : ships) {
                if (ship.containsCoordinate(r, c)) {
                    if (ship.isSunk()) {
                        if (allShipsSunk(ships)) {
                            System.out.println("You sank the last ship. You won. Congratulations!");
                            return true;
                        } else {
                            System.out.println("You sank a ship!");
                        }
                    } else {
                        System.out.println("You hit a ship!");
                    }
                    return false;
                }
            }
        } else if (field[r][c] == '~') {
            field[r][c] = 'M';
            System.out.println("You missed!");
        } else {
            System.out.println(field[r][c] == 'X' ? "You hit a ship!" : "You missed!");
        }
        return false;
    }

    public static boolean allShipsSunk(List<Ship> ships) {
        for (Ship ship : ships) if (!ship.isSunk()) return false;
        return true;
    }

    public static void promptNextPlayer(Scanner scanner) {
        System.out.println("Press Enter and pass the move to another player");
        scanner.nextLine();
        System.out.println();
    }
}