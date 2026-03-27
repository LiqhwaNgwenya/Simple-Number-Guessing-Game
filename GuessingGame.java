import java.util.Random;
import java.util.Scanner;
import java.util.InputMismatchException;

public class GuessingGame {
    private static final Scanner scanner = new Scanner(System.in);
    private static final Random random = new Random();

    // Game statistics
    private static int gamesPlayed = 0;
    private static int gamesWon = 0;
    private static int totalGuesses = 0;

    // Difficulty settings
    private static final int EASY_MAX = 50;
    private static final int MEDIUM_MAX = 100;
    private static final int HARD_MAX = 200;
    private static final int EASY_ATTEMPTS = 15;
    private static final int MEDIUM_ATTEMPTS = 10;
    private static final int HARD_ATTEMPTS = 7;

    /**
     * Main game loop
     */
    public static void main(String[] args) {
        displayWelcomeBanner();

        boolean playing = true;
        while (playing) {
            playGame();

            System.out.print("\n Play again? (y/n): ");
            String choice = scanner.next().trim().toLowerCase();
            playing = choice.equals("y") || choice.equals("yes");

            if (playing) {
                System.out.println("\n" + "═".repeat(50));
            }
        }
        displayFinalStats();
        System.out.println("\n👋 Thanks for playing! Goodbye!");
        scanner.close();
    }
    /**
     * Displays animated welcome banner
     */
    private static void displayWelcomeBanner() {
        System.out.println("\n" + "╔" + "═".repeat(48) + "╗");
        System.out.println("║" + " ".repeat(12) + "🎲 NUMBER GUESSING GAME 🎲" + " ".repeat(11) + "║");
        System.out.println("║" + " ".repeat(48) + "║");
        System.out.println("║" + " ".repeat(8) + "Guess the secret number and win!" + " ".repeat(8) + "║");
        System.out.println("╚" + "═".repeat(48) + "╝");
    }

    private static void playGame() {
        int difficulty = selectDifficulty();
        int maxNumber = getMaxNumber(difficulty);
        int maxAttempts = getMaxAttempts(difficulty);

        int secretNumber = random.nextInt(maxNumber) + 1; // 1 to maxNumber inclusive
        int attemptsLeft = maxAttempts;
        int guessesMade = 0;
        boolean won = false;

        System.out.println("\n🎯 I'm thinking of a number between 1 and " + maxNumber);
        System.out.println("💡 You have " + maxAttempts + " attempts to guess it!");
        System.out.println("─".repeat(50));

        // Main guessing loop
        while (attemptsLeft > 0 && !won) {
            System.out.println("\n📊 Attempts remaining: " + attemptsLeft);
            int guess = getValidGuess(1, maxNumber);
            guessesMade++;
            attemptsLeft--;

            // Provide feedback
            String feedback = checkGuess(guess, secretNumber);
            System.out.println(feedback);

            if (guess == secretNumber) {
                won = true;
            } else if (attemptsLeft > 0) {
                // Give additional hint for last 3 attempts
                if (attemptsLeft <= 3) {
                    giveHint(guess, secretNumber);
                }
            }
        }
        // Game over handling
        gamesPlayed++;
        totalGuesses += guessesMade;

        if (won) {
            gamesWon++;
            displayWinMessage(guessesMade, maxAttempts);
        } else {
            displayLossMessage(secretNumber);
        }
    }
    /**
     * Difficulty selection menu
     */
    private static int selectDifficulty() {
        System.out.println("\n📊 SELECT DIFFICULTY:");
        System.out.println("1. 🟢 Easy    (1-" + EASY_MAX + ", " + EASY_ATTEMPTS + " attempts)");
        System.out.println("2. 🟡 Medium  (1-" + MEDIUM_MAX + ", " + MEDIUM_ATTEMPTS + " attempts)");
        System.out.println("3. 🔴 Hard    (1-" + HARD_MAX + ", " + HARD_ATTEMPTS + " attempts)");
        System.out.println("4. 🎲 Custom  (You choose!)");

        while (true) {
            System.out.print("\nEnter choice (1-4): ");
            try {
                int choice = scanner.nextInt();
                if (choice >= 1 && choice <= 4) {
                    return choice;
                }
                System.out.println("❌ Please enter 1, 2, 3, or 4.");
            } catch (InputMismatchException e) {
                System.out.println("❌ Invalid input! Please enter a number.");
                scanner.nextLine();
            }
        }
    }

    /**
     * Gets max number based on difficulty
     */
    private static int getMaxNumber(int difficulty) {
        return switch (difficulty) {
            case 1 -> EASY_MAX;
            case 2 -> MEDIUM_MAX;
            case 3 -> HARD_MAX;
            case 4 -> getCustomMax();
            default -> MEDIUM_MAX;
        };
    }

    /**
     * Gets max attempts based on difficulty
     */
    private static int getMaxAttempts(int difficulty) {
        return switch (difficulty) {
            case 1 -> EASY_ATTEMPTS;
            case 2 -> MEDIUM_ATTEMPTS;
            case 3 -> HARD_ATTEMPTS;
            case 4 -> getCustomAttempts();
            default -> MEDIUM_ATTEMPTS;
        };
    }

    /**
     * Custom range input
     */
    private static int getCustomMax() {
        System.out.print("\nEnter maximum number (minimum 10): ");
        while (true) {
            try {
                int max = scanner.nextInt();
                if (max >= 10) return max;
                System.out.print("❌ Too small! Enter at least 10: ");
            } catch (InputMismatchException e) {
                System.out.print("❌ Invalid! Enter a number: ");
                scanner.nextLine();
            }
        }
    }

    /**
     * Custom attempts input
     */
    private static int getCustomAttempts() {
        System.out.print("Enter number of attempts (minimum 3): ");
        while (true) {
            try {
                int attempts = scanner.nextInt();
                if (attempts >= 3) return attempts;
                System.out.print("❌ Too few! Enter at least 3: ");
            } catch (InputMismatchException e) {
                System.out.print("❌ Invalid! Enter a number: ");
                scanner.nextLine();
            }
        }
    }

    /**
     * Validates and returns user guess within range
     */
    private static int getValidGuess(int min, int max) {
        while (true) {
            System.out.print("Enter your guess (" + min + "-" + max + "): ");
            try {
                int guess = scanner.nextInt();

                // Check range
                if (guess < min || guess > max) {
                    System.out.println("⚠️  Out of range! Please enter a number between " + min + " and " + max);
                    continue;
                }

                return guess;

            } catch (InputMismatchException e) {
                System.out.println("❌ Invalid input! Please enter a whole number.");
                scanner.nextLine(); // Clear invalid input
            }
        }
    }

    /**
     * Checks guess against secret number and returns feedback
     */
    private static String checkGuess(int guess, int secretNumber) {
        int difference = Math.abs(guess - secretNumber);

        if (guess == secretNumber) {
            return "\n🎉 CORRECT! The number was " + secretNumber + "!";
        } else if (guess < secretNumber) {
            String intensity = getIntensity(difference);
            return "📉 TOO LOW! " + intensity;
        } else {
            String intensity = getIntensity(difference);
            return "📈 TOO HIGH! " + intensity;
        }
    }

    /**
     * Returns intensity hint based on how far off the guess is
     */
    private static String getIntensity(int difference) {
        if (difference > 20) return "You're freezing cold! ❄️";
        else if (difference > 10) return "You're getting cold... 🌨️";
        else if (difference > 5) return "You're getting warm! 🌤️";
        else if (difference > 2) return "You're hot! 🔥";
        else return "You're burning hot!!! 🌋";
    }

    /**
     * Gives directional hint for last attempts
     */
    private static void giveHint(int guess, int secretNumber) {
        if (guess < secretNumber) {
            System.out.println("💡 Hint: The number is higher than " + guess);
        } else {
            System.out.println("💡 Hint: The number is lower than " + guess);
        }
    }

    /**
     * Displays victory message with rating
     */
    private static void displayWinMessage(int guesses, int maxAttempts) {
        System.out.println("\n" + "╔" + "═".repeat(48) + "╗");
        System.out.println("║" + " ".repeat(16) + "🏆 YOU WON! 🏆" + " ".repeat(17) + "║");
        System.out.println("╚" + "═".repeat(48) + "╝");

        // Calculate rating
        double efficiency = (double) guesses / maxAttempts;
        String rating;
        String emoji;

        if (efficiency <= 0.3) {
            rating = "LEGENDARY";
            emoji = "👑";
        } else if (efficiency <= 0.5) {
            rating = "EXCELLENT";
            emoji = "⭐⭐⭐";
        } else if (efficiency <= 0.7) {
            rating = "GOOD";
            emoji = "⭐⭐";
        } else {
            rating = "OKAY";
            emoji = "⭐";
        }

        System.out.println("Guesses used: " + guesses + "/" + maxAttempts);
        System.out.println("Rating: " + emoji + " " + rating + " " + emoji);
    }

    /**
     * Displays game over message
     */
    private static void displayLossMessage(int secretNumber) {
        System.out.println("\n" + "╔" + "═".repeat(48) + "╗");
        System.out.println("║" + " ".repeat(15) + "💀 GAME OVER 💀" + " ".repeat(16) + "║");
        System.out.println("╚" + "═".repeat(48) + "╝");
        System.out.println("The secret number was: " + secretNumber);
        System.out.println("Better luck next time! 🍀");
    }

    /**
     * Displays final statistics
     */
    private static void displayFinalStats() {
        System.out.println("\n" + "╔" + "═".repeat(48) + "╗");
        System.out.println("║" + " ".repeat(15) + "📊 FINAL STATS 📊" + " ".repeat(14) + "║");
        System.out.println("╠" + "═".repeat(48) + "╣");
        System.out.printf("║  Games Played:  %-29d ║%n", gamesPlayed);
        System.out.printf("║  Games Won:     %-29d ║%n", gamesWon);
        System.out.printf("║  Games Lost:    %-29d ║%n", (gamesPlayed - gamesWon));

        if (gamesPlayed > 0) {
            double winRate = ((double) gamesWon / gamesPlayed) * 100;
            System.out.printf("║  Win Rate:      %-28.1f%% ║%n", winRate);
        }

        if (gamesWon > 0) {
            double avgGuesses = (double) totalGuesses / gamesWon;
            System.out.printf("║  Avg Guesses:   %-29.1f ║%n", avgGuesses);
        }
        System.out.println("╚" + "═".repeat(48) + "╝");
    }
}


