import java.util.Scanner;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class App {
    private static Scanner scanner = new Scanner(System.in);
    private static Random rng = new Random();
    public static void main(String args[]) {

        while(true) {
            System.out.println("Select N for N-Queens:\n");
            System.out.println("[1] 8 queens");
            System.out.println("[2] 12 queens");
            System.out.println("[3] 16 queens");
            System.out.println("[4] Exit");

            int option = scanner.nextInt();

            switch (option) {
                case 1:
                case 2:
                case 3:
                    int n = 0;
                    if (option == 1) {
                        n = 8;
                    } else if (option == 2) {
                        n = 12;
                    } else if (option == 3) {
                        n = 16;
                    }
                    Boolean isValid = false;
                    while(!isValid) {
                        System.out.println("Select algorithm:\n");
                        System.out.println("[1] Steepest Hill");
                        System.out.println("[2] Genetic");
                        int algOption = scanner.nextInt();
                        if(algOption == 1) {
                            isValid = true;

                            Results result;
                            Node finalBoard = null;
                            int numTimes = 100;
                            
                            int avgMoves = 0;
                            int avgCost = 0;
                            float avgTime = 0;
                            
                            int count = 0;
                            for(int i = 0; i < 100; i++) {
                                result = hillClimb(n);
                                if(result.terminalState.boardCost != 0) continue;
                                
                                avgCost += result.searchCost;
                                avgMoves += result.moves;
                                avgTime += result.elapsedTime;
                                finalBoard = result.terminalState;
                                count++;

                                
                            }
                            float successRate = (count * 100.0f) / numTimes;
                            if(count == 0) {
                                System.out.println("No runs successful");
                                
                            } else {
                                System.out.println(finalBoard);
                                System.out.println("\nFinished " + numTimes + " games");
                                System.out.println("Success Rate: " + successRate + "%");
                                System.out.println("Average moves:" + (int)(avgMoves / count));
                                System.out.println("Average search cost: " + (int)(avgCost / count));
                                System.out.println("Average time taken: " + (avgTime / count) / 1_000_000 + "ms");
                            }
                            

                        } else if(algOption == 2) {
                            isValid = true;

                            Results result;
                            Node finalBoard = null;
                            int numTimes = 100;
                            int populationSize = 50;
                            double mutationChance = 0.20;
                            int maxGenerations = 2000;

                            int avgMoves = 0;
                            int avgCost = 0;
                            float avgTime = 0;

                            int count = 0;
                            for(int i = 0; i < numTimes; i++) {
                                result = genetic(n, populationSize, mutationChance, maxGenerations);
                                if(result.terminalState.boardCost != 0) continue;

                                avgCost += result.searchCost;
                                avgMoves += result.moves;
                                avgTime += result.elapsedTime;
                                finalBoard = result.terminalState;
                                count++;
                            }

                            float successRate = (count * 100.0f) / numTimes;
                            if(count == 0) {
                                System.out.println("No runs successful");
                            } else {
                                System.out.println(finalBoard);
                                System.out.println("\nFinished " + numTimes + " games");
                                System.out.println("Success Rate: " + successRate + "%");
                                System.out.println("Average generations:" + (avgMoves / count));
                                System.out.println("Average search cost: " + (avgCost / count));
                                System.out.println("Average time taken: " + (avgTime / count) / 1_000_000 + "ms");
                            }
                        } else {
                            System.out.println("Invalid Input, try again");
                        }
                    }
                    break;
                case 4:
                    scanner.close();
                    System.out.println("Exiting...");
                    System.exit(0);

            
                default:
                    System.out.println("Invalid Input. Try again");
                    continue;
            }



        }
    }


    public static Results genetic(int n, int populationSize, double mutationChance, int maxGenerations) {
        long startTime = System.nanoTime();
        int searchCost = 0;

        List<Node> population = new ArrayList<>(populationSize);
        for(int i = 0; i < populationSize; i++) {
            population.add(new Node(initRandomState(n)));
        }

        for(int generation = 0; generation < maxGenerations; generation++) {
            Collections.sort(population, (Node n1, Node n2) -> {return n1.boardCost - n2.boardCost;});
            Node best = population.get(0);
            if(best.boardCost == 0) {
                return new Results(best, generation, searchCost, startTime);
            }

            int survivorCount = Math.max(2, populationSize / 2);
            List<Node> parents = new ArrayList<>(population.subList(0, survivorCount));
            List<Node> nextPopulation = new ArrayList<>(populationSize);

            nextPopulation.add(new Node(Arrays.copyOf(best.boardState, best.boardState.length), best.boardCost));
            searchCost++;

            while(nextPopulation.size() < populationSize) {
                Node parent1 = parents.get(rng.nextInt(parents.size()));
                Node parent2 = parents.get(rng.nextInt(parents.size()));

                Node[] children = crossover(parent1, parent2);
                Node child1 = mutate(children[0], mutationChance);
                nextPopulation.add(child1);
                searchCost++;

                if(nextPopulation.size() < populationSize) {
                    Node child2 = mutate(children[1], mutationChance);
                    nextPopulation.add(child2);
                    searchCost++;
                }
            }

            population = nextPopulation;
        }

        Collections.sort(population, (Node n1, Node n2) -> {return n1.boardCost - n2.boardCost;});
        return new Results(population.get(0), maxGenerations, searchCost, startTime);
    }

    private static Node[] crossover(Node parent1, Node parent2) {
        int n = parent1.boardState.length;
        int split = 1 + rng.nextInt(n - 1);

        int[] child1 = new int[n];
        int[] child2 = new int[n];

        System.arraycopy(parent1.boardState, 0, child1, 0, split);
        System.arraycopy(parent2.boardState, split, child1, split, n - split);

        System.arraycopy(parent2.boardState, 0, child2, 0, split);
        System.arraycopy(parent1.boardState, split, child2, split, n - split);

        return new Node[] { new Node(child1), new Node(child2) };
    }

    private static Node mutate(Node node, double mutationChance) {
        if(rng.nextDouble() >= mutationChance) {
            return node;
        }

        int[] mutated = Arrays.copyOf(node.boardState, node.boardState.length);
        int col = rng.nextInt(mutated.length);
        mutated[col] = rng.nextInt(mutated.length);
        return new Node(mutated);
    }

    public static Results hillClimb(int n) {
        int[] state = initRandomState(n);
        Node node;
        int moves = 0;
        int searchCost = 0;
        List<Node> neighbors;
        Node curr = new Node(state);
        long startTime = System.nanoTime();

        if(curr.boardCost == 0) {
            System.out.println(curr);
            return new Results(curr, moves, searchCost, startTime);
        }
        while (true) {
            neighbors = curr.generateSuccessors();
            searchCost += neighbors.size();
            node = neighbors.get(0);

            if(curr.boardCost <= node.boardCost) return new Results(curr, moves, searchCost, startTime);

            curr = node;
            moves++;
        }
    }
    private static int[] initRandomState(int n) {
        int[] state = new int[n];
        for(int i = 0; i < n; i++) {
            state[i] = rng.nextInt(n);
        }

        return state;
    }

    private static class Node {
        int[] boardState;
        int boardCost;

        Node(int[] board) {
            this(board, countAttacking(board));
        }

        Node(int[] board, int cost) {
            this.boardState = board;
            this.boardCost = cost;
        }

        private static int countAttacking(int[] board) {
            int count = 0;
            for(int i = 0; i < board.length; i++) {
                int curr = board[i];
                for(int j = 0; j < i; j++) {
                    if(board[j] == curr) count++; // check horizontal
                    if(board[j] - curr == i - j) count++; // check diagonal
                    if(curr - board[j] == i - j) count++; // check other diagonal
                }
            }
            return count;
        }

        public List<Node> generateSuccessors() {
            int cost;
            int oldValue;
            int[] boardCopy;
            int[] board = Arrays.copyOf(boardState, boardState.length);
            List<Node> successors = new ArrayList<>((board.length * board.length) - board.length);
            
            for(int i = 0; i < board.length; i++) {
                oldValue = board[i];
                for(int j = 0; j < board.length; j++) {
                    if(j == oldValue) continue;
                    board[i] = j;
                    cost = countAttacking(board);
                    boardCopy = Arrays.copyOf(board, board.length);
                    successors.add(new Node(boardCopy, cost));
                }

                board[i] = oldValue;
            }
            Collections.sort(successors, (Node n1, Node n2) -> {return  n1.boardCost - n2.boardCost;});
            return successors;
        }

        @Override
        public String toString() {
            StringBuilder asMatrix = new StringBuilder();

            for(int row = 0; row < boardState.length; row++) {
                for(int col = 0; col < boardState.length; col++) {
                    if(boardState[col] == row) {
                        asMatrix.append('Q');
                    } else {
                        asMatrix.append('.');
                    }
                    asMatrix.append(' ');
                }
                asMatrix.append('\n');
            }

            asMatrix.deleteCharAt(asMatrix.length() - 1);
            return asMatrix.toString();
        }
    }

    private static final class Results {
        int moves;
        int searchCost;
        long elapsedTime;
        Node terminalState;

        Results(Node terminalState, int moves, int searchCost, long startTime) {
            this.moves = moves;
            this.searchCost = searchCost;
            this.elapsedTime = System.nanoTime() - startTime;
            this.terminalState = terminalState;
        }
    }
}

