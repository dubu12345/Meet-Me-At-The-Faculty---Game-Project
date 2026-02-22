import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;
import java.util.*;

public class MeetMeAtTheFaculty {
    private static Clip clip;
    //CONSTANT VARIABLES
    //STAMINA
    static final double START_STAMINA = 100;                                            // initial stamina
    static final int CHALLENGE_STAMINA_LOSS = 5;                                        // stamina lost after each challenge
    static final int CAFE_REPLENISH = 25;                                               // stamina gained after eating at cafe
    static final int FRIEND_STAMINA_LOSS = 15;

    //LOCATION
    static final String[] LOCATIONS = {"CAS", "CCMS", "CBPA", "COENG", "REG", "CAFE"};  // all locations available in map
    static final int SIZE = LOCATIONS.length;                                           // length  of locations array

    //CALCULATION OF DISTANCE AND TIME
    static int[] distances = new int[SIZE * SIZE];
    static final double SPEED = 0.1;                                                    // meters per minute

    //CHALLENGES AND REQUIREMENTS
    static boolean friendChallengeDone = false;                                         // for friend challenge at cbpa
    static boolean guardChallengeDone = false;                                          // for guard at coeng
    static boolean pqaChallengeDone = false;                                            // for pqa at reg
    static boolean requirement = false;                                                 // for completion / dropping form
    static String requiredForm = "";                                                    // tracks which form the player needs

    //CAFETERIA
    //static boolean hasEaten = false;                                                    // tracks if the player ate at the cafe

    //COLORS
    static final String ANSI_RESET = "\u001B[0m";
    static final String ANSI_BLUE = "\u001B[34m";
    static final String BLUE_BOLD = "\033[1;34m";
    static final String LIGHTBLUE = "\u001B[94m";
    static final String ANSI_GREEN = "\u001B[32m";
    static final String ANSI_MAGENTA = "\u001B[35m";
    static final String ANSI_YELLOW = "\u001B[33m";
    static final String ANSI_RED = "\u001B[31m";
    static final String RED_BOLD = "\033[1;31m";
    static final String CYAN_BOLD = "\033[1;36m";
    static final String ANSI_CYAN = "\033[0;36m";


    //MENU PLACEHOLDER
    public static void menu() {
        System.out.println("menu ito");
    }

    //GENERATE RANDOM DISTANCE EACH ROUND FROM POINT A TO POINT B
    public static void generateRandomDistances() {
        Random random = new Random();
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                distances[i * SIZE + j] = (i != j) ? 10 + random.nextInt(91) : 0;
            }
        }
    }

    //GET INDEX FOR RAND DISTANCE
    public static int getLocationIndex(String location) {
        for (int i = 0; i < SIZE; i++) {
            if (LOCATIONS[i].equals(location)) {
                return i;
            }
        }
        return -1;
    }

    //PLAYER MOVEMENT BASED ON ROUTE CHOICE
    public static String getNextLocation(String location, char choice) {
        return switch (location) {
            case "CCMS" -> switch (choice) {
                case 'A', 'B' -> "REG";
                case 'C' -> "CAS";
                default -> location;
            };

            case "CAS" -> switch (choice) {
                case 'A' -> "COENG";
                case 'B' -> "REG";
                case 'C' -> "CAFE";
                default -> location;
            };
            case "CBPA" -> switch (choice) {
                case 'A' -> "COENG";
                case 'B' -> "CAFE";
                case 'C' -> "CAS";
                default -> location;
            };
            case "COENG" -> switch (choice) {
                case 'A' -> "CBPA";
                case 'B' -> "REG";
                case 'C' -> "CCMS";
                default -> location;
            };
            case "REG" -> switch (choice) {
                case 'A' -> "CBPA";
                case 'B' -> "CAS";
                case 'C' -> "CAFE";
                default -> location;
            };
            default -> location;
        };
    }

    //CAFE METHOD
    public static double cafeteria(double currentStamina) {
    	
         final String BLUE = "\u001B[94m";
         final String LIGHTRED = "\u001B[91m";
         final String BRIGHTCYAN = "\u001B[96m";
         final String RED = "\u001B[31m";

        String gameOver = ANSI_RED +
                "                                        ╔───────────────────────────────────────────────────────────────────────────────────╗ \n" +
                "                                        │                                                                                   │ \n" +
                "                                        │                                                                                   │ \n" +
                "                                        │                                                                                   │ \n" +
                "                                        │       ▄████  ▄▄▄       ███▄ ▄███▓▓█████     ▒█████   ██▒   █▓▓█████  ██▀███       │ \n" +
                "                                        │      ██▒ ▀█▒▒████▄    ▓██▒▀█▀ ██▒▓█   ▀    ▒██▒  ██▒▓██░   █▒▓█   ▀ ▓██ ▒ ██▒     │ \n" +
                "                                        │     ▒██░▄▄▄░▒██  ▀█▄  ▓██    ▓██░▒███      ▒██░  ██▒ ▓██  █▒░▒███   ▓██ ░▄█ ▒     │ \n" +
                "                                        │     ░▓█  ██▓░██▄▄▄▄██ ▒██    ▒██ ▒▓█  ▄    ▒██   ██░  ▒██ █░░▒▓█  ▄ ▒██▀▀█▄       │ \n" +
                "                                        │     ░▒▓███▀▒ ▓█   ▓██▒▒██▒   ░██▒░▒████▒   ░ ████▓▒░   ▒▀█░  ░▒████▒░██▓ ▒██▒     │ \n" +
                "                                        │      ░▒   ▒  ▒▒   ▓▒█░░ ▒░   ░  ░░░ ▒░ ░   ░ ▒░▒░▒░    ░ ▐░  ░░ ▒░ ░░ ▒▓ ░▒▓░     │ \n" +
                "                                        │       ░   ░   ▒   ▒▒ ░░  ░      ░ ░ ░  ░     ░ ▒ ▒░    ░ ░░   ░ ░  ░  ░▒ ░ ▒░     │ \n" +
                "                                        │     ░ ░   ░   ░   ▒   ░      ░      ░      ░ ░ ░ ▒       ░░     ░     ░░   ░      │ \n" +
                "                                        │           ░       ░  ░       ░      ░  ░       ░ ░        ░     ░  ░   ░          │ \n" +
                "                                        │                                                          ░                        │ \n" +
                "                                        │                                                                                   │ \n" +
                "                                        │                          You passed out due to stamina loss.                      │ \n" +
                "                                        │                                                                                   │ \n" +
                "                                        │                                                                                   │ \n" +
                "                                        ╚───────────────────────────────────────────────────────────────────────────────────╝" + ANSI_RESET;

        //CAFE MAP
        String locCAFE = 
                "          ┌──────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐\n" +
                "          │                                                                                                                                                      │\n" +
                "          │                                                                                                                                                      │\n" +
                "          │                              ██████████████████████████████████                  ████████████████████████████████████                                │\n" +
                "          │        ╔═════════════════════███████████████---████████████████══════════════════███████████████COENG████████████████══════════════════════╗         │\n" +
                "          │        ║                     ██████████████-███-███████████████                  ████████████████████████████████████                      ║         │\n" +
                "          │        ║                     ███████████████---████████████████                  ██████████                 █████████                      ║         │\n" +
                "          │        ║     ╔═══════════════████████████████|███CAFETERIA█████══════════════════██████████                 █████████════════════════╗     ║         │\n" +
                "          │        ║     ║               ██████████████████████████████████                  ██████████                 █████████                ║     ║         │\n" +
                "          │        ║     ║                 ║     ║     ║     ║     ║     ║                                               ║     ║                 ║     ║         │\n" +
                "          │        ║     ║                 ║     ║     ║     ║     ║     ║                                               ║     ║                 ║     ║         │\n" +
                "          │        ║     ║                 ║     ║     ║     ║     ║     ║                                               ║     ║                 ║     ║         │\n" +
                "          │    ███████████████             ║     ║     ║     ║     ║     ║                                               ║     ║                 ║     ║         │\n" +
                "          │    ███████████████═════════════╝     ╚═════╝     ╚═════║     ║═════════════════════════════════════╗         ║     ║             ███████████████     │\n" +
                "          │    ███████████████                                     ║     ║                                     ║         ║     ║             ███████████████     │\n" +
                "          │    ███████████████                                     ║     ║                                     ║         ║     ║             ███████████████     │\n" +
                "          │    ███████████████═════════════╗     ╔═════╗     ╔════████████████████████═══════════════════╗     ║         ║     ║             ███████████████     │\n" +
                "          │    ███████████████             ║     ║     ║     ║    ████████████████████                   ║     ║         ║     ║             ███████████████     │\n" +
                "          │    ███████████████             ║     ║     ║     ║    ████████████████████═══════════════════════════════════════════════════════███████████████     │\n" +
                "          │    █████CCMS██████             ║     ║     ║     ║    ████STUDENT PARK████                                                       ██████CBPA█████     │\n" +
                "          │    ███████████████             ║     ║     ║     ║    ████████████████████                                                       ███████████████     │\n" +
                "          │    ███████████████             ║     ║     ║     ║    ████████████████████═══════════════════════════════════════════════════════███████████████     │\n" +
                "          │    ███████████████             ║     ║     ║     ║    ████████████████████                   ║     ║         ║     ║             ███████████████     │\n" +
                "          │    ███████████████════════════════════════════════════████████████████████═══════════════════════════════════════════════════════███████████████     │\n" +
                "          │    ███████████████                                                                                                               ███████████████     │\n" +
                "          │    ███████████████                                                                                                               ███████████████     │\n" +
                "          │    ███████████████═══════════════════════════════════════════════════════════════════════════════════════════════════════════════███████████████     │\n" +
                "          │    ███████████████             ║     ║     ║     ║                                           ║     ║         ║     ║             ███████████████     │\n" +
                "          │        ║     ║                 ║     ║     ║     ╚════════════════════════════════════╗      ║     ║         ║     ║                 ║     ║         │\n" +
                "          │        ║     ║                 ║     ║     ║                                          ║      ║     ║         ║     ║                 ║     ║         │\n" +
                "          │        ║     ║                 ║     ║     ║                                          ║      ║     ║         ║     ║                 ║     ║         │\n" +
                "          │        ║     ║                 ║     ║     ╚════════════════════════════════════╗     ║      ║     ║         ║     ║                 ║     ║         │\n" +
                "          │        ║     ║                 ║     ║                                          ║     ║      ║     ║         ║     ║                 ║     ║         │\n" +
                "          │        ║     ║              ██████████████████████                             ███████████████████████████████████████               ║     ║         │\n" +
                "          │        ║     ╚══════════════██████████████████████═════════════════════════════███████████████████████████████████████═══════════════╝     ║         │\n" +
                "          │        ║                    █████████CAS██████████                             ███████████████REGISTRAR███████████████                     ║         │\n" +
                "          │        ║                    ██████████████████████                             ███████████████████████████████████████                     ║         │\n" +
                "          │        ╚════════════════════██████████████████████═════════════════════════════███████████████████████████████████████═════════════════════╝         │\n" +
                "          │                             ██████████████████████                             ███████████████████████████████████████                               │\n" +
                "          │                                                                                                                                                      │\n" +
                "          │                                                                                                                                                      │\n" +
                "          └──────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET;
        
        locCAFE = applyColor(locCAFE, BLUE, LIGHTRED, BRIGHTCYAN, RED);

        String currentLocation = "CAFE";
        Scanner scanner = new Scanner(System.in);
        //while (currentStamina < 100) {
        if (currentLocation.equals("CAFE")) {
            System.out.println(locCAFE);
            System.out.println(ANSI_YELLOW +   "                         ┌─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐");
            System.out.println(              "                         │                                                                                                                     │");
            System.out.println(              "                         │                   You're at the Cafeteria. Do you want to eat to replenish your stamina?                            │");
            System.out.println(              "                         │                          Enter '1' to EAT and '2' to PROCEED TO THE NEXT ROUTE.                                     │");
            System.out.println(              "                         │                                                                                                                     │");;
            System.out.println(                "                         └─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET);

            while (true) {
            System.out.print(CYAN_BOLD +   "                         Enter: " + ANSI_RESET);
            char decisionCafe = scanner.next().toUpperCase().charAt(0);

            if (decisionCafe == '1') {
                currentStamina += CAFE_REPLENISH;
                if (currentStamina > 100.0) {
                    currentStamina = 100.0;
                }
                System.out.println(ANSI_YELLOW +              "                         ┌─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐");
                System.out.println(                         "                                                                                                                                            ");
                System.out.println(                           "                                                               New Stamina: " + currentStamina + " %"+"             "+     "                ");
                System.out.println(                         "                                                                                                                                            ");;
                System.out.println(                           "                         └─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET);

                if (currentStamina <= 0.00) {
                    System.out.println(gameOver);
                    playGameover("C:\\Users\\Trisha Miranda\\Downloads\\MeetMeFaculty\\gameover.wav");
                    playAgain(scanner);
                }
                    System.out.println(ANSI_YELLOW +              "                         ┌─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐");
                    System.out.println(                         "                         │                                                                                                                     │");
                    System.out.println(                         "                         │                                      You can now proceed to the next location.                                      │");
                    System.out.println(                         "                         │                                                                                                                     │");;
                    System.out.println(                           "                         └─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET);
                    //hasEaten = true;
                    break;
            } else if (decisionCafe == '2') {
                System.out.println(ANSI_YELLOW +              "                         ┌─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐");
                System.out.println(                         "                         │                                                                                                                     │");
                System.out.println(                         "                         │                                        You can now proceed to the next location.                                    │");
                System.out.println(                         "                         │                                                                                                                     │");
                System.out.println(                           "                         └─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET);

                break; 

            } else  {
                System.out.println(ANSI_RED +                 "                         ┌─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐");
                System.out.println(                         "                         │                                                                                                                     │");
                System.out.println(                         "                         │                               Invalid choice. Please enter 1 to EAT or 2 to PROCEED..                               │");
                System.out.println(                         "                         │                                                                                                                     │");;
                System.out.println(                           "                         └─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET);



        if (currentStamina >= 100) {
            System.out.println(ANSI_BLUE +               "                         ┌─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐");
            System.out.println(                         "                         │                                                                                                                     │");
            System.out.println(                         "                         │                               Your stamina is enough to continue your journey.                                      │");
            System.out.println(                         "                         │                                                                                                                     │");;
            System.out.println(                           "                         └─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET);

        }

    }
            
    }
    }
            return currentStamina;
    }

    //stamina replenish if too weak method
    public static double playerTooWeak (double currentStamina, Scanner scanner) {

        String gameOver = ANSI_RED +
                "                                        ╔───────────────────────────────────────────────────────────────────────────────────╗ \n" +
                "                                        │                                                                                   │ \n" +
                "                                        │                                                                                   │ \n" +
                "                                        │                                                                                   │ \n" +
                "                                        │       ▄████  ▄▄▄       ███▄ ▄███▓▓█████     ▒█████   ██▒   █▓▓█████  ██▀███       │ \n" +
                "                                        │      ██▒ ▀█▒▒████▄    ▓██▒▀█▀ ██▒▓█   ▀    ▒██▒  ██▒▓██░   █▒▓█   ▀ ▓██ ▒ ██▒     │ \n" +
                "                                        │     ▒██░▄▄▄░▒██  ▀█▄  ▓██    ▓██░▒███      ▒██░  ██▒ ▓██  █▒░▒███   ▓██ ░▄█ ▒     │ \n" +
                "                                        │     ░▓█  ██▓░██▄▄▄▄██ ▒██    ▒██ ▒▓█  ▄    ▒██   ██░  ▒██ █░░▒▓█  ▄ ▒██▀▀█▄       │ \n" +
                "                                        │     ░▒▓███▀▒ ▓█   ▓██▒▒██▒   ░██▒░▒████▒   ░ ████▓▒░   ▒▀█░  ░▒████▒░██▓ ▒██▒     │ \n" +
                "                                        │      ░▒   ▒  ▒▒   ▓▒█░░ ▒░   ░  ░░░ ▒░ ░   ░ ▒░▒░▒░    ░ ▐░  ░░ ▒░ ░░ ▒▓ ░▒▓░     │ \n" +
                "                                        │       ░   ░   ▒   ▒▒ ░░  ░      ░ ░ ░  ░     ░ ▒ ▒░    ░ ░░   ░ ░  ░  ░▒ ░ ▒░     │ \n" +
                "                                        │     ░ ░   ░   ░   ▒   ░      ░      ░      ░ ░ ░ ▒       ░░     ░     ░░   ░      │ \n" +
                "                                        │           ░       ░  ░       ░      ░  ░       ░ ░        ░     ░  ░   ░          │ \n" +
                "                                        │                                                          ░                        │ \n" +
                "                                        │                                                                                   │ \n" +
                "                                        │                          You passed out due to stamina loss.                      │ \n" +
                "                                        │                                                                                   │ \n" +
                "                                        │                                                                                   │ \n" +
                "                                        ╚───────────────────────────────────────────────────────────────────────────────────╝" + ANSI_RESET;


        if (currentStamina >= 5 && currentStamina <= 50 ) {
            System.out.println(ANSI_RED +              "                         ┌─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐");
            System.out.println(                      "                         │                                                                                                                     │");
            System.out.println(                        "                                       You're stamina is at " +currentStamina+ "%." + " You are to weak to proceed to your next location.  "+"            ");
            System.out.println(                      "                                                        Go forth and eat at the golden cafeteria.                                           ");
            System.out.println(                      "                         │                                                                                                                     │");
            System.out.println(                        "                         └─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘"+ ANSI_RESET);

            System.out.println(ANSI_RED +              "                         ┌─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐");
            System.out.println(                      "                         │                                                                                                                     │");
            System.out.println(                      "                         │                             Do you wish to go to the Cafeteria? Enter 'Y' (YES) or 'N' (NO)                         │");
            System.out.println(                      "                         │                                                                                                                     │");
            System.out.println(                        "                         └─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘"+ ANSI_RESET);

            System.out.print(CYAN_BOLD +               "                         Enter: " + ANSI_RESET);
            char decision = scanner.next().toUpperCase().charAt(0);

            if (decision == 'Y') {
                /*System.out.println(ANSI_RED +              "                         ┌─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐");
                System.out.println(                      "                         │                                                                                                                     │");
                System.out.println(                      "                         │                                            Proceed to the next location.                                            │");
                System.out.println(                      "                         │                                                                                                                     │");
                System.out.println(                        "                         └─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET); */
                currentStamina = cafeteria(currentStamina);                 //cafe method

            } else {
                System.out.println(RED_BOLD +              "                         ┌─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐");
                System.out.println(                      "                         │                                                                                                                     │");
                System.out.println(                      "                         │                               You're too weak, you can't continue your journey.                                     │");
                System.out.println(                      "                         │                                                                                                                     │");
                System.out.println(                        "                         └─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET);

                System.out.println(gameOver);
                playGameover("C:\\Users\\Trisha Miranda\\Downloads\\MeetMeFaculty\\gameover.wav");
                playAgain(scanner);
            }
        }
        return currentStamina; // Return the updated stamina value
    }


    // AUDIO FOR FRIEND TALKING 
    public static void playFriend(String filePath) {
        try {

            File soundFile = new File(filePath);
            AudioInputStream audioIn = AudioSystem.getAudioInputStream(soundFile);
            Clip clip = AudioSystem.getClip();
            clip.open(audioIn);
            clip.start();
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            System.out.println("Error playing sound: " + e.getMessage());
        }
    }

        // AUDIO FOR FRIEND GAMEOVER
        public static void playLaugh(String filePath) {
            try {
    
                File soundFile = new File(filePath);
                AudioInputStream audioIn = AudioSystem.getAudioInputStream(soundFile);
                Clip clip = AudioSystem.getClip();
                clip.open(audioIn);
                clip.start();
            } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
                System.out.println("Error playing sound: " + e.getMessage());
            }
        }

    // AUDIO FOR PROFESSOR TALKING
    public static void playTalk(String filePath) {
        try {

            File soundFile = new File(filePath);
            AudioInputStream audioIn = AudioSystem.getAudioInputStream(soundFile);
            Clip clip = AudioSystem.getClip();
            clip.open(audioIn);
            clip.start();
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            System.out.println("Error playing sound: " + e.getMessage());
        }
    }

    // AUDIO FOR GUARD TALKING
    public static void playGuard(String filePath) {
        try {

            File soundFile = new File(filePath);
            AudioInputStream audioIn = AudioSystem.getAudioInputStream(soundFile);
            Clip clip = AudioSystem.getClip();
            clip.open(audioIn);
            clip.start();
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            System.out.println("Error playing sound: " + e.getMessage());
        }
    }

    // AUDIO FOR QAS TALKING
    public static void playQas(String filePath) {
        try {

            File soundFile = new File(filePath);
            AudioInputStream audioIn = AudioSystem.getAudioInputStream(soundFile);
            Clip clip = AudioSystem.getClip();
            clip.open(audioIn);
            clip.start();
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            System.out.println("Error playing sound: " + e.getMessage());
        }
    }

    // AUDIO FOR WINNING
    public static void playVictory(String filePath) {
        try {

            File soundFile = new File(filePath);
            AudioInputStream audioIn = AudioSystem.getAudioInputStream(soundFile);
            Clip clip = AudioSystem.getClip();
            clip.open(audioIn);
            clip.start();

            Thread.sleep(clip.getMicrosecondLength() / 1000);

        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException | InterruptedException e) {
            e.printStackTrace();
        }
    }

    // AUDIO FOR GAME OVER
    public static void playGameover(String filePath) {
        try {

            File soundFile = new File(filePath);
            AudioInputStream audioIn = AudioSystem.getAudioInputStream(soundFile);
            Clip clip = AudioSystem.getClip();
            clip.open(audioIn);
            clip.start();

            Thread.sleep(clip.getMicrosecondLength() / 1000);

        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException | InterruptedException e) {
            e.printStackTrace();
        }
    }

    // TYPEWRITER EFFECT
    public static void typewriterPrint(String text, int delay) throws InterruptedException {
        for (char c : text.toCharArray()) {
            System.out.print(c);
            Thread.sleep(delay);
        }
        System.out.println();
    }

    //RESET THE GAME
    public static double currentStamina; 

    public static void resetGameState() {
        friendChallengeDone = false;
        guardChallengeDone = false;
        pqaChallengeDone = false;
        requirement = false;
        requiredForm = "";
        currentStamina = START_STAMINA;
    }

    
    //PLAY AGAIN 
    public static boolean playAgain(Scanner scanner) {
        
        String playAgainPrompt = ANSI_GREEN +
                "                         ┌─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐\n" +
                "                         │                                                                                                                     │\n" +
                "                         │                                  Do you want to play again? ('Y' for Yes, 'N' for No)                                   │\n" +
                "                         │                                                                                                                     │\n" +
                "                         └─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" +
                ANSI_RESET;
        System.out.println(playAgainPrompt);
        
        System.out.print(CYAN_BOLD + "                         Enter your choice: " + ANSI_RESET);
        char choice = scanner.next().toUpperCase().charAt(0);

        if (choice == 'Y') {
            resetGameState(); 
            try {
                main(new String[]{}); 
            } catch (IOException e) {
                e.printStackTrace();
            }
        } else {
        	String goodbyeMessage = ANSI_RED +
        	        "                         ┌─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐\n" +
        	        "                         │                                                                                                                     │\n" +
        	        "                         │                                         Thank you for playing! Goodbye!                                             │\n" +
        	        "                         │                                                                                                                     │\n" +
        	        "                         └─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" +
        	        ANSI_RESET;
        	System.out.println(goodbyeMessage);
            System.exit(0); 
        }
        return false;
    }
    
    //CHALLENGE METHOD
    public static double getChallenge(String currentLocation, double currentStamina, char questChoice) {
        Scanner scanner = new Scanner(System.in);

        String gameOver = ANSI_RED +
                "                                        ╔───────────────────────────────────────────────────────────────────────────────────╗ \n" +
                "                                        │                                                                                   │ \n" +
                "                                        │                                                                                   │ \n" +
                "                                        │                                                                                   │ \n" +
                "                                        │       ▄████  ▄▄▄       ███▄ ▄███▓▓█████     ▒█████   ██▒   █▓▓█████  ██▀███       │ \n" +
                "                                        │      ██▒ ▀█▒▒████▄    ▓██▒▀█▀ ██▒▓█   ▀    ▒██▒  ██▒▓██░   █▒▓█   ▀ ▓██ ▒ ██▒     │ \n" +
                "                                        │     ▒██░▄▄▄░▒██  ▀█▄  ▓██    ▓██░▒███      ▒██░  ██▒ ▓██  █▒░▒███   ▓██ ░▄█ ▒     │ \n" +
                "                                        │     ░▓█  ██▓░██▄▄▄▄██ ▒██    ▒██ ▒▓█  ▄    ▒██   ██░  ▒██ █░░▒▓█  ▄ ▒██▀▀█▄       │ \n" +
                "                                        │     ░▒▓███▀▒ ▓█   ▓██▒▒██▒   ░██▒░▒████▒   ░ ████▓▒░   ▒▀█░  ░▒████▒░██▓ ▒██▒     │ \n" +
                "                                        │      ░▒   ▒  ▒▒   ▓▒█░░ ▒░   ░  ░░░ ▒░ ░   ░ ▒░▒░▒░    ░ ▐░  ░░ ▒░ ░░ ▒▓ ░▒▓░     │ \n" +
                "                                        │       ░   ░   ▒   ▒▒ ░░  ░      ░ ░ ░  ░     ░ ▒ ▒░    ░ ░░   ░ ░  ░  ░▒ ░ ▒░     │ \n" +
                "                                        │     ░ ░   ░   ░   ▒   ░      ░      ░      ░ ░ ░ ▒       ░░     ░     ░░   ░      │ \n" +
                "                                        │           ░       ░  ░       ░      ░  ░       ░ ░        ░     ░  ░   ░          │ \n" +
                "                                        │                                                          ░                        │ \n" +
                "                                        │                                                                                   │ \n" +
                "                                        │               You failed to abide by what the challenge is seeking.               │ \n" +
                "                                        │                                                                                   │ \n" +
                "                                        │                                                                                   │ \n" +
                "                                        ╚───────────────────────────────────────────────────────────────────────────────────╝" + ANSI_RESET;

        String challenge = " ";
        String guard = ANSI_RED +
                "                                  ┌─────────────────────────────────────────────────────────────────────────────────────────────────────┐ \n" +
                "	                          │   |\\                                                                                            /|  │ \n" +
                "	                          │   | \\	  	                          .:=:=:.                                          / |  │ \n" +
                "	                          │   |  \\                                       i;'~ ~`:i                                        /  |  │ \n" +
                "	                          │   |   \\______________________________________! ~   ~ !_______________________________________/   |  │ \n" +
                "	                          │   |	   |	                                (. -   - .)                                      |  /|  │ \n" +
                "	                          │   |	   |  ______	                 ______  !   <   !  ______                       ______  | / |  │ \n" +
                "	                          │   |	   |  |    |                     |    |   \\ ·-· /   |    |                       |    |  ||  |  │ \n" +
                "	                          │   |	   |  |	  o|                     |   o|   !`._.'!   |   o|		         |   o|  ||  |  │ \n" +
                "	                          │   |	   |__|____|_____________________|____|__/`-. .-'\\__|____|_______________________|____|__||o |  │ \n" +
                "	                          │   |	  /	                            _.-~'\\_/\\ /\\_/`~-._ 		                 \\|  |  │ \n" +
                "	                          │   |	 /                                 /'        V         `\\	  	                  \\  |  │ \n" +
                "	                          │   | /                                 /          |           \\                                 \\ |  │ \n" +
                "	                          │   |/                                 /           |            \\                                 \\|  │ \n" +
                "                                  └─────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET;

        // ASSIGNS CHALLENGE IN SPEC LOCATION
        switch (currentLocation) {
            case "CBPA":
                challenge = "friendChallenge";
                break;
            case "COENG":
                challenge = "guardChallenge";
                break;
            case "REG":
                challenge = "pqaChallenge";
                break;
        }

        // CHALLENGE
        //FRIEND IN CBPA
        String friend = ANSI_RED +
            	"\t                          ┌─────────────────────────────────────────────────────────────────────────────────────────────────────┐ \n" +
          	    "\t                          │   |\\                                                                                             /| │ \n" +
            	"\t                          │   |	\\  	                                     _..._	  	  	                    / | │ \n" +       
            	"\t                          │   |	 \\ 	                                   .~(|||)~.    	  	                   /  | │ \n" +  
            	"\t                          │   |	  \\	                                  ((//'~`\\\\))     	  	                  /   | │ \n" +
            	"\t                          │   |	   \\______________________________________(! .   . !)____________________________________/    | │ \n" +
            	"\t                          │   |	   |	                                  (. O   O .)     	  	                 |    | │ \n" +
            	"\t                          │   |	   |	  ____________                     !   u   !      	      _____________      |    | │ \n" +
            	"\t                          │   |	   |      |     |    |                      \\ )-( /       	      |	    |     |      |    | │ \n" +
            	"\t                          │   |	   |	  |    o|o   |                      !`._.'!       	      |	   o|o    |      |    | │ \n" +
            	"\t                          │   |	   |______|_____|____|_____________________/`-._.-'\\__________________|_____|_____|______|    | │ \n" +
            	"\t                          │   |	  /	                             _.-~'\\_/ |o\\_/`~-._ 	                      	 \\    | │ \n" +
            	"\t                          │   |	 /                                  /'  \\     |o      /  `\\	  	                  \\   | │ \n" +
            	"\t                          │   | /                                -/'    \\     |o     /     \\                               \\  | │ \n" +
          	    "\t                          │   |/                                 /       \\    |o    /       \\                               \\ | │ \n" +
            	"\t                          └─────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET;  

        switch (challenge) {
            case "friendChallenge":
                if (!friendChallengeDone) {
                    System.out.println("  ");
                    System.out.println( ANSI_RED +
                            "                                  ┌─────────────────────────────────────────────────────────────────────────────────────────────────────┐ \n" +
                            "                                  │                                                                                                     │ \n" +
                            "                                  │ 	  ______  __    __       ___       __       __       _______ .__   __.   _______  _______ 	│ \n" +
                            "                                  │	 /      ||  |  |  |     /   \\     |  |     |  |     |   ____||  \\ |  |  /  _____||   ____|	│ \n" +
                            "                                  │	|  ,----'|  |__|  |    /  ^  \\    |  |     |  |     |  |__   |   \\|  | |  |  __  |  |__   	│ \n" +
                            "                                  │	|  |     |   __   |   /  /_\\  \\   |  |     |  |     |   __|  |  . `  | |  | |_ | |   __|  	│ \n" +
                            "                                  │	|  `----.|  |  |  |  /  _____  \\  |  `----.|  `----.|  |____ |  |\\   | |  |__| | |  |____ 	│ \n" +
                            "                                  │	 \\______||__|  |__| /__/     \\__\\ |_______||_______||_______||__| \\__|  \\______| |_______|	│ \n" +
                            "                                  │                                                                                                     │ \n" +
                            "                                  └─────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET);

                    String friendA = ANSI_YELLOW +
                            "                         ┌─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐\n" +
                            "                         │                                                                                                                     │\n" +
                            "                         │                           Your friend is here and he wants to have a conversation with you!                         │\n" +
                            "                         │                                                                                                                     │\n" +
                            "                         │       FRIEND: Hi there! I was not expecting to see you here, how have you been? It's been a long time since         │\n" +
                            "                         │             I saw you. I have a bunch of stories to tell you! This is good! What are you doing here?                │\n" +
                            "                         │                                                                                                                     │\n" +
                            "                         └─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘\n" +
                            "                         ┌─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐\n" +
                            "                         │                                                                                                                     │\n" +
                            "                         │                                           Choose your response a your friend:                                       │\n" +
                            "                         │                                                                                                                     │\n" +
                            "                         │  A. Hello! I am looking for my professor because I have an Incomplete Grade.                                        │\n" +
                            "                         │  B. Hi! I forgot my LMS password that is why I am looking for my prof, I have to finish the tasks uploaded there.   │\n" +
                            "                         │  C. I am planning to drop from my program since I am having a hard time, and I realized that this is not for me.    │\n" +
                            "                         │                                                                                                                     │\n" +
                            "                         └─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" +
                            ANSI_RESET;


                    playFriend("C:\\Users\\Trisha Miranda\\Downloads\\MeetMeFaculty\\friend2.wav");
                    System.out.println(friend);
                    for (String line : friendA.split("\n")) {
                        try {
                            typewriterPrint(line, 3);
                        } catch (InterruptedException e) {
                            throw new RuntimeException(e);
                        }
                    }
                    System.out.println();
                    System.out.print(CYAN_BOLD +              "                         PLAYER: ");
                    String playerResponse1 = scanner.nextLine().toUpperCase();  //player's response (A, B, or C)

                    switch (playerResponse1) {
                        case "A":
                            System.out.println(ANSI_YELLOW +              "                         ┌─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐");
                            System.out.println(                         "                         │                                                                                                                     │");
                            System.out.println(                         "                         │                 PLAYER: Hello! I am looking for my professor because I have an Incomplete Grade.                    │");
                            System.out.println(                         "                         │                                                                                                                     │");
                            System.out.println(                           "                         └─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET);
                            break;
                        case "B":
                            System.out.println(ANSI_YELLOW +              "                         ┌─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐");
                            System.out.println(                         "                         │                                                                                                                     │");
                            System.out.println(                         "                         │     PLAYER: Oh! I forgot my LMS password that is why I am looking for my prof, I have to finish the tasks there.    │");
                            System.out.println(                         "                         │                                                                                                                     │");
                            System.out.println(                           "                         └─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET);
                            break;
                        case "C":
                            System.out.println(ANSI_YELLOW +              "                         ┌─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐");
                            System.out.println(                         "                         │                                                                                                                     │");
                            System.out.println(                         "                         │ PLAYER: I am planning to drop from my program since I am having a hard time, and I realized that this is not for me.│");
                            System.out.println(                         "                         │                                                                                                                     │");
                            System.out.println(                           "                         └─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET);
                            break;
                        default:
                            playLaugh("C:\\Users\\Trisha Miranda\\Downloads\\MeetMeFaculty\\laugh.wav");
                            System.out.println(ANSI_RED +                 "                         ┌─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐");
                            System.out.println(                         "                         │                                                                                                                     │");
                            System.out.println(                         "                         │            Invalid choice. You're not listening to me, I thought you're my friend. You're dead!                     │");
                            System.out.println(                         "                         │                                                                                                                     │");
                            System.out.println(                           "                         └─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET);
                            System.out.println(gameOver);
                            playGameover("C:\\Users\\Trisha Miranda\\Downloads\\MeetMeFaculty\\laugh.wav");
                            playAgain(scanner);
                    }

                    String friendB = ANSI_YELLOW +
                            "                         ┌─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐\n" +
                            "                         │                                                                                                                     │\n" +
                            "                         │    FRIEND: Oh! That's why you're here. You know, it's been such a busy week. I have a bunch of activities and       │\n" +
                            "                         │            assignments to submit this week, and it's so frustrating. But, I have to go now. I hope you find your    │\n" +
                            "                         │            professor. It was nice seeing you!                                                                       │\n" +
                            "                         │                                                                                                                     │\n" +
                            "                         └─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘\n" +
                            "                         ┌─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐\n" +
                            "                         │                                                                                                                     │\n" +
                            "                         │                                     Choose your response to your friend:                                            │\n" +
                            "                         │     A. I know the feeling! The stress is real right now. Hope you manage to finish everything on time! Bye!         │\n" +
                            "                         │     B. Yeah, I get it! Good luck with all your assignments. I'll make sure to find my professor. See you around.    │\n" +
                            "                         │     C. It's tough, huh? Hang in there, we'll both get through this week. Take care!                                 │\n" +
                            "                         │                                                                                                                     │\n" +
                            "                         └─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" +
                            ANSI_RESET;


                    playFriend("C:\\Users\\Trisha Miranda\\Downloads\\MeetMeFaculty\\friend2.wav");
                    for (String line : friendB.split("\n")) {
                        try {
                            typewriterPrint(line, 3);
                        } catch (InterruptedException e) {
                            throw new RuntimeException(e);
                        }
                    }

                    System.out.println();
                    System.out.print(CYAN_BOLD +              "                         PLAYER: ");
                    String playerResponse2 = scanner.nextLine().toUpperCase();

                    switch (playerResponse2) {
                        case "A":
                            System.out.println(ANSI_YELLOW +              "                         ┌─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐");
                            System.out.println(                         "                         │                                                                                                                     │");
                            System.out.println(                         "                         │      PLAYER: I know the feeling! The stress is real right now. Hope you manage to finish everything on time! Bye!   │");
                            System.out.println(                         "                         │                                                                                                                     │");
                            System.out.println(                         "                         └─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘");
                            break;
                        case "B":
                            System.out.println(ANSI_YELLOW +              "                         ┌─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐");
                            System.out.println(                         "                         │                                                                                                                     │");
                            System.out.println(                         "                         │   PLAYER: Yeah, I get it! Good luck with all your assignments. I'll make sure to find my professor. See you around. │");
                            System.out.println(                         "                         │                                                                                                                     │");
                            System.out.println(                           "                         └─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET);
                            break;
                        case "C":
                            System.out.println(ANSI_YELLOW +              "                         ┌─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐");
                            System.out.println(                         "                         │                                                                                                                     │");
                            System.out.println(                         "                         │                 PLAYER: It’s tough, huh? Hang in there, we'll both get through this week. Take care!                │");
                            System.out.println(                         "                         │                                                                                                                     │");
                            System.out.println(                           "                         └─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET);
                            break;
                        default:
                            System.out.println(ANSI_RED +                 "                         ┌─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐");
                            System.out.println(                         "                         │                                                                                                                     │");
                            System.out.println(                         "                         │              Invalid choice. You're not listening to me, I thought you're my friend. You're dead!                   │");
                            System.out.println(                         "                         │                                                                                                                     │");
                            System.out.println(                           "                         └─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET);

                            System.out.println(gameOver);
                            playGameover("C:\\Users\\Trisha Miranda\\Downloads\\MeetMeFaculty\\gameover.wav");
                            playAgain(scanner);
                    }

                    String done;
                    while (true) {
                        System.out.println("    ");
                        System.out.print(CYAN_BOLD +                 "                         Enter 'done' to continue: " + ANSI_RESET);
                        done = scanner.nextLine().trim();
                        if (done.equalsIgnoreCase("done")) {
                            friendChallengeDone = true;
                            currentStamina -= FRIEND_STAMINA_LOSS;
                            System.out.println("    ");
                            System.out.println(ANSI_GREEN +                 "                         ┌─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐");
                            System.out.println(                           "                         │                                                                                                                     │");
                            System.out.println(                           "                         │                                        You may now continue with your journey.                                      │");
                            System.out.println(                           "                         │                                                                                                                     │");
                            System.out.println(                             "                         └─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET);


                            break;
                        } else {
                            System.out.println(RED_BOLD +                 "                         Try again." + ANSI_RESET);
                        }
                    }
                }
                break;


            //GUARD IN COENG
            case "guardChallenge":
                if (!guardChallengeDone) {
                    String[] correctAnswer = {"white-blouse", "maroon-skirt", "school id", "maroon-necktie", "black-shoes"};
                    System.out.println("    ");
                    System.out.println( ANSI_RED +
                            "                                  ┌─────────────────────────────────────────────────────────────────────────────────────────────────────┐ \n" +
                            "                                  │                                                                                                     │ \n" +
                            "                                  │ 	  ______  __    __       ___       __       __       _______ .__   __.   _______  _______ 	│ \n" +
                            "                                  │	 /      ||  |  |  |     /   \\     |  |     |  |     |   ____||  \\ |  |  /  _____||   ____|	│ \n" +
                            "                                  │	|  ,----'|  |__|  |    /  ^  \\    |  |     |  |     |  |__   |   \\|  | |  |  __  |  |__   	│ \n" +
                            "                                  │	|  |     |   __   |   /  /_\\  \\   |  |     |  |     |   __|  |  . `  | |  | |_ | |   __|  	│ \n" +
                            "                                  │	|  `----.|  |  |  |  /  _____  \\  |  `----.|  `----.|  |____ |  |\\   | |  |__| | |  |____ 	│ \n" +
                            "                                  │	 \\______||__|  |__| /__/     \\__\\ |_______||_______||_______||__| \\__|  \\______| |_______|	│ \n" +
                            "                                  │                                                                                                     │ \n" +
                            "                                  └─────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET);
                    System.out.println(guard);
                    String guardA = ANSI_YELLOW +
                            "                         ┌─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐\n" +
                            "                         │                                                                                                                     │\n" +
                            "                         │                Enumerate the complete school uniform for a female student at CNSC: Answer should be in              │\n" +
                            "                         │                (Color-Garment) format if applicable.                                                                │\n" +
                            "                         │                                                                                                                     │\n" +
                            "                         └─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" +
                            ANSI_RESET;  

                    playGuard("C:\\Users\\Trisha Miranda\\Downloads\\MeetMeFaculty\\guard.wav");
                    for (String line : guardA.split("\n")) {
                        try {
                            typewriterPrint(line, 3);
                        } catch (InterruptedException e) {
                            throw new RuntimeException(e);
                        }
                    }

                    String[] playerAnswer = new String[5];

                    for (int i = 0; i < 5; i++) {
                        System.out.print("                             " + (i + 1) + ". ");
                        System.out.print("");
                        playerAnswer[i] = scanner.nextLine().trim().toLowerCase();
                    }

                    Arrays.sort(correctAnswer);
                    Arrays.sort(playerAnswer);

                    for (int i = 0; i < correctAnswer.length; i++) {
                        correctAnswer[i] = correctAnswer[i].toLowerCase();
                    }
                    for (int i = 0; i < playerAnswer.length; i++) {
                        playerAnswer[i] = playerAnswer[i].toLowerCase();
                    }

                    if (Arrays.equals(correctAnswer, playerAnswer)) {
                        guardChallengeDone = true;
                        currentStamina -= CHALLENGE_STAMINA_LOSS;
                        System.out.println("    ");
                        System.out.println(ANSI_GREEN +                 "                         ┌─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐");
                        System.out.println(                           "                         │                                                                                                                     │");
                        System.out.println(                           "                         │                                   Correct! You may now continue with your journey.                                  │");
                        System.out.println(                           "                         │                                                                                                                     │");
                        System.out.println(                             "                         └─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET);
                    } else {
                        System.out.println(gameOver);
                        playGameover("C:\\Users\\Trisha Miranda\\Downloads\\MeetMeFaculty\\gameover.wav");
                        playAgain(scanner);
                    }
                }
                break;

            //PQA IN REG
            case "pqaChallenge":
                if (!pqaChallengeDone) {
                    String pqa = ANSI_RED +
                            "                                  ┌─────────────────────────────────────────────────────────────────────────────────────────────────────┐ \n" +
                            "                                  │   |\\                                                                                            /|  │ \n" +
                            "                                  │   |	\\ 	                                    _._        		                           / |  │ \n" +
                            "                                  │   |	 \\ 	                                  (\\!/)        		                          /  |  │ \n" +
                            "                                  │   |	  \\	                                .(|||||).      		                         /   |	│ \n" +
                            "                                  │   |	   \\ 	                               ((/·'~`·\\))     		                        /    |  │ \n" +
                            "                                  │   |	    \\_________________________________(!_______!)______________________________________/     |  │ \n" +
                            "                                  │   |	     |                                 ((  /-\\  ))     		                       |     |  │ \n" +
                            "                                  │   |	     |	                                |`' u `'|      		                       |     |  │ \n" +
                            "                                  │   |	     |__________________________________!  )-(  !______________________________________|     |  │ \n" +
                            "                                  │   |	    /	                                 !.___.!       		                       \\     |  │ \n" +
                            "                                  │   |	   /	                                /`-. .-'\\      		                        \\    |  │ \n" +
                            "                                  │   |	  / 	                          _.-~'\\_/\\ /\\_/`~-._ 		                         \\   |  │ \n" +
                            "                                  │   |	 /                               / '  \\     V       /`\\	  	                          \\  |  │ \n" +
                            "                                  │   | /                              /                        \\                                  \\ |  │ \n" +
                            "                                  └─────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET;
                    String pqaA = ANSI_YELLOW +
                            "                         ┌─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐\n" +
                            "                         │                                                                                                                     │\n" +
                            "                         │                 PQA: You look like a CCMS student here at CNSC. Can you tell me the CNSC vision?                    │\n" +
                            "                         │                                                                                                                     │\n" +
                            "                         └─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" +
                            ANSI_RESET;
                    String correctVision = "CNSC as a premier higher education institution in the Bicol region.";
                    System.out.println("   ");
                    System.out.println( ANSI_RED +
                            "                                  ┌─────────────────────────────────────────────────────────────────────────────────────────────────────┐ \n" +
                            "                                  │                                                                                                     │ \n" +
                            "                                  │ 	  ______  __    __       ___       __       __       _______ .__   __.   _______  _______ 	│ \n" +
                            "                                  │	 /      ||  |  |  |     /   \\     |  |     |  |     |   ____||  \\ |  |  /  _____||   ____|	│ \n" +
                            "                                  │	|  ,----'|  |__|  |    /  ^  \\    |  |     |  |     |  |__   |   \\|  | |  |  __  |  |__   	│ \n" +
                            "                                  │	|  |     |   __   |   /  /_\\  \\   |  |     |  |     |   __|  |  . `  | |  | |_ | |   __|  	│ \n" +
                            "                                  │	|  `----.|  |  |  |  /  _____  \\  |  `----.|  `----.|  |____ |  |\\   | |  |__| | |  |____ 	│ \n" +
                            "                                  │	 \\______||__|  |__| /__/     \\__\\ |_______||_______||_______||__| \\__|  \\______| |_______|	│ \n" +
                            "                                  │                                                                                                     │ \n" +
                            "                                  └─────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET);
                    playQas("C:\\Users\\Trisha Miranda\\Downloads\\MeetMeFaculty\\qas.wav");
                    System.out.println(pqa);
                    System.out.println("    ");
                    for (String line : pqaA.split("\n")) {
                        try {
                            typewriterPrint(line, 3);
                        } catch (InterruptedException e) {
                            throw new RuntimeException(e);
                        }
                    }
                    System.out.println("    ");
                    System.out.print(CYAN_BOLD +                 "                         The CNSC VISION IS:  ");
                    String vision = scanner.nextLine();

                    if (vision.equalsIgnoreCase(correctVision)) {
                        pqaChallengeDone = true;
                        currentStamina -= CHALLENGE_STAMINA_LOSS;
                        System.out.println("    ");
                        System.out.println(ANSI_GREEN +                 "                         ┌─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐");
                        System.out.println(                           "                         │                                                                                                                     │");
                        System.out.println(                           "                         │                                   Correct! You may now continue with your journey.                                  │");
                        System.out.println(                           "                         │                                                                                                                     │");
                        System.out.println(                             "                         └─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET);

                        registrar(currentLocation, pqaChallengeDone, questChoice);
                    } else {
                        System.out.println(gameOver);
                        playGameover("C:\\Users\\Trisha Miranda\\Downloads\\MeetMeFaculty\\gameover.wav");
                        playAgain(scanner);
                    }
                }
                break;
        }
        return currentStamina;
    }

    // METHOD FOR REQUIREMENTS AT REG
    public static void registrar(String currentLocation, boolean pqaChallengeDone, char questChoice) {
        Scanner scanner = new Scanner(System.in);
        if (currentLocation.equals("REG") && pqaChallengeDone) {
            System.out.println("    ");
            System.out.println(ANSI_BLUE +              "                         ┌─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐");
            System.out.println(                       "                         │                                                                                                                     │");
            System.out.println(                       "                         │                                      You are now at the Registrar's Office.                                         │");
            System.out.println(                       "                         │                                                                                                                     │");
            System.out.println(                         "                         └─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET);
            System.out.println("    ");
            System.out.println(ANSI_BLUE +              "                         ┌─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐");
            System.out.println(                       "                         │                                                                                                                     │");
            System.out.println(                       "                         │                                          Registrar: What is your query?                                             │");
            System.out.println(                       "                         │                                                                                                                     │");
            System.out.println(                         "                         └─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET);

            System.out.println(ANSI_BLUE +              "                         ┌─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐");
            System.out.println(                       "                         │                                                                                                                     │");
            System.out.println(                       "                         │                                                       QUERY:                                                        │");
            if (questChoice == 'A') {
                System.out.println(                       "                         │                                                A. Get Completion Form                                               │");
            } else if (questChoice == 'C') {
                System.out.println(                       "                         │                                                A. Get Dropping Form                                              │");
            }
            System.out.println(                       "                         │                                                B. Just Passing By                                                   │");
            System.out.println(                       "                         │                                                                                                                     │");
            System.out.println(                         "                         └─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET);

            // REG QUERY INPUT
            char regQuery;

            while (true) {
                System.out.print(CYAN_BOLD +              "                         My query is : ");
                regQuery = scanner.next().toUpperCase().charAt(0);

                if (regQuery == 'A' && questChoice == 'B') {
                    System.out.println(RED_BOLD +              "                         Invalid input. Please enter B." + ANSI_RESET);
                    continue;
                }
                if (regQuery == 'A' || regQuery == 'B') {
                    break;
                } else {
                    System.out.println(RED_BOLD +              "                         Invalid input. Please enter correct letter." + ANSI_RESET);

                }
            }

            //QUERY CHOICE ACTION
            if (regQuery == 'A') {
                if (questChoice == 'A') {
                    System.out.println("    ");
                    System.out.println(ANSI_GREEN +              "                         ┌─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐");
                    System.out.println(                        "                         │                                                                                                                     │");
                    System.out.println(                        "                         │                                         You have received the Completion Form.                                      │");
                    System.out.println(                        "                         │                                                                                                                     │");
                    System.out.println(                          "                         └─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET);
                    requirement = true; // REQUIREMENT WILL BE TRUE WHEN FORM IS RECEIVED
                } else if (questChoice == 'C') {
                    System.out.println("    ");
                    System.out.println(ANSI_GREEN +              "                         ┌─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐");
                    System.out.println(                        "                         │                                                                                                                     │");
                    System.out.println(                        "                         │                                         You have received the Dropping Form.                                        │");
                    System.out.println(                        "                         │                                                                                                                     │");
                    System.out.println(                          "                         └─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET);
                    requirement = true; // REQUIREMENT WILL BE TRUE WHEN FORM IS RECEIVED
                }
            } else if (regQuery == 'B') {
                System.out.println("    ");
                System.out.println(ANSI_GREEN +              "                         ┌─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐");
                System.out.println(                        "                         │                                                                                                                     │");
                System.out.println(                        "                         │                        You have just passed by the Registrars Office, continue your journey.                        │");
                System.out.println(                        "                         │                                                                                                                     │");
                System.out.println(                          "                         └─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET);

            }
        }
    }


    private static void handleSettings(Scanner scanner) {

        String invalid = ANSI_RED +
                "                                    ┌──────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐ \n" +
                "                                    │                                                                                                                  │ \n" +
                "                                    │                            I can't seem to recognize that, child. Please try again.                              │ \n" +
                "                                    │                                                                                                                  │ \n" +
                "                                    └──────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET;

        String settings = ANSI_GREEN +
                "	  	┌──────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐ \n" +
                "          │                                                                                                                                                      │ \n" +
                "          │                                                                                                                                                      │ \n" +
                "          │                                                                                                                                                      │ \n" +
                "	  │                                  /==================================================================================\\                                │ \n" +
                "	  │                                  ||                                                                                ||                                │ \n" +
                "	  │                                  ||    ____    _    __  __ _____   ____  _____ _____ _____ ___ _   _  ____ ____    ||                                │ \n" +
                "	  │                                  ||   / ___|  / \\  |  \\/  | ____| / ___|| ____|_   _|_   _|_ _| \\ | |\\/___/ ___|   ||                                │ \n" +
                "	  │                                  ||  | |  _  / _ \\ | |\\/| |  _|   \\___ \\|  _|   | |   | |  | ||  \\| | |  _\\___ \\   ||                                │ \n" +
                "	  │                                  ||  | |_| |/ ___ \\| |  | | |___   ___) | |___  | |   | |  | || |\\  | |_| |___) |  ||                                │ \n" +
                "	  │                                  ||   \\____/_/   \\_\\_|  |_|_____| |____/|_____| |_|   |_| |___|_| \\_|\\____|____/   ||                                │ \n" +
                "	  │                                  ||                                                                                ||                                │ \n" +
                "	  │                                  \\==================================================================================/                                │ \n" +
                "          │                                                                                                                                                      │ \n" +
                "          │                                                                                                                                                      │ \n" +
                "          │                                                                                                                                                      │ \n" +
                "          │                                          AUDIO SETTINGS:                                    					         	 │ \n" +
                "          │                                          Press 1 to turn on Game Audio    * +++++++++++++++++++++++++++++++ *                                        │ \n" +
                "          │                                          Press 2 to mute Game Audio       * ------------------------------- *                                        │ \n" +
                "          │                                                                                                                                                      │ \n" +
                "          │                                                                                                                                                      │ \n" +

                "          │                                                                                                                                                      │ \n" +
                "          │                                                                                                                                                      │ \n" +
                "          │                                                           --- Enter 'M' to go back to menu ---                                                       │ \n" +
                "          │                                                                                                                                                      │ \n" +
                "          └──────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET;

        clearScreen();
        System.out.println(settings);
        String audio = scanner.nextLine().trim();

        switch (audio.toUpperCase()) {
            case "1":
                startBackgroundMusic("C:\\Users\\Trisha Miranda\\Downloads\\MeetMeFaculty\\gameaudio.wav");
                break;
            case "2":
                stopMusic();
                break;
            case "M":
                try {
                    main(new String[]{});
                } catch (IOException e) {
                    e.printStackTrace();
                }
                break;
            default:
                System.out.println(invalid);
                audio = scanner.nextLine();
        }
    }

    public static void startBackgroundMusic(String filePath) {
        Scanner scanner = new Scanner(System.in);

        String gameAudio1 = ANSI_RED +
                "          ┌────────────────────────────────────────────────┐ \n" +
                "          │                                                │ \n" +
                "          │            Game audio is playing...            │ \n" +
                "          │                                                │ \n" +
                "          └────────────────────────────────────────────────┘" + ANSI_RESET;

        String invalid = ANSI_RED +
                "          ┌────────────────────────────────────────────────┐ \n" +
                "          │                                                │     \n" +
                "          │                 Invalid Input                  │     \n" +
                "          │        Press '2' to turn off Game Audio        │     \n" +
                "          │          Press 'M' to go back to menu          │     \n" +
                "          │                                                │     \n" +
                "          └────────────────────────────────────────────────┘" + ANSI_RESET;

        System.out.println(gameAudio1);
        if (clip != null && clip.isRunning()) {
            System.out.println(gameAudio1);
            return;
        }

        Thread musicThread = new Thread(() -> playSound(filePath));
        musicThread.start();

        String key2 = scanner.nextLine();
        while (true) {
            switch (key2.toUpperCase()) {
                case "2":
                    stopMusic();
                case "M":
                    try {
                        main(new String[]{});
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                    return;
                default:
                    System.out.println(invalid);
                    key2 = scanner.nextLine();
            }
        }
    }

    public static void playSound(String filePath) {
        try {
            File soundFile = new File(filePath);

            if (!soundFile.exists()) {
                System.out.println("File not found: " + soundFile.getAbsolutePath());
                return;
            }

            AudioInputStream audioStream = AudioSystem.getAudioInputStream(soundFile);
            clip = AudioSystem.getClip();
            clip.open(audioStream);
            clip.loop(Clip.LOOP_CONTINUOUSLY);
            clip.start();

        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            e.printStackTrace();
        }
    }

    public static void stopMusic() {
        Scanner scanner = new Scanner(System.in);

        String gameAudio0 = ANSI_RED +
                "          ┌────────────────────────────────────────────────┐ \n" +
                "          │                                                │ \n" +
                "          │         Game audio stopped playing...          │ \n" +
                "          │                                                │ \n" +
                "          └────────────────────────────────────────────────┘" + ANSI_RESET;

        String noMusic = ANSI_RED +
                "          ┌────────────────────────────────────────────────┐ \n" +
                "          │                                                │ \n" +
                "          │            No music is playing...              │ \n" +
                "          │                                                │ \n" +
                "          └────────────────────────────────────────────────┘" + ANSI_RESET;

        String invalid = ANSI_RED +
                "          ┌────────────────────────────────────────────────┐ \n" +
                "          │                                                │     \n" +
                "          │         Press '1' to turn on Game Audio        │     \n" +
                "          │          Press 'M' to go back to menu          │     \n" +
                "          │                                                │     \n" +
                "          └────────────────────────────────────────────────┘" + ANSI_RESET;

        if (clip != null && clip.isRunning()) {
            clip.stop();
            clip.close();
            clip = null;
            System.out.println(gameAudio0);
        } else {
            System.out.println(noMusic);
        }

        String key3 = "";
        while (true) {
            switch (key3.toUpperCase()) {
                case "1":
                    startBackgroundMusic("C:\\Users\\Trisha Miranda\\Downloads\\MeetMeFaculty\\gameaudio.wav");
                case "M":
                    try {
                        main(new String[]{});
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                    return;
                default:
                    System.out.println(invalid);
                    key3 = scanner.nextLine();
            }
        }

    }

    private static void instruMenu() {

        String instructions = ANSI_BLUE +
                "          ┌──────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐ \n" +
                "          │                                                                                                                                                      │ \n" +
                "          │                                                                                                                                                      │ \n" +
                "          │     _____                                                                                                                                  _____     │ \n" +
                "          │    ( ___ )--------------------------------------------------------------------------------------------------------------------------------( ___ )    │ \n" +
                "          │     |   |                                                                                                                                  |   |     │ \n" +
                "          │     |   | 8888888 888b    888  .d8888b. 88888888888 8888888b.  888     888  .d8888b. 88888888888 8888888 .d88888b.  888b    888  .d8888b.  |   |     │ \n" +
                "          │     |   |   888   8888b   888 d88P  Y88b    888     888   Y88b 888     888 d88P  Y88b    888       888  d88P\" \"Y88b 8888b   888 d88P  Y88b |   |     │ \n" +
                "          │     |   |   888   88888b  888 Y88b.         888     888    888 888     888 888    888    888       888  888     888 88888b  888 Y88b.      |   |     │ \n" +
                "          │     |   |   888   888Y88b 888  \"Y888b.      888     888   d88P 888     888 888           888       888  888     888 888Y88b 888  \"Y888b.   |   |     │ \n" +
                "          │     |   |   888   888 Y88b888     \"Y88b.    888     8888888P\"  888     888 888           888       888  888     888 888 Y88b888     \"Y88b. |   |     │ \n" +
                "          │     |   |   888   888  Y88888       \"888    888     888 T88b   888     888 888    888    888       888  888     888 888  Y88888       \"888 |   |     │ \n" +
                "          │     |   |   888   888   Y8888 Y88b  d88P    888     888  T88b  Y88b. .d88P Y88b  d88P    888       888  Y88b. .d88P 888   Y8888 Y88b  d88P |   |     │ \n" +
                "          │     |   | 8888888 888    Y888  \"Y8888P\"     888     888   T88b  \"Y88888P\"   \"Y8888P\"     888     8888888 \"Y88888P\"  888    Y888  \"Y8888P\"  |   |     │ \n" +
                "          │     |___|                                                                                                                                  |___|     │ \n" +
                "          │    (_____)--------------------------------------------------------------------------------------------------------------------------------(_____)    │ \n" +
                "          │                                                                                                                                                      │ \n" +
                "          │                                                                                                                                                      │ \n" +
                "          │                                                                                                                                                      │ \n" +
                "          │                                                           Welcome to MEET ME AT THE FACULTY!                                                         │ \n" +
                "          │                                                                                                                                                      │ \n" +
                "          │                                                                                                                                                      │ \n" +
                "          │               You must choose one of three missions. After selecting a mission, you will be randomly spawned in one of four locations:               │ \n" +
                "          │                                                           College of Arts and Sciences (CAS)                                                         │ \n" +
                "          │                                                 College of Business and Public Administration (CBPA)                                                 │ \n" +
                "          │                                                  College of Computing and Multimedia Studies (CCMS)                                                  │ \n" +
                "          │                                                             College of Engineering (COENG)                                                           │ \n" +
                "          │                                                                                                                                                      │ \n" +
                "          │                                                                                                                                                      │ \n" +
                "          │          Each location has its own route leading to the professor's location. Your stamina will decrease by 2% for every 5 meters traveled.          │ \n" +
                "          │      You will encounter three challenges along the way, depending on the chosen path. Completing each challenge will reduce your stamina by 10%.     │ \n" +
                "          │                 If you have an incomplete grade or wish to drop the program, you must complete the necessary requirements to win.                    │ \n" +
                "          │           The professor will not acknowledge you without the required documents, meaning you cannot win the game. And the game is over.              │ \n" +
                "          │                                                                                                                                                      │ \n" +
                "          │                                                                                                                                                      │ \n" +
                "          │                                                                                                                                                      │ \n" +
                "          │                                                        --- Press any key to go back to menu ---                                                      │ \n" +
                "          │                                                                                                                                                      │ \n" +
                "          └──────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET;

        clearScreen();
        Scanner scanner = new Scanner (System.in);
        System.out.println(instructions);
        String key3 = scanner.nextLine();
        try {
            main(new String[]{});
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) throws IOException {
        enableANSIColors();
        
        Scanner scanner = new Scanner(System.in);
        String[] start = {
                "	  ┌──────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐ ",
                "	  │ 																	                 │ ",
                "          │ 													  				                 │ ",
                "          │                                   ███╗   ███╗███████╗███████╗████████╗    ███╗   ███╗███████╗     █████╗ ████████╗                                   │ ",
                "          │                                   ████╗ ████║██╔════╝██╔════╝╚══██╔══╝    ████╗ ████║██╔════╝    ██╔══██╗╚══██╔══╝                                   │ ",
                "          │                                   ██╔████╔██║█████╗  █████╗     ██║       ██╔████╔██║█████╗      ███████║   ██║                                      │ ",
                "          │                                   ██║╚██╔╝██║██╔══╝  ██╔══╝     ██║       ██║╚██╔╝██║██╔══╝      ██╔══██║   ██║                                      │ ",
                "          │                                   ██║ ╚═╝ ██║███████╗███████╗   ██║       ██║ ╚═╝ ██║███████╗    ██║  ██║   ██║                                      │ ",
                "          │                                   ╚═╝     ╚═╝╚══════╝╚══════╝   ╚═╝       ╚═╝     ╚═╝╚══════╝    ╚═╝  ╚═╝   ╚═╝                                      │ ",
                "          │                                                                                                                                                      │ ",
                "          │                                ████████╗██╗  ██╗███████╗    ███████╗ █████╗  ██████╗██╗   ██╗██╗  ████████╗██╗   ██╗                                 │ ",
                "          │                                ╚══██╔══╝██║  ██║██╔════╝    ██╔════╝██╔══██╗██╔════╝██║   ██║██║  ╚══██╔══╝╚██╗ ██╔╝                                 │ ",
                "          │                                   ██║   ███████║█████╗      █████╗  ███████║██║     ██║   ██║██║     ██║    ╚████╔╝                                  │ ",
                "          │                                   ██║   ██╔══██║██╔══╝      ██╔══╝  ██╔══██║██║     ██║   ██║██║     ██║     ╚██╔╝                                   │ ",
                "          │                                   ██║   ██║  ██║███████╗    ██║     ██║  ██║╚██████╗╚██████╔╝███████╗██║      ██║                                    │ ",
                "          │                                   ╚═╝   ╚═╝  ╚═╝╚══════╝    ╚═╝     ╚═╝  ╚═╝ ╚═════╝ ╚═════╝ ╚══════╝╚═╝      ╚═╝                                    │ ",
                "          │ 					  	             -------- Press A to Play --------		   	       	                                 │ ",
                "          │ 						             ---- Press B for Instructions ---- 	 		                                 │ ",
                "          │                                                          ------ Press C for Setting -------                                                          │ ",
                "          │  																		         │ \n" +
                        "          │                 ██████████████████████████████████████████████████████████████████████████████████████████████████████████████████                   │ ",
                "          │                 ██                   ██                     ██                      ██                    ██                    ██                   │ ",
                "          │███████████████████                   ██                     ██                      ██                    ██                    █████████████████████│ ",
                "          │███████████████████                   ██                     ██                      ██                    ██                    █████████████████████│ ",
                "          │███████████████████                   ██                     ██                      ██                    ██                    █████████████████████│ ",
                "          │███████████████████              ╔═╗╔═╗╔╦╗╔═╗╦═╗╦╔╗╔╔═╗╔═╗  ╔╗╔╔═╗╦═╗╔╦╗╔═╗  ╔═╗╔╦╗╔═╗╔╦╗╔═╗  ╔═╗╔═╗╦  ╦  ╔═╗╔═╗╔═╗              █████████████████████│ ",
                "          │███████████████████              ║  ╠═╣║║║╠═╣╠╦╝║║║║║╣ ╚═╗  ║║║║ ║╠╦╝ ║ ║╣   ╚═╗ ║ ╠═╣ ║ ║╣   ║  ║ ║║  ║  ║╣ ║ ╦║╣               █████████████████████│ ",
                "          │███████████████████              ╚═╝╩ ╩╩ ╩╩ ╩╩╚═╩╝╚╝╚═╝╚═╝  ╝╚╝╚═╝╩╚═ ╩ ╚═╝  ╚═╝ ╩ ╩ ╩ ╩ ╚═╝  ╚═╝╚═╝╩═╝╩═╝╚═╝╚═╝╚═╝              █████████████████████│ ",
                "          │██████████████████████████████████████████████████████████████████████████████████████████████████████████████████████████████████████████████████████│ ",
                "          │███████████████████                   ██                     ██                     ██                     ██                    █████████████████████│ ",
                "          │██████████████████████████████████████████████████████████████████████████████████████████████████████████████████████████████████████████████████████│ ",
                "          │███████████████████╚═╝╚═╝╚═╝╚═╝██████████████████████████████████████████████████████████████████████████████████████╚═╝╚═╝╚═╝╚═╝█████████████████████│ ",
                "          │███████████████████╚═╝╚═╝╚═╝╚═╝██████████████████████████████████████████████████████████████████████████████████████╚═╝╚═╝╚═╝╚═╝█████████████████████│ ",
                "          │███████████████████╚═╝╚═╝╚═╝╚═╝██████████████████████████████████████████████████████████████████████████████████████╚═╝╚═╝╚═╝╚═╝█████████████████████│ ",
                "          │███████████████████╚═╝╚═╝╚═╝╚═╝██████████████████████████████████████████████████████████████████████████████████████╚═╝╚═╝╚═╝╚═╝█████████████████████│ ",
                "          │███████████████████╚═╝╚═╝╚═╝╚═╝██████████████████████████████████████████████████████████████████████████████████████╚═╝╚═╝╚═╝╚═╝█████████████████████│ ",
                "          └──────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘"

        };

        String invalid = ANSI_RED +
                "                                    ┌──────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐ \n" +
                "                                    │                                                                                                                  │ \n" +
                "                                    │                            I can't seem to recognize that, child. Please try again.                              │ \n" +
                "                                    │                                                                                                                  │ \n" +
                "                                    └──────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET;

        String exit = ANSI_RED +
                "          ┌────────────────────────────────────────────────┐ \n" +
                "          │                                                │ \n" +
                "          │                Exiting the game                │ \n" +
                "          │                    Goodbye!                    │ \n" +
                "          │                                                │ \n" +
                "          └────────────────────────────────────────────────┘" + ANSI_RESET;

        clearScreen();
        for (String line : start) {
            System.out.println(ANSI_YELLOW + line + ANSI_RESET);
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("Animation interrupted.");
            }
        }

        System.out.print(CYAN_BOLD + "\n		Loading...");
        for (int i = 0; i < 5; i++) {
            System.out.print(".");
            try {
                Thread.sleep(300);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("Animation interrupted.");
            }
        }
        System.out.println(CYAN_BOLD + "\n		Ready to Play!");
        System.out.print(CYAN_BOLD + "		Enter input: ");

        char startKey = scanner.nextLine().toUpperCase().charAt(0);

        while (startKey != 'A' && startKey != 'B' && startKey != 'C' && startKey != 'X') {
            System.out.println(invalid);
            startKey = scanner.nextLine().toUpperCase().charAt(0);
        }

        if (startKey == 'X') {
            System.out.println(exit);
            System.exit(0);
        } else if (startKey == 'A') {
            game(scanner);
        } else if (startKey == 'B') {
            instruMenu();
        } else if (startKey == 'C') {
            handleSettings(scanner);
            scanner.nextLine();
        }
    }
    
    

    private static void clearScreen() {
        try {
            new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
        } catch (Exception e) {
            System.out.println("Failed to clear screen.");
        }
    }
    
    //COLOR FOR MAPS
    public static String applyColor(String input, String blue, String lightred, String brightcyan, String red) {	
    	final String RESET = "\u001B[0m";
        return input
                .replace("│", blue + "│" + RESET)
                .replace("█", brightcyan + "█" + RESET)
                .replace("║", lightred + "║" + RESET)
                .replace("-", red + "-" + RESET)
                .replace("▓", red + "▓" + RESET)
                .replace("╗", lightred + "╗" + RESET)
                .replace("╝", lightred + "╝" + RESET)
                .replace("╔", lightred + "╔" + RESET)
                .replace("┌", blue + "┌" + RESET)
                .replace("┐", blue + "┐" + RESET) 
                .replace("┘", blue + "┘" + RESET)
                .replace("└", blue + "└" + RESET)
                .replace("╚", lightred + "╚" + RESET)
                .replace("─", blue + "─" + RESET)
                .replace("═", lightred + "═" + RESET);
    }

    public static void game(Scanner scanner) {
        Random random = new Random();
        generateRandomDistances();
        double currentStamina = START_STAMINA;
        String professorLocation = "";
        char key2;
        char questChoice = 0;

        //CHOOSE PLAYERS QUEST AT THE BEGINNING OF THE GAME
        String mission = (ANSI_YELLOW +

                "          ┌──────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐ \n" +
                "          │                                                                                                                                                      │ \n" +
                "          │                                                                                                                                                      │ \n" +
                "          │                                 ___                                                                            ___                                   │ \n" +
                "          │                                ( _ )--------------------------------------------------------------------------( _ )                                  │ \n" +
                "          │                                |   |                                                                          |   | 				 │ \n" +
                "          │                                |   | 888b     d888 8888888 .d8888b.   .d8888b. 8888888 .d88888b.  888b    888 |   | 				 │ \n" +
                "          │                                |   | 8888b   d8888   888  d88P  Y88b d88P  Y88b  888  d88P\" \"Y88b 8888b   888 |   | 				 │ \n" +
                "          │                                |   | 88888b.d88888   888  Y88b.      Y88b.       888  888     888 88888b  888 |   | 				 │ \n" +
                "          │                                |   | 888Y88888P888   888   \"Y888b.    \"Y888b.    888  888     888 888Y88b 888 |   | 			         │ \n" +
                "          │                                |   | 888 Y888P 888   888      \"Y88b.     \"Y88b.  888  888     888 888 Y88b888 |   | 			         │ \n" +
                "          │                                |   | 888  Y8P  888   888        \"888       \"888  888  888     888 888  Y88888 |   | 				 │ \n" +
                "          │                                |   | 888   \"   888   888  Y88b  d88P Y88b  d88P  888  Y88b. .d88P 888   Y8888 |   | 				 │ \n" +
                "          │                                |   | 888       888 8888888 \"Y8888P\"   \"Y8888P\" 8888888 \"Y88888P\"  888    Y888 |   | 				 │ \n" +
                "          │                                |___|                                                                          |___| 			         │ \n" +
                "          │                                (___)--------------------------------------------------------------------------(___)		         	         │ \n" +
                "          │                                                                                                                                                      │ \n" +
                "          │                                                                                                                                                      │ \n" +
                "          │                                                                                                                                                      │ \n" +
                "          │                                                          Choose a mission to accomplish                                                              │ \n" +
                "          │                                                                                                                                                      │ \n" +
                "          │                                                                                                                                                      │ \n" +
                "          │                                                  Press A to Comply for Incomplete Grade (INC).                                                       │ \n" +
                "          │                                                  Press B to Change your Learners Management System Password (LMS).                                   │ \n" +
                "          │                                                  Press C to Drop from your program (DROP-OUT).                                                       │ \n" +
                "          │                                                  Press D to go back to menu.                                                                         │ \n" +
                "          │                                                  Press X to close the game.                                                                          │ \n" +
                "          │                                                                                                                                                      │ \n" +
                "          │                                                                                                                                                      │ \n" +
                "          │                                                                                                                                                      │ \n" +
                "          └──────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET);


        String instructions = ANSI_BLUE +
                "          ┌──────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐ \n" +
                "          │                                                                                                                                                      │ \n" +
                "          │                                                                                                                                                      │ \n" +
                "          │     _____                                                                                                                                  _____     │ \n" +
                "          │    ( ___ )--------------------------------------------------------------------------------------------------------------------------------( ___ )    │ \n" +
                "          │     |   |                                                                                                                                  |   |     │ \n" +
                "          │     |   | 8888888 888b    888  .d8888b. 88888888888 8888888b.  888     888  .d8888b. 88888888888 8888888 .d88888b.  888b    888  .d8888b.  |   |     │ \n" +
                "          │     |   |   888   8888b   888 d88P  Y88b    888     888   Y88b 888     888 d88P  Y88b    888       888  d88P\" \"Y88b 8888b   888 d88P  Y88b |   |     │ \n" +
                "          │     |   |   888   88888b  888 Y88b.         888     888    888 888     888 888    888    888       888  888     888 88888b  888 Y88b.      |   |     │ \n" +
                "          │     |   |   888   888Y88b 888  \"Y888b.      888     888   d88P 888     888 888           888       888  888     888 888Y88b 888  \"Y888b.   |   |     │ \n" +
                "          │     |   |   888   888 Y88b888     \"Y88b.    888     8888888P\"  888     888 888           888       888  888     888 888 Y88b888     \"Y88b. |   |     │ \n" +
                "          │     |   |   888   888  Y88888       \"888    888     888 T88b   888     888 888    888    888       888  888     888 888  Y88888       \"888 |   |     │ \n" +
                "          │     |   |   888   888   Y8888 Y88b  d88P    888     888  T88b  Y88b. .d88P Y88b  d88P    888       888  Y88b. .d88P 888   Y8888 Y88b  d88P |   |     │ \n" +
                "          │     |   | 8888888 888    Y888  \"Y8888P\"     888     888   T88b  \"Y88888P\"   \"Y8888P\"     888     8888888 \"Y88888P\"  888    Y888  \"Y8888P\"  |   |     │ \n" +
                "          │     |___|                                                                                                                                  |___|     │ \n" +
                "          │    (_____)--------------------------------------------------------------------------------------------------------------------------------(_____)    │ \n" +
                "          │                                                                                                                                                      │ \n" +
                "          │                                                                                                                                                      │ \n" +
                "          │                                                                                                                                                      │ \n" +
                "          │                                                           Welcome to MEET ME AT THE FACULTY!                                                         │ \n" +
                "          │                                                                                                                                                      │ \n" +
                "          │                                                                                                                                                      │ \n" +
                "          │               You must choose one of three missions. After selecting a mission, you will be randomly spawned in one of four locations:               │ \n" +
                "          │                                                           College of Arts and Sciences (CAS)                                                         │ \n" +
                "          │                                                 College of Business and Public Administration (CBPA)                                                 │ \n" +
                "          │                                                  College of Computing and Multimedia Studies (CCMS)                                                  │ \n" +
                "          │                                                             College of Engineering (COENG)                                                           │ \n" +
                "          │                                                                                                                                                      │ \n" +
                "          │                                                                                                                                                      │ \n" +
                "          │          Each location has its own route leading to the professor's location. Your stamina will decrease by 2% for every 5 meters traveled.          │ \n" +
                "          │      You will encounter three challenges along the way, depending on the chosen path. Completing each challenge will reduce your stamina by 10%.     │ \n" +
                "          │                 If you have an incomplete grade or wish to drop the program, you must complete the necessary requirements to win.                    │ \n" +
                "          │           The professor will not acknowledge you without the required documents, meaning you cannot win the game. And the game is over.              │ \n" +
                "          │                                                                                                                                                      │ \n" +
                "          │                                                                                                                                                      │ \n" +
                "          │                                                                                                                                                      │ \n" +
                "          │                                                           --- Press any key to continue ---                                                          │ \n" +
                "          │                                                                                                                                                      │ \n" +
                "          └──────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET;

        //QUEST REQUIREMENTS
        String questA =
                "                                      ___                                                                                 ___ \n" +
                        "                                     ( _ )-------------------------------------------------------------------------------( _ ) \n" +
                        "                                     |   |                                                                               |   | \n" +
                        "                                     |   |                                   QUEST REQUIREMENT                           |   | \n" +
                        "                                     |   |                                                                               |   | \n" +
                        "                                     |   |                      Before your professor grants your plea,                  |   | \n" +
                        "                                     |   |                       A Completion Form you must first see.                   |   | \n" +
                        "                                     |   |                         The Registrar holds what you need,                    |   | \n" +
                        "                                     |   |                        So hurry now, make haste with speed!                   |   | \n" +
                        "                                     |   |                                                                               |   | \n" +
                        "                                     (___)-------------------------------------------------------------------------------(___)";

        String questB =
                "                                      ___                                                                                 ___ \n" +
                        "                                     ( _ )-------------------------------------------------------------------------------( _ ) \n" +
                        "                                     |   |                                                                               |   | \n" +
                        "                                     |   |                                   QUEST REQUIREMENT                           |   | \n" +
                        "                                     |   |                                                                               |   | \n" +
                        "                                     |   |                            No detours, no time to stray,                      |   | \n" +
                        "                                     |   |                        Go find your professor without delay!                  |   | \n" +
                        "                                     |   |                        The answer you seek is close at hand,                  |   | \n" +
                        "                                     |   |                         Solve your troubles as you planned!                   |   | \n" +
                        "                                     |   |                                                                               |   | \n" +
                        "                                     (___)-------------------------------------------------------------------------------(___)";

        String questC =
                "                                      ___                                                                                 ___ \n" +
                        "                                     ( _ )-------------------------------------------------------------------------------( _ ) \n" +
                        "                                     |   |                                                                               |   | \n" +
                        "                                     |   |                                   QUEST REQUIREMENT                           |   | \n" +
                        "                                     |   |                                                                               |   | \n" +
                        "                                     |   |                            If you wish to leave this place,                   |   | \n" +
                        "                                     |   |                           A Dropping Form must set your pace.                 |   | \n" +
                        "                                     |   |                          The Registrar holds this paper true,                 |   | \n" +
                        "                                     |   |                         Retrieve it first, then see what's due!               |   | \n" +
                        "                                     |   |                                                                               |   | \n" +
                        "                                     (___)-------------------------------------------------------------------------------(___)";


        String invalid = ANSI_RED +
                "                                    ┌──────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐ \n" +
                "                                    │                                                                                                                  │ \n" +
                "                                    │                            I can't seem to recognize that, child. Please try again.                              │ \n" +
                "                                    │                                                                                                                  │ \n" +
                "                                    └──────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET;

        String exit = ANSI_RED +
                "          ┌────────────────────────────────────────────────┐ \n" +
                "          │                                                │ \n" +
                "          │                Exiting the game                │ \n" +
                "          │                    Goodbye!                    │ \n" +
                "          │                                                │ \n" +
                "          └────────────────────────────────────────────────┘" + ANSI_RESET;


        // QUEST CHOICE ACTION TO DISPLAY QUEST REQUIREMENTS
        String key1;
        String key3;
        clearScreen();
        for (String line : instructions.split("\n")) {
            System.out.println(ANSI_BLUE + line + ANSI_RESET);
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("Animation interrupted.");
            }
        }

        scanner.nextLine();
        clearScreen();
        for (String line : mission.split("\n")) {
            System.out.println(ANSI_YELLOW + line + ANSI_RESET);
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("Animation interrupted.");
            }
        }
        System.out.print(CYAN_BOLD +              "          I choose quest: " /*+ ANSI_RESET*/);

        while (true) {
            questChoice = scanner.next().toUpperCase().charAt(0);
            scanner.nextLine();

            if (questChoice == 'A') {
                clearScreen();
                for (String line : questA.split("\n")) {
                    System.out.println(ANSI_YELLOW + line + ANSI_RESET);
                    try {
                        Thread.sleep(200);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        System.out.println("Animation interrupted.");
                    }
                }
                System.out.println(CYAN_BOLD + "                                     Press Enter to continue..." + ANSI_RESET);
                scanner.nextLine();
                break;
            } else if (questChoice == 'B') {
                clearScreen();
                for (String line : questB.split("\n")) {
                    System.out.println(ANSI_YELLOW + line + ANSI_RESET);
                    try {
                        Thread.sleep(200);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        System.out.println("Animation interrupted.");
                    }
                }
                System.out.println(CYAN_BOLD + "                                     Press Enter to continue..." + ANSI_RESET);
                scanner.nextLine();
                break;
            } else if (questChoice == 'C') {
                clearScreen();
                for (String line : questC.split("\n")) {
                    System.out.println(ANSI_YELLOW + line + ANSI_RESET);
                    try {
                        Thread.sleep(200);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        System.out.println("Animation interrupted.");
                    }
                }
                System.out.println(CYAN_BOLD + "                                     Press Enter to continue..." + ANSI_RESET);
                scanner.nextLine();
                break;
            } else if (questChoice == 'D') {
                try {
                    main(new String[]{});
                } catch (IOException e) {
                    e.printStackTrace();
                }
            } else if (questChoice == 'X') {
                System.out.println(exit);
                System.exit(0);
            } else {
                System.out.println(invalid);
            }
        }

        //RESPAWN PLAYER TO RANDOM LOC EVERY GAME
        String[] possibleSpawnLocations = {"CAS", "CCMS", "CBPA", "COENG"};
        String currentLocation = possibleSpawnLocations[random.nextInt(possibleSpawnLocations.length)];

        //MAPS
        final String RESET = "\u001B[0m";
        final String BLUE = "\u001B[94m";
        final String LIGHTRED = "\u001B[91m";
        final String BRIGHTCYAN = "\u001B[96m";
        final String RED = "\u001B[31m";

        String locCCMS = 
                "          ┌──────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐\n" +
                "          │                                                                                                                                                      │\n" +
                "          │                                                                                                                                                      │\n" +
                "          │                              ██████████████████████████████████                  ████████████████████████████████████                                │\n" +
                "          │        ╔═════════════════════██████████████████████████████████══════════════════███████████████COENG████████████████══════════════════════╗         │\n" +
                "          │        ║                     ████████████CAFETERIA█████████████                  ████████████████████████████████████                      ║         │\n" +
                "          │        ║                     ██████████████████████████████████                  ██████████                 █████████                      ║         │\n" +
                "          │        ║     ╔═══════════════██████████████████████████████████══════════════════██████████                 █████████════════════════╗     ║         │\n" +
                "          │        ║     ║               ██████████████████████████████████                  ██████████                 █████████                ║     ║         │\n" +
                "          │        ║     ║                 ║     ║     ║     ║     ║     ║                                               ║     ║                 ║     ║         │\n" +
                "          │        ║     ║                 ║     ║     ║     ║     ║     ║                                               ║     ║                 ║     ║         │\n" +
                "          │        ║     ║                 ║     ║     ║     ║     ║     ║                                               ║     ║                 ║     ║         │\n" +
                "          │    ███████████████             ║     ║     ║     ║     ║     ║                                               ║     ║                 ║     ║         │\n" +
                "          │    ███████████████═════════════╝     ╚═════╝     ╚═════║     ║═════════════════════════════════════╗         ║     ║             ███████████████     │\n" +
                "          │    ███████████████                                     ║     ║                                     ║         ║     ║             ███████████████     │\n" +
                "          │    ███████████████                                     ║     ║                                     ║         ║     ║             ███████████████     │\n" +
                "          │    █████CCMS██████═════════════╗     ╔═════╗     ╔════████████████████████═══════════════════╗     ║         ║     ║             ███████████████     │\n" +
                "          │    ███████████████             ║     ║     ║     ║    ████████████████████                   ║     ║         ║     ║             ███████████████     │\n" +
                "          │    ██████---██████             ║     ║     ║     ║    ████████████████████═══════════════════════════════════════════════════════███████████████     │\n" +
                "          │    █████-▓▓▓-█████             ║     ║     ║     ║    ████STUDENT PARK████                                                       ██████CBPA█████     │\n" +
                "          │    ██████---██████             ║     ║     ║     ║    ████████████████████                                                       ███████████████     │\n" +
                "          │    ███████|███████             ║     ║     ║     ║    ████████████████████═══════════════════════════════════════════════════════███████████████     │\n" +
                "          │    ███████████████             ║     ║     ║     ║    ████████████████████                   ║     ║         ║     ║             ███████████████     │\n" +
                "          │    ███████████████════════════════════════════════════████████████████████═══════════════════════════════════════════════════════███████████████     │\n" +
                "          │    ███████████████                                                                                                               ███████████████     │\n" +
                "          │    ███████████████                                                                                                               ███████████████     │\n" +
                "          │    ███████████████═══════════════════════════════════════════════════════════════════════════════════════════════════════════════███████████████     │\n" +
                "          │    ███████████████             ║     ║     ║     ║                                           ║     ║         ║     ║             ███████████████     │\n" +
                "          │        ║     ║                 ║     ║     ║     ╚════════════════════════════════════╗      ║     ║         ║     ║                 ║     ║         │\n" +
                "          │        ║     ║                 ║     ║     ║                                          ║      ║     ║         ║     ║                 ║     ║         │\n" +
                "          │        ║     ║                 ║     ║     ║                                          ║      ║     ║         ║     ║                 ║     ║         │\n" +
                "          │        ║     ║                 ║     ║     ╚════════════════════════════════════╗     ║      ║     ║         ║     ║                 ║     ║         │\n" +
                "          │        ║     ║                 ║     ║                                          ║     ║      ║     ║         ║     ║                 ║     ║         │\n" +
                "          │        ║     ║              ██████████████████████                             ███████████████████████████████████████               ║     ║         │\n" +
                "          │        ║     ╚══════════════██████████████████████═════════════════════════════███████████████████████████████████████═══════════════╝     ║         │\n" +
                "          │        ║                    █████████CAS██████████                             ███████████████REGISTRAR███████████████                     ║         │\n" +
                "          │        ║                    ██████████████████████                             ███████████████████████████████████████                     ║         │\n" +
                "          │        ╚════════════════════██████████████████████═════════════════════════════███████████████████████████████████████═════════════════════╝         │\n" +
                "          │                             ██████████████████████                             ███████████████████████████████████████                               │\n" +
                "          │                                                                                                                                                      │\n" +
                "          │                                                                                                                                                      │\n" +
                "          └──────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘"+ RESET;
        locCCMS = applyColor(locCCMS, BLUE, LIGHTRED, BRIGHTCYAN, RED);

        String locCAS =
                "          ┌──────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐\n" +
                "          │                                                                                                                                                      │\n" +
                "          │                                                                                                                                                      │\n" +
                "          │                              ██████████████████████████████████                  ████████████████████████████████████                                │\n" +
                "          │        ╔═════════════════════██████████████████████████████████══════════════════███████████████COENG████████████████══════════════════════╗         │\n" +
                "          │        ║                     ████████████CAFETERIA█████████████                  ████████████████████████████████████                      ║         │\n" +
                "          │        ║                     ██████████████████████████████████                  ██████████                 █████████                      ║         │\n" +
                "          │        ║     ╔═══════════════██████████████████████████████████══════════════════██████████                 █████████════════════════╗     ║         │\n" +
                "          │        ║     ║               ██████████████████████████████████                  ██████████                 █████████                ║     ║         │\n" +
                "          │        ║     ║                 ║     ║     ║     ║     ║     ║                                               ║     ║                 ║     ║         │\n" +
                "          │        ║     ║                 ║     ║     ║     ║     ║     ║                                               ║     ║                 ║     ║         │\n" +
                "          │        ║     ║                 ║     ║     ║     ║     ║     ║                                               ║     ║                 ║     ║         │\n" +
                "          │    ███████████████             ║     ║     ║     ║     ║     ║                                               ║     ║                 ║     ║         │\n" +
                "          │    ███████████████═════════════╝     ╚═════╝     ╚═════║     ║═════════════════════════════════════╗         ║     ║             ███████████████     │\n" +
                "          │    ███████████████                                     ║     ║                                     ║         ║     ║             ███████████████     │\n" +
                "          │    ███████████████                                     ║     ║                                     ║         ║     ║             ███████████████     │\n" +
                "          │    ███████████████═════════════╗     ╔═════╗     ╔════████████████████████═══════════════════╗     ║         ║     ║             ███████████████     │\n" +
                "          │    ███████████████             ║     ║     ║     ║    ████████████████████                   ║     ║         ║     ║             ███████████████     │\n" +
                "          │    ███████████████             ║     ║     ║     ║    ████████████████████═══════════════════════════════════════════════════════███████████████     │\n" +
                "          │    █████CCMS██████             ║     ║     ║     ║    ████STUDENT PARK████                                                       ██████CBPA█████     │\n" +
                "          │    ███████████████             ║     ║     ║     ║    ████████████████████                                                       ███████████████     │\n" +
                "          │    ███████████████             ║     ║     ║     ║    ████████████████████═══════════════════════════════════════════════════════███████████████     │\n" +
                "          │    ███████████████             ║     ║     ║     ║    ████████████████████                   ║     ║         ║     ║             ███████████████     │\n" +
                "          │    ███████████████════════════════════════════════════████████████████████═══════════════════════════════════════════════════════███████████████     │\n" +
                "          │    ███████████████                                                                                                               ███████████████     │\n" +
                "          │    ███████████████                                                                                                               ███████████████     │\n" +
                "          │    ███████████████═══════════════════════════════════════════════════════════════════════════════════════════════════════════════███████████████     │\n" +
                "          │    ███████████████             ║     ║     ║     ║                                           ║     ║         ║     ║             ███████████████     │\n" +
                "          │        ║     ║                 ║     ║     ║     ╚════════════════════════════════════╗      ║     ║         ║     ║                 ║     ║         │\n" +
                "          │        ║     ║                 ║     ║     ║                                          ║      ║     ║         ║     ║                 ║     ║         │\n" +
                "          │        ║     ║                 ║     ║     ║                                          ║      ║     ║         ║     ║                 ║     ║         │\n" +
                "          │        ║     ║                 ║     ║     ╚════════════════════════════════════╗     ║      ║     ║         ║     ║                 ║     ║         │\n" +
                "          │        ║     ║                 ║     ║                                          ║     ║      ║     ║         ║     ║                 ║     ║         │\n" +
                "          │        ║     ║              ██████████████████████                             ███████████████████████████████████████               ║     ║         │\n" +
                "          │        ║     ╚══════════════████████---███████████═════════════════════════════███████████████████████████████████████═══════════════╝     ║         │\n" +
                "          │        ║                    ███████-▓▓▓-██████████                             ███████████████REGISTRAR███████████████                     ║         │\n" +
                "          │        ║                    ████████---███████████                             ███████████████████████████████████████                     ║         │\n" +
                "          │        ╚════════════════════█████████|█████CAS████═════════════════════════════███████████████████████████████████████═════════════════════╝         │\n" +
                "          │                             ██████████████████████                             ███████████████████████████████████████                               │\n" +
                "          │                                                                                                                                                      │\n" +
                "          │                                                                                                                                                      │\n" +
                "          └──────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘"+ RESET;
        locCAS = applyColor(locCAS, BLUE, LIGHTRED, BRIGHTCYAN, RED);

        String locREG =
                "          ┌──────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐\n" +
                "          │                                                                                                                                                      │\n" +
                "          │                                                                                                                                                      │\n" +
                "          │                              ██████████████████████████████████                  ████████████████████████████████████                                │\n" +
                "          │        ╔═════════════════════██████████████████████████████████══════════════════███████████████COENG████████████████══════════════════════╗         │\n" +
                "          │        ║                     ████████████CAFETERIA█████████████                  ████████████████████████████████████                      ║         │\n" +
                "          │        ║                     ██████████████████████████████████                  ██████████                 █████████                      ║         │\n" +
                "          │        ║     ╔═══════════════██████████████████████████████████══════════════════██████████                 █████████════════════════╗     ║         │\n" +
                "          │        ║     ║               ██████████████████████████████████                  ██████████                 █████████                ║     ║         │\n" +
                "          │        ║     ║                 ║     ║     ║     ║     ║     ║                                               ║     ║                 ║     ║         │\n" +
                "          │        ║     ║                 ║     ║     ║     ║     ║     ║                                               ║     ║                 ║     ║         │\n" +
                "          │        ║     ║                 ║     ║     ║     ║     ║     ║                                               ║     ║                 ║     ║         │\n" +
                "          │    ███████████████             ║     ║     ║     ║     ║     ║                                               ║     ║                 ║     ║         │\n" +
                "          │    ███████████████═════════════╝     ╚═════╝     ╚═════║     ║═════════════════════════════════════╗         ║     ║             ███████████████     │\n" +
                "          │    ███████████████                                     ║     ║                                     ║         ║     ║             ███████████████     │\n" +
                "          │    ███████████████                                     ║     ║                                     ║         ║     ║             ███████████████     │\n" +
                "          │    ███████████████═════════════╗     ╔═════╗     ╔════████████████████████═══════════════════╗     ║         ║     ║             ███████████████     │\n" +
                "          │    ███████████████             ║     ║     ║     ║    ████████████████████                   ║     ║         ║     ║             ███████████████     │\n" +
                "          │    ███████████████             ║     ║     ║     ║    ████████████████████═══════════════════════════════════════════════════════███████████████     │\n" +
                "          │    █████CCMS██████             ║     ║     ║     ║    ████STUDENT PARK████                                                       ██████CBPA█████     │\n" +
                "          │    ███████████████             ║     ║     ║     ║    ████████████████████                                                       ███████████████     │\n" +
                "          │    ███████████████             ║     ║     ║     ║    ████████████████████═══════════════════════════════════════════════════════███████████████     │\n" +
                "          │    ███████████████             ║     ║     ║     ║    ████████████████████                   ║     ║         ║     ║             ███████████████     │\n" +
                "          │    ███████████████════════════════════════════════════████████████████████═══════════════════════════════════════════════════════███████████████     │\n" +
                "          │    ███████████████                                                                                                               ███████████████     │\n" +
                "          │    ███████████████                                                                                                               ███████████████     │\n" +
                "          │    ███████████████═══════════════════════════════════════════════════════════════════════════════════════════════════════════════███████████████     │\n" +
                "          │    ███████████████             ║     ║     ║     ║                                           ║     ║         ║     ║             ███████████████     │\n" +
                "          │        ║     ║                 ║     ║     ║     ╚════════════════════════════════════╗      ║     ║         ║     ║                 ║     ║         │\n" +
                "          │        ║     ║                 ║     ║     ║                                          ║      ║     ║         ║     ║                 ║     ║         │\n" +
                "          │        ║     ║                 ║     ║     ║                                          ║      ║     ║         ║     ║                 ║     ║         │\n" +
                "          │        ║     ║                 ║     ║     ╚════════════════════════════════════╗     ║      ║     ║         ║     ║                 ║     ║         │\n" +
                "          │        ║     ║                 ║     ║                                          ║     ║      ║     ║         ║     ║                 ║     ║         │\n" +
                "          │        ║     ║              ██████████████████████                             ███████████████████████████████████████               ║     ║         │\n" +
                "          │        ║     ╚══════════════██████████████████████═════════════════════════════████████████████---████████████████████═══════════════╝     ║         │\n" +
                "          │        ║                    █████████CAS██████████                             ███████████████-▓▓▓-███████████████████                     ║         │\n" +
                "          │        ║                    ██████████████████████                             ████████████████---████████████████████                     ║         │\n" +
                "          │        ╚════════════════════██████████████████████═════════════════════════════█████████████████|█████REGISTRAR███████═════════════════════╝         │\n" +
                "          │                             ██████████████████████                             ███████████████████████████████████████                               │\n" +
                "          │                                                                                                                                                      │\n" +
                "          │                                                                                                                                                      │\n" +
                "          └──────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘"+ RESET;
        locREG = applyColor(locREG, BLUE, LIGHTRED, BRIGHTCYAN, RED);


        String locCBPA =
                "          ┌──────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐\n" +
                "          │                                                                                                                                                      │\n" +
                "          │                                                                                                                                                      │\n" +
                "          │                              ██████████████████████████████████                  ████████████████████████████████████                                │\n" +
                "          │        ╔═════════════════════██████████████████████████████████══════════════════███████████████COENG████████████████══════════════════════╗         │\n" +
                "          │        ║                     ████████████CAFETERIA█████████████                  ████████████████████████████████████                      ║         │\n" +
                "          │        ║                     ██████████████████████████████████                  ██████████                 █████████                      ║         │\n" +
                "          │        ║     ╔═══════════════██████████████████████████████████══════════════════██████████                 █████████════════════════╗     ║         │\n" +
                "          │        ║     ║               ██████████████████████████████████                  ██████████                 █████████                ║     ║         │\n" +
                "          │        ║     ║                 ║     ║     ║     ║     ║     ║                                               ║     ║                 ║     ║         │\n" +
                "          │        ║     ║                 ║     ║     ║     ║     ║     ║                                               ║     ║                 ║     ║         │\n" +
                "          │        ║     ║                 ║     ║     ║     ║     ║     ║                                               ║     ║                 ║     ║         │\n" +
                "          │    ███████████████             ║     ║     ║     ║     ║     ║                                               ║     ║                 ║     ║         │\n" +
                "          │    ███████████████═════════════╝     ╚═════╝     ╚═════║     ║═════════════════════════════════════╗         ║     ║             ███████████████     │\n" +
                "          │    ███████████████                                     ║     ║                                     ║         ║     ║             ███████████████     │\n" +
                "          │    ███████████████                                     ║     ║                                     ║         ║     ║             ███████████████     │\n" +
                "          │    ███████████████═════════════╗     ╔═════╗     ╔════████████████████████═══════════════════╗     ║         ║     ║             ███████████████     │\n" +
                "          │    ███████████████             ║     ║     ║     ║    ████████████████████                   ║     ║         ║     ║             █████CBPA██████     │\n" +
                "          │    ███████████████             ║     ║     ║     ║    ████████████████████═══════════════════════════════════════════════════════███████████████     │\n" +
                "          │    █████CCMS██████             ║     ║     ║     ║    ████STUDENT PARK████                                                       ██████---██████     │\n" +
                "          │    ███████████████             ║     ║     ║     ║    ████████████████████                                                       █████-▓▓▓-█████     │\n" +
                "          │    ███████████████             ║     ║     ║     ║    ████████████████████═══════════════════════════════════════════════════════██████---██████     │\n" +
                "          │    ███████████████             ║     ║     ║     ║    ████████████████████                   ║     ║         ║     ║             ███████|███████     │\n" +
                "          │    ███████████████════════════════════════════════════████████████████████═══════════════════════════════════════════════════════███████████████     │\n" +
                "          │    ███████████████                                                                                                               ███████████████     │\n" +
                "          │    ███████████████                                                                                                               ███████████████     │\n" +
                "          │    ███████████████═══════════════════════════════════════════════════════════════════════════════════════════════════════════════███████████████     │\n" +
                "          │    ███████████████             ║     ║     ║     ║                                           ║     ║         ║     ║             ███████████████     │\n" +
                "          │        ║     ║                 ║     ║     ║     ╚════════════════════════════════════╗      ║     ║         ║     ║                 ║     ║         │\n" +
                "          │        ║     ║                 ║     ║     ║                                          ║      ║     ║         ║     ║                 ║     ║         │\n" +
                "          │        ║     ║                 ║     ║     ║                                          ║      ║     ║         ║     ║                 ║     ║         │\n" +
                "          │        ║     ║                 ║     ║     ╚════════════════════════════════════╗     ║      ║     ║         ║     ║                 ║     ║         │\n" +
                "          │        ║     ║                 ║     ║                                          ║     ║      ║     ║         ║     ║                 ║     ║         │\n" +
                "          │        ║     ║              ██████████████████████                             ███████████████████████████████████████               ║     ║         │\n" +
                "          │        ║     ╚══════════════██████████████████████═════════════════════════════███████████████████████████████████████═══════════════╝     ║         │\n" +
                "          │        ║                    █████████CAS██████████                             ███████████████REGISTRAR███████████████                     ║         │\n" +
                "          │        ║                    ██████████████████████                             ███████████████████████████████████████                     ║         │\n" +
                "          │        ╚════════════════════██████████████████████═════════════════════════════███████████████████████████████████████═════════════════════╝         │\n" +
                "          │                             ██████████████████████                             ███████████████████████████████████████                               │\n" +
                "          │                                                                                                                                                      │\n" +
                "          │                                                                                                                                                      │\n" +
                "          └──────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘"+ RESET;
        locCBPA = applyColor(locCBPA, BLUE, LIGHTRED, BRIGHTCYAN, RED);


        String locCOENG = 
                "          ┌──────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐\n" +
                "          │                                                                                                                                                      │\n" +
                "          │                                                                                                                                                      │\n" +
                "          │                              ██████████████████████████████████                  ████████████████████████████████████                                │\n" +
                "          │        ╔═════════════════════██████████████████████████████████══════════════════███---█████████COENG████████████████══════════════════════╗         │\n" +
                "          │        ║                     ████████████CAFETERIA█████████████                  ██-▓▓▓-█████████████████████████████                      ║         │\n" +
                "          │        ║                     ██████████████████████████████████                  ███---████                 █████████                      ║         │\n" +
                "          │        ║     ╔═══════════════██████████████████████████████████══════════════════████|█████                 █████████════════════════╗     ║         │\n" +
                "          │        ║     ║               ██████████████████████████████████                  ██████████                 █████████                ║     ║         │\n" +
                "          │        ║     ║                 ║     ║     ║     ║     ║     ║                                               ║     ║                 ║     ║         │\n" +
                "          │        ║     ║                 ║     ║     ║     ║     ║     ║                                               ║     ║                 ║     ║         │\n" +
                "          │        ║     ║                 ║     ║     ║     ║     ║     ║                                               ║     ║                 ║     ║         │\n" +
                "          │    ███████████████             ║     ║     ║     ║     ║     ║                                               ║     ║                 ║     ║         │\n" +
                "          │    ███████████████═════════════╝     ╚═════╝     ╚═════║     ║═════════════════════════════════════╗         ║     ║             ███████████████     │\n" +
                "          │    ███████████████                                     ║     ║                                     ║         ║     ║             ███████████████     │\n" +
                "          │    ███████████████                                     ║     ║                                     ║         ║     ║             ███████████████     │\n" +
                "          │    ███████████████═════════════╗     ╔═════╗     ╔════████████████████████═══════════════════╗     ║         ║     ║             ███████████████     │\n" +
                "          │    ███████████████             ║     ║     ║     ║    ████████████████████                   ║     ║         ║     ║             ███████████████     │\n" +
                "          │    ███████████████             ║     ║     ║     ║    ████████████████████═══════════════════════════════════════════════════════███████████████     │\n" +
                "          │    █████CCMS██████             ║     ║     ║     ║    ████STUDENT PARK████                                                       ██████CBPA█████     │\n" +
                "          │    ███████████████             ║     ║     ║     ║    ████████████████████                                                       ███████████████     │\n" +
                "          │    ███████████████             ║     ║     ║     ║    ████████████████████═══════════════════════════════════════════════════════███████████████     │\n" +
                "          │    ███████████████             ║     ║     ║     ║    ████████████████████                   ║     ║         ║     ║             ███████████████     │\n" +
                "          │    ███████████████════════════════════════════════════████████████████████═══════════════════════════════════════════════════════███████████████     │\n" +
                "          │    ███████████████                                                                                                               ███████████████     │\n" +
                "          │    ███████████████                                                                                                               ███████████████     │\n" +
                "          │    ███████████████═══════════════════════════════════════════════════════════════════════════════════════════════════════════════███████████████     │\n" +
                "          │    ███████████████             ║     ║     ║     ║                                           ║     ║         ║     ║             ███████████████     │\n" +
                "          │        ║     ║                 ║     ║     ║     ╚════════════════════════════════════╗      ║     ║         ║     ║                 ║     ║         │\n" +
                "          │        ║     ║                 ║     ║     ║                                          ║      ║     ║         ║     ║                 ║     ║         │\n" +
                "          │        ║     ║                 ║     ║     ║                                          ║      ║     ║         ║     ║                 ║     ║         │\n" +
                "          │        ║     ║                 ║     ║     ╚════════════════════════════════════╗     ║      ║     ║         ║     ║                 ║     ║         │\n" +
                "          │        ║     ║                 ║     ║                                          ║     ║      ║     ║         ║     ║                 ║     ║         │\n" +
                "          │        ║     ║              ██████████████████████                             ███████████████████████████████████████               ║     ║         │\n" +
                "          │        ║     ╚══════════════██████████████████████═════════════════════════════███████████████████████████████████████═══════════════╝     ║         │\n" +
                "          │        ║                    █████████CAS██████████                             ███████████████REGISTRAR███████████████                     ║         │\n" +
                "          │        ║                    ██████████████████████                             ███████████████████████████████████████                     ║         │\n" +
                "          │        ╚════════════════════██████████████████████═════════════════════════════███████████████████████████████████████═════════════════════╝         │\n" +
                "          │                             ██████████████████████                             ███████████████████████████████████████                               │\n" +
                "          │                                                                                                                                                      │\n" +
                "          │                                                                                                                                                      │\n" +
                "          └──────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘"+ RESET;
        locCOENG = applyColor(locCOENG, BLUE, LIGHTRED, BRIGHTCYAN, RED);


        String locCAFE = 
                "          ┌──────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐\n" +
                "          │                                                                                                                                                      │\n" +
                "          │                                                                                                                                                      │\n" +
                "          │                              ██████████████████████████████████                  ████████████████████████████████████                                │\n" +
                "          │        ╔═════════════════════███████████████---████████████████══════════════════███████████████COENG████████████████══════════════════════╗         │\n" +
                "          │        ║                     ██████████████-▓▓▓-███████████████                  ████████████████████████████████████                      ║         │\n" +
                "          │        ║                     ███████████████---████████████████                  ██████████                 █████████                      ║         │\n" +
                "          │        ║     ╔═══════════════████████████████|███CAFETERIA█████══════════════════██████████                 █████████════════════════╗     ║         │\n" +
                "          │        ║     ║               ██████████████████████████████████                  ██████████                 █████████                ║     ║         │\n" +
                "          │        ║     ║                 ║     ║     ║     ║     ║     ║                                               ║     ║                 ║     ║         │\n" +
                "          │        ║     ║                 ║     ║     ║     ║     ║     ║                                               ║     ║                 ║     ║         │\n" +
                "          │        ║     ║                 ║     ║     ║     ║     ║     ║                                               ║     ║                 ║     ║         │\n" +
                "          │    ███████████████             ║     ║     ║     ║     ║     ║                                               ║     ║                 ║     ║         │\n" +
                "          │    ███████████████═════════════╝     ╚═════╝     ╚═════║     ║═════════════════════════════════════╗         ║     ║             ███████████████     │\n" +
                "          │    ███████████████                                     ║     ║                                     ║         ║     ║             ███████████████     │\n" +
                "          │    ███████████████                                     ║     ║                                     ║         ║     ║             ███████████████     │\n" +
                "          │    ███████████████═════════════╗     ╔═════╗     ╔════████████████████████═══════════════════╗     ║         ║     ║             ███████████████     │\n" +
                "          │    ███████████████             ║     ║     ║     ║    ████████████████████                   ║     ║         ║     ║             ███████████████     │\n" +
                "          │    ███████████████             ║     ║     ║     ║    ████████████████████═══════════════════════════════════════════════════════███████████████     │\n" +
                "          │    █████CCMS██████             ║     ║     ║     ║    ████STUDENT PARK████                                                       ██████CBPA█████     │\n" +
                "          │    ███████████████             ║     ║     ║     ║    ████████████████████                                                       ███████████████     │\n" +
                "          │    ███████████████             ║     ║     ║     ║    ████████████████████═══════════════════════════════════════════════════════███████████████     │\n" +
                "          │    ███████████████             ║     ║     ║     ║    ████████████████████                   ║     ║         ║     ║             ███████████████     │\n" +
                "          │    ███████████████════════════════════════════════════████████████████████═══════════════════════════════════════════════════════███████████████     │\n" +
                "          │    ███████████████                                                                                                               ███████████████     │\n" +
                "          │    ███████████████                                                                                                               ███████████████     │\n" +
                "          │    ███████████████═══════════════════════════════════════════════════════════════════════════════════════════════════════════════███████████████     │\n" +
                "          │    ███████████████             ║     ║     ║     ║                                           ║     ║         ║     ║             ███████████████     │\n" +
                "          │        ║     ║                 ║     ║     ║     ╚════════════════════════════════════╗      ║     ║         ║     ║                 ║     ║         │\n" +
                "          │        ║     ║                 ║     ║     ║                                          ║      ║     ║         ║     ║                 ║     ║         │\n" +
                "          │        ║     ║                 ║     ║     ║                                          ║      ║     ║         ║     ║                 ║     ║         │\n" +
                "          │        ║     ║                 ║     ║     ╚════════════════════════════════════╗     ║      ║     ║         ║     ║                 ║     ║         │\n" +
                "          │        ║     ║                 ║     ║                                          ║     ║      ║     ║         ║     ║                 ║     ║         │\n" +
                "          │        ║     ║              ██████████████████████                             ███████████████████████████████████████               ║     ║         │\n" +
                "          │        ║     ╚══════════════██████████████████████═════════════════════════════███████████████████████████████████████═══════════════╝     ║         │\n" +
                "          │        ║                    █████████CAS██████████                             ███████████████REGISTRAR███████████████                     ║         │\n" +
                "          │        ║                    ██████████████████████                             ███████████████████████████████████████                     ║         │\n" +
                "          │        ╚════════════════════██████████████████████═════════════════════════════███████████████████████████████████████═════════════════════╝         │\n" +
                "          │                             ██████████████████████                             ███████████████████████████████████████                               │\n" +
                "          │                                                                                                                                                      │\n" +
                "          │                                                                                                                                                      │\n" +
                "          └──────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" + RESET;
        locCAFE = applyColor(locCAFE, BLUE, LIGHTRED, BRIGHTCYAN, RED);
      
        clearScreen();
        //MAP EVERY CURRENT LOCATION
        if(currentLocation.equals("CCMS")) {
            System.out.println(locCCMS);
        }else if(currentLocation.equals("COENG")) {
            System.out.println(locCOENG);
        }else if(currentLocation.equals("CBPA")) {
            System.out.println(locCBPA);
        }else if(currentLocation.equals("CAS")) {
            System.out.println(locCAS);
        }

        //RESPAWN LOC DISPLAY
        int locationWidth = 10; // Adjust this width as needed
        String formattedLocation = String.format("%-" + (locationWidth - 2) + "s", currentLocation); // Subtract 2 for padding

        System.out.println("    ");
        System.out.println(ANSI_BLUE +
                "                         ┌──────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐\n" +
                "                         │                                                                                                                      │\n" +
                "                         │                                             You have spawned at: " + formattedLocation + "                                            │\n" +
                "                         │                                                                                                                      │\n" +
                "                         └──────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" +
                ANSI_RESET);




        currentStamina = getChallenge(currentLocation, currentStamina, questChoice);

        //EQUIVALENT LOC OF PROF FROM SPEC RESPAWN LOC OF PLAYER
        professorLocation = switch (currentLocation) {
            case "CCMS" -> "COENG";
            case "COENG" -> "CAS";
            case "CBPA" -> "CCMS";
            case "CAS" -> "CBPA";
            default -> professorLocation;
        };

        String[] routeDescriptions = new String[3]; // 3 ROUTES AVAILABLE PER LOCATION
        int[] routeDistances = new int[3]; // MAXIMUM 3 ROUTES

        //ROUTE DESCRIPTION (->) AND DISTANCES
        int routeCount = 0;
        switch (currentLocation) {
            case "CCMS":
                routeDescriptions[routeCount] = "CCMS → CAS → REG";
                routeDistances[routeCount] = distances[getLocationIndex("CCMS") * SIZE + getLocationIndex("CAS")] + distances[getLocationIndex("CAS") * SIZE + getLocationIndex("REG")];
                routeCount++;
                routeDescriptions[routeCount] = "CCMS → CBPA → REG";
                routeDistances[routeCount] = distances[getLocationIndex("CCMS") * SIZE + getLocationIndex("CBPA")] + distances[getLocationIndex("CBPA") * SIZE + getLocationIndex("REG")];
                routeCount++;
                routeDescriptions[routeCount] = "CCMS → CAFE → CAS";
                routeDistances[routeCount] = distances[getLocationIndex("CCMS") * SIZE + getLocationIndex("CAFE")] + distances[getLocationIndex("CAFE") * SIZE + getLocationIndex("CAS")];
                routeCount++;
                break;
            case "COENG":
                routeDescriptions[routeCount] = "COENG → REG → CBPA";
                routeDistances[routeCount] = distances[getLocationIndex("COENG") * SIZE + getLocationIndex("REG")] + distances[getLocationIndex("REG") * SIZE + getLocationIndex("CBPA")];
                routeCount++;
                routeDescriptions[routeCount] = "COENG → CBPA → REG";
                routeDistances[routeCount] = distances[getLocationIndex("COENG") * SIZE + getLocationIndex("CBPA")] + distances[getLocationIndex("CBPA") * SIZE + getLocationIndex("REG")];
                routeCount++;
                routeDescriptions[routeCount] = "COENG → REG → CCMS";
                routeDistances[routeCount] = distances[getLocationIndex("COENG") * SIZE + getLocationIndex("REG")] + distances[getLocationIndex("REG") * SIZE + getLocationIndex("CCMS")];
                routeCount++;
                break;
            case "CBPA":
                routeDescriptions[routeCount] = "CBPA → REG → COENG";
                routeDistances[routeCount] = distances[getLocationIndex("CBPA") * SIZE + getLocationIndex("REG")] + distances[getLocationIndex("REG") * SIZE + getLocationIndex("COENG")];
                routeCount++;
                routeDescriptions[routeCount] = "CBPA → CAFE";
                routeDistances[routeCount] = distances[getLocationIndex("CBPA") * SIZE + getLocationIndex("CAFE")];
                routeCount++;
                routeDescriptions[routeCount] = "CBPA → CAS";
                routeDistances[routeCount] = distances[getLocationIndex("CBPA") * SIZE + getLocationIndex("CAS")];
                routeCount++;
                break;
            case "CAS":
                routeDescriptions[routeCount] = "CAS → REG → COENG";
                routeDistances[routeCount] = distances[getLocationIndex("CAS") * SIZE + getLocationIndex("REG")] + distances[getLocationIndex("REG") * SIZE + getLocationIndex("COENG")];
                routeCount++;
                routeDescriptions[routeCount] = "CAS → CAFE → REG";
                routeDistances[routeCount] = distances[getLocationIndex("CAS") * SIZE + getLocationIndex("CAFE")] + distances[getLocationIndex("CAFE") * SIZE + getLocationIndex("REG")];
                routeCount++;
                routeDescriptions[routeCount] = "CAS → CCMS → CAFE";
                routeDistances[routeCount] = distances[getLocationIndex("CAS") * SIZE + getLocationIndex("CCMS")] + distances[getLocationIndex("CCMS") * SIZE + getLocationIndex("CAFE")];
                routeCount++;
                break;
            case "REG":
                routeDescriptions[routeCount] = "REG → COENG → CBPA";
                routeDistances[routeCount] = distances[getLocationIndex("REG") * SIZE + getLocationIndex("COENG")] + distances[getLocationIndex("COENG") * SIZE + getLocationIndex("CBPA")];
                routeCount++;
                routeDescriptions[routeCount] = "REG → CAFE → CAS";
                routeDistances[routeCount] = distances[getLocationIndex("REG") * SIZE + getLocationIndex("CAFE")] + distances[getLocationIndex("CAFE") * SIZE + getLocationIndex("CAS")];
                routeCount++;
                routeDescriptions[routeCount] = "REG → CBPA → CAFE";
                routeDistances[routeCount] = distances[getLocationIndex("REG") * SIZE + getLocationIndex("CBPA")] + distances[getLocationIndex("CBPA") * SIZE + getLocationIndex("CAFE")];
                routeCount++;
                break;
            case "CAFE":
                routeDescriptions[routeCount] = "CAFE → CAS → REG";
                routeDistances[routeCount] = distances[getLocationIndex("CAFE") * SIZE + getLocationIndex("CAS")] + distances[getLocationIndex("CAS") * SIZE + getLocationIndex("REG")];
                routeCount++;
                routeDescriptions[routeCount] = "CAFE → REG → CBPA";
                routeDistances[routeCount] = distances[getLocationIndex("CAFE") * SIZE + getLocationIndex("REG")] + distances[getLocationIndex("REG") * SIZE + getLocationIndex("CBPA")];
                routeCount++;
                routeDescriptions[routeCount] = "CAFE → CAS → CCMS";
                routeDistances[routeCount] = distances[getLocationIndex("CAFE") * SIZE + getLocationIndex("CAS")] + distances[getLocationIndex("CAS") * SIZE + getLocationIndex("CCMS")];
                routeCount++;
                break;
        }
        // CHECK IF PLAYER IS AT REG LOCATION TO CALL OUT REQUIREMENTS

        if (currentLocation.equals("REG")) {
            if (!pqaChallengeDone) {
                // Call the PQA challenge first
                currentStamina = getChallenge(currentLocation, currentStamina, questChoice); // Assuming this is the correct method to call for the challenge
            }

            // If the challenge is done, proceed to Registrar
            if (pqaChallengeDone) {
                registrar(currentLocation, pqaChallengeDone, questChoice);
            }
        }
        //DISPLAY OF CURRENT LOCATION, STAMINA, AND AVAILABLE ROUTES
        while (true) {
            // System.out.println("───────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────");
            System.out.println(ANSI_BLUE + "                                                  Current Location: " + currentLocation + ANSI_RESET);
            System.out.println(ANSI_GREEN + "                                                  Stamina: " + currentStamina + "%" + ANSI_RESET);
            System.out.println("   ");
            System.out.println(ANSI_MAGENTA + "                                                  Available Routes:");
            System.out.println("                                                 ──────────────────────────────────────────────────────────────────────────");

            //DISPLAY OF ROUTE DESCRIPTION (->) , DISTANCES, AND TIME
            switch (currentLocation) {
                case "CCMS":
                    System.out.printf("                                                             A. CCMS -> CAS -> REG (%dm)        | Time: %.2f hours                      \n", distances[getLocationIndex("CCMS") * SIZE + getLocationIndex("CAS")] + distances[getLocationIndex("CAS") * SIZE + getLocationIndex("REG")],
                            (distances[getLocationIndex("CCMS") * SIZE + getLocationIndex("CAS")] + distances[getLocationIndex("CAS") * SIZE + getLocationIndex("REG")]) / (SPEED * 60));
                    System.out.printf("                                                             B. CCMS -> CBPA -> REG (%dm)       | Time: %.2f hours                      \n", distances[getLocationIndex("CCMS") * SIZE + getLocationIndex("CBPA")] + distances[getLocationIndex("CBPA") * SIZE + getLocationIndex("REG")],
                            (distances[getLocationIndex("CCMS") * SIZE + getLocationIndex("CBPA")] + distances[getLocationIndex("CBPA") * SIZE + getLocationIndex("REG")]) / (SPEED * 60));
                    System.out.printf("                                                             C. CCMS -> CAFE -> CAS (%dm)       | Time: %.2f hours                      \n", distances[getLocationIndex("CCMS") * SIZE + getLocationIndex("CAFE")] + distances[getLocationIndex("CAFE") * SIZE + getLocationIndex("CAS")],
                            (distances[getLocationIndex("CCMS") * SIZE + getLocationIndex("CAFE")] + distances[getLocationIndex("CAFE") * SIZE + getLocationIndex("CAS")]) / (SPEED * 60));
                    break;
                case "COENG":
                    System.out.printf("                                                             A. COENG -> REG -> CBPA (%dm)      | Time: %.2f hours                      \n", distances[getLocationIndex("COENG") * SIZE + getLocationIndex("REG")] + distances[getLocationIndex("REG") * SIZE + getLocationIndex("CBPA")],
                            (distances[getLocationIndex("COENG") * SIZE + getLocationIndex("REG")] + distances[getLocationIndex("REG") * SIZE + getLocationIndex("CBPA")]) / (SPEED * 60));
                    System.out.printf("                                                             B. COENG -> CBPA -> REG (%dm)      | Time: %.2f hours                      \n", distances[getLocationIndex("COENG") * SIZE + getLocationIndex("CBPA")] + distances[getLocationIndex("CBPA") * SIZE + getLocationIndex("REG")],
                            (distances[getLocationIndex("COENG") * SIZE + getLocationIndex("CBPA")] + distances[getLocationIndex("CBPA") * SIZE + getLocationIndex("REG")]) / (SPEED * 60));
                    System.out.printf("                                                             C. COENG -> REG -> CCMS (%dm)      | Time: %.2f hours                      \n", distances[getLocationIndex("COENG") * SIZE + getLocationIndex("REG")] + distances[getLocationIndex("REG") * SIZE + getLocationIndex("CCMS")],
                            (distances[getLocationIndex("COENG") * SIZE + getLocationIndex("REG")] + distances[getLocationIndex("REG") * SIZE + getLocationIndex("CCMS")]) / (SPEED * 60));
                    break;
                case "CBPA":
                    System.out.printf("                                                             A. CBPA -> REG -> COENG (%dm)      | Time: %.2f hours                      \n", distances[getLocationIndex("CBPA") * SIZE + getLocationIndex("REG")] + distances[getLocationIndex("REG") * SIZE + getLocationIndex("COENG")],
                            (distances[getLocationIndex("CBPA") * SIZE + getLocationIndex("REG")] + distances[getLocationIndex("REG") * SIZE + getLocationIndex("COENG")]) / (SPEED * 60));
                    System.out.printf("                                                             B. CBPA -> SP -> CAFE (%dm)        | Time: %.2f hours                      \n", distances[getLocationIndex("CBPA") * SIZE + getLocationIndex("CAFE")],
                            distances[getLocationIndex("CBPA") * SIZE + getLocationIndex("CAFE")] / (SPEED * 60));
                    System.out.printf("                                                             C. CBPA -> SP -> CAS (%dm)         | Time: %.2f hours                      \n", distances[getLocationIndex("CBPA") * SIZE + getLocationIndex("CAS")],
                            distances[getLocationIndex("CBPA") * SIZE + getLocationIndex("CAS")] / (SPEED * 60));
                    break;
                case "CAS":
                    System.out.printf("                                                             A. CAS -> REG -> COENG (%dm)       | Time: %.2f hours                      \n", distances[getLocationIndex("CAS") * SIZE + getLocationIndex("REG")] + distances[getLocationIndex("REG") * SIZE + getLocationIndex("COENG")],
                            (distances[getLocationIndex("CAS") * SIZE + getLocationIndex("REG")] + distances[getLocationIndex("REG") * SIZE + getLocationIndex("COENG")]) / (SPEED * 60));
                    System.out.printf("                                                             B. CAS -> CAFE -> REG (%dm)        | Time: %.2f hours                      \n", distances[getLocationIndex("CAS") * SIZE + getLocationIndex("CAFE")] + distances[getLocationIndex("CAFE") * SIZE + getLocationIndex("REG")],
                            (distances[getLocationIndex("CAS") * SIZE + getLocationIndex("CAFE")] + distances[getLocationIndex("CAFE") * SIZE + getLocationIndex("REG")]) / (SPEED * 60));
                    System.out.printf("                                                             C. CAS -> CCMS -> CAFE (%dm)       | Time: %.2f hours                      \n", distances[getLocationIndex("CAS") * SIZE + getLocationIndex("CCMS")] + distances[getLocationIndex("CCMS") * SIZE + getLocationIndex("CAFE")],
                            (distances[getLocationIndex("CAS") * SIZE + getLocationIndex("CCMS")] + distances[getLocationIndex("CCMS") * SIZE + getLocationIndex("CAFE")]) / (SPEED * 60));
                    break;
                case "REG":
                    System.out.printf("                                                             A. REG -> COENG -> CBPA (%dm)      | Time: %.2f hours                      \n", distances[getLocationIndex("REG") * SIZE + getLocationIndex("COENG")] + distances[getLocationIndex("COENG") * SIZE + getLocationIndex("CBPA")],
                            (distances[getLocationIndex("REG") * SIZE + getLocationIndex("COENG")] + distances[getLocationIndex("COENG") * SIZE + getLocationIndex("CBPA")]) / (SPEED * 60));
                    System.out.printf("                                                             B. REG -> CAFE -> CAS (%dm)        | Time: %.2f hours                      \n", distances[getLocationIndex("REG") * SIZE + getLocationIndex("CAFE")] + distances[getLocationIndex("CAFE") * SIZE + getLocationIndex("CAS")],
                            (distances[getLocationIndex("REG") * SIZE + getLocationIndex("CAFE")] + distances[getLocationIndex("CAFE") * SIZE + getLocationIndex("CAS")]) / (SPEED * 60));
                    System.out.printf("                                                             C. REG -> CBPA -> CAFE (%dm)       | Time: %.2f hours                      \n", distances[getLocationIndex("REG") * SIZE + getLocationIndex("CBPA")] + distances[getLocationIndex("CBPA") * SIZE + getLocationIndex("CAFE")],
                            (distances[getLocationIndex("REG") * SIZE + getLocationIndex("CBPA")] + distances[getLocationIndex("CBPA") * SIZE + getLocationIndex("CAFE")]) / (SPEED * 60));
                    break;
                case "CAFE":
                    System.out.printf("                                                             A. CAFE -> CAS -> REG (%dm)        | Time: %.2f hours                      \n", distances[getLocationIndex("CAFE") * SIZE + getLocationIndex("CAS")] + distances[getLocationIndex("CAS") * SIZE + getLocationIndex("REG")],
                            (distances[getLocationIndex("CAFE") * SIZE + getLocationIndex("CAS")] + distances[getLocationIndex("CAS") * SIZE + getLocationIndex("REG")]) / (SPEED * 60));
                    System.out.printf("                                                             B. CAFE -> REG -> CBPA (%dm)       | Time: %.2f hours                      \n", distances[getLocationIndex("CAFE") * SIZE + getLocationIndex("REG")] + distances[getLocationIndex("REG") * SIZE + getLocationIndex("CBPA")],
                            (distances[getLocationIndex("CAFE") * SIZE + getLocationIndex("REG")] + distances[getLocationIndex("REG") * SIZE + getLocationIndex("CBPA")]) / (SPEED * 60));
                    System.out.printf("                                                             C. CAFE -> CAS -> CCMS (%dm)       | Time: %.2f hours                      \n", distances[getLocationIndex("CAFE") * SIZE + getLocationIndex("CAS")] + distances[getLocationIndex("CAS") * SIZE + getLocationIndex("CCMS")],
                            (distances[getLocationIndex("CAS") * SIZE + getLocationIndex("CAS")] + distances[getLocationIndex("CAS") * SIZE + getLocationIndex("CCMS")]) / (SPEED * 60));
                    break;
            }
            System.out.println("                                                 ──────────────────────────────────────────────────────────────────────────" + ANSI_RESET);

            // CALCULATE SHORTEST PATH FROM EACH SET OF ROUTES(3)
            int minDistance = Integer.MAX_VALUE;
            int shortestIndex = -1;

            for (int i = 0; i < routeCount; i++) {
                if (routeDistances[i] < minDistance) {
                    minDistance = routeDistances[i];
                    shortestIndex = i;
                }
            }

            //DISPLAY SHORTEST PATH
            System.out.println("                                                    * Recommended Shortest Path *: " + routeDescriptions[shortestIndex] + " (" + minDistance + "m)");
            currentStamina = getChallenge(currentLocation, currentStamina, questChoice);                       // calling challenge

            //ROUTES AND ITS INDEX
            System.out.println("   ");
            char chosenRoute;
            while (true) {
                System.out.println();
                System.out.print(CYAN_BOLD +              "                         Choose your route: ");
                chosenRoute = scanner.next().toUpperCase().charAt(0);

                if (chosenRoute == 'A' || chosenRoute == 'B' || chosenRoute == 'C') {
                    break;
                } else {

                    System.out.println(RED_BOLD +              "                         Invalid input. Please enter 'A','B', OR 'C'" + ANSI_RESET);
                }
            }

            String gameOver = ANSI_RED +
                    "					╔───────────────────────────────────────────────────────────────────────────────────╗ \n" +
                    "					│                                                                                   │ \n" +
                    "					│                                                                                   │ \n" +
                    "					│                                                                                   │ \n" +
                    "					│       ▄████  ▄▄▄       ███▄ ▄███▓▓█████     ▒█████   ██▒   █▓▓█████  ██▀███       │ \n" +
                    "					│      ██▒ ▀█▒▒████▄    ▓██▒▀█▀ ██▒▓█   ▀    ▒██▒  ██▒▓██░   █▒▓█   ▀ ▓██ ▒ ██▒     │ \n" +
                    "					│     ▒██░▄▄▄░▒██  ▀█▄  ▓██    ▓██░▒███      ▒██░  ██▒ ▓██  █▒░▒███   ▓██ ░▄█ ▒     │ \n" +
                    "					│     ░▓█  ██▓░██▄▄▄▄██ ▒██    ▒██ ▒▓█  ▄    ▒██   ██░  ▒██ █░░▒▓█  ▄ ▒██▀▀█▄       │ \n" +
                    "					│     ░▒▓███▀▒ ▓█   ▓██▒▒██▒   ░██▒░▒████▒   ░ ████▓▒░   ▒▀█░  ░▒████▒░██▓ ▒██▒     │ \n" +
                    "					│      ░▒   ▒  ▒▒   ▓▒█░░ ▒░   ░  ░░░ ▒░ ░   ░ ▒░▒░▒░    ░ ▐░  ░░ ▒░ ░░ ▒▓ ░▒▓░     │ \n" +
                    "					│       ░   ░   ▒   ▒▒ ░░  ░      ░ ░ ░  ░     ░ ▒ ▒░    ░ ░░   ░ ░  ░  ░▒ ░ ▒░     │ \n" +
                    "					│     ░ ░   ░   ░   ▒   ░      ░      ░      ░ ░ ░ ▒       ░░     ░     ░░   ░      │ \n" +
                    "					│           ░       ░  ░       ░      ░  ░       ░ ░        ░     ░  ░   ░          │ \n" +
                    "					│                                                          ░                        │ \n" +
                    "					│                                                                                   │ \n" +
                    "					│                          You failed to find your Professor.                       │ \n" +
                    "					│                                                                                   │ \n" +
                    "					│                                                                                   │ \n" +
                    "					╚───────────────────────────────────────────────────────────────────────────────────╝" + ANSI_RESET;

            //ASSIGN ROUTE TO ITS INDEX TO (CALL OUT CORRECT LOCATIONS) AND CALCULATE STAMINA REDUCTION PROPERLY
            int chosenDistance = routeDistances[chosenRoute - 'A'];

            if (chosenDistance > 0) {
                double staminaLoss = ((double) chosenDistance / 5) * 2;
                currentStamina -= staminaLoss;
            }
            if (currentStamina <= 20) {
                System.out.println(ANSI_RED +              "                         ┌─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐");
                System.out.println(                      "                         │                                                                                                                     │");
                System.out.println(                      "                         │                You are too weak, my child. Your STAMINA is not enough, you can't continue your journey.             │");
                System.out.println(                      "                         │                                                                                                                     │");
                System.out.println(                        "                         └─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET);

                System.out.println(gameOver);
                playGameover("C:\\Users\\Trisha Miranda\\Downloads\\MeetMeFaculty\\gameover.wav");
                playAgain(scanner);
            }

            // UPDATE CURRENT LOC BASED ON CHOSEN ROUTE
            switch (currentLocation) {
                case "CCMS":
                    if (chosenRoute == 'A') {
                        currentLocation = "REG"; // CCMS → CAS → REG
                        System.out.println(locREG);
                    } else if (chosenRoute == 'B') {
                        currentLocation = "REG"; // CCMS → CBPA → REG
                        System.out.println(locREG);
                    } else if (chosenRoute == 'C') {
                        currentLocation = "CAS"; // CCMS → CAFE → CAS
                        System.out.println(locCAS);
                    }
                    break;
                case "COENG":
                    if (chosenRoute == 'A') {
                        currentLocation = "CBPA"; // COENG → REG → CBPA
                        System.out.println(locCBPA);
                    } else if (chosenRoute == 'B') {
                        currentLocation = "REG"; // COENG → CBPA → REG
                        System.out.println(locREG);
                    } else if (chosenRoute == 'C') {
                        currentLocation = "CCMS"; // COENG → REG → CCMS
                        System.out.println(locCCMS);
                    }
                    break;
                case "CBPA":
                    if (chosenRoute == 'A') {
                        currentLocation = "COENG"; // CBPA → REG → COENG
                        System.out.println(locCOENG);
                    } else if (chosenRoute == 'B') {
                        currentLocation = "CAFE"; // CBPA → SP → CAFE
                        System.out.println(locCAFE);
                    } else if (chosenRoute == 'C') {
                        currentLocation = "CAS"; // CBPA → SP → CAS
                        System.out.println(locCAS);
                    }
                    break;
                case "CAS":
                    if (chosenRoute == 'A') {
                        currentLocation = "COENG"; // CAS → REG → COENG
                        System.out.println(locCOENG);
                    } else if (chosenRoute == 'B') {
                        currentLocation = "REG"; // CAS → CAFE → REG
                        System.out.println(locREG);
                    } else if (chosenRoute == 'C') {
                        currentLocation = "CAFE"; // CAS → CCMS → CAFE
                        System.out.println(locCAFE);
                    }
                    break;
                case "REG":
                    if (chosenRoute == 'A') {
                        currentLocation = "CBPA"; // REG → COENG → CBPA
                        System.out.println(locCBPA);
                    } else if (chosenRoute == 'B') {
                        currentLocation = "CAS"; // REG → CAFE → CAS
                        System.out.println(locCAS);
                    } else if (chosenRoute == 'C') {
                        currentLocation = "CAFE"; // REG → CBPA → CAFE
                        System.out.println(locCAFE);
                    }
                    break;
                case "CAFE":
                    if (chosenRoute == 'A') {
                        currentLocation = "REG"; // CAFE → CAS → REG
                        System.out.println(locREG);
                    } else if (chosenRoute == 'B') {
                        currentLocation = "CBPA"; // CAFE → REG → CBPA
                        System.out.println(locCBPA);
                    } else if (chosenRoute == 'C') {
                        currentLocation = "CCMS"; // CAFE → CAS → CCMS
                        System.out.println(locCCMS);
                    }
                    break;
            }


            // RECALCULATE AVAILABLE ROUTES AND DISTANCES WHEN PLAYER MOVES
            routeCount = 0;
            switch (currentLocation) {
                case "CCMS":
                    currentStamina = playerTooWeak(currentStamina, scanner);
                    routeDescriptions[routeCount] = "CCMS → CAS → REG";
                    routeDistances[routeCount] = distances[getLocationIndex("CCMS") * SIZE + getLocationIndex("CAS")] + distances[getLocationIndex("CAS") * SIZE + getLocationIndex("REG")];
                    routeCount++;
                    routeDescriptions[routeCount] = "CCMS → CBPA → REG";
                    routeDistances[routeCount] = distances[getLocationIndex("CCMS") * SIZE + getLocationIndex("CBPA")] + distances[getLocationIndex("CBPA") * SIZE + getLocationIndex("REG")];
                    routeCount++;
                    routeDescriptions[routeCount] = "CCMS → CAFE → CAS";
                    routeDistances[routeCount] = distances[getLocationIndex("CCMS") * SIZE + getLocationIndex("CAFE")] + distances[getLocationIndex("CAFE") * SIZE + getLocationIndex("CAS")];
                    routeCount++;
                    break;
                case "COENG":
                    currentStamina = playerTooWeak(currentStamina, scanner);
                    routeDescriptions[routeCount] = "COENG → REG → CBPA";
                    routeDistances[routeCount] = distances[getLocationIndex("COENG") * SIZE + getLocationIndex("REG")] + distances[getLocationIndex("REG") * SIZE + getLocationIndex("CBPA")];
                    routeCount++;
                    routeDescriptions[routeCount] = "COENG → CBPA → REG";
                    routeDistances[routeCount] = distances[getLocationIndex("COENG") * SIZE + getLocationIndex("CBPA")] + distances[getLocationIndex("CBPA") * SIZE + getLocationIndex("REG")];
                    routeCount++;
                    routeDescriptions[routeCount] = "COENG → REG → CCMS";
                    routeDistances[routeCount] = distances[getLocationIndex("COENG") * SIZE + getLocationIndex("REG")] + distances[getLocationIndex("REG") * SIZE + getLocationIndex("CCMS")];
                    routeCount++;
                    break;
                case "CBPA":
                    currentStamina = playerTooWeak(currentStamina, scanner);
                    routeDescriptions[routeCount] = "CBPA → REG → COENG";
                    routeDistances[routeCount] = distances[getLocationIndex("CBPA") * SIZE + getLocationIndex("REG")] + distances[getLocationIndex("REG") * SIZE + getLocationIndex("COENG")];
                    routeCount++;
                    routeDescriptions[routeCount] = "CBPA → CAFE";
                    routeDistances[routeCount] = distances[getLocationIndex("CBPA") * SIZE + getLocationIndex("CAFE")];
                    routeCount++;
                    routeDescriptions[routeCount] = "CBPA → CAS";
                    routeDistances[routeCount] = distances[getLocationIndex("CBPA") * SIZE + getLocationIndex("CAS")];
                    routeCount++;
                    break;
                case "CAS":
                    currentStamina = playerTooWeak(currentStamina, scanner);
                    routeDescriptions[routeCount] = "CAS → REG → COENG";
                    routeDistances[routeCount] = distances[getLocationIndex("CAS") * SIZE + getLocationIndex("REG")] + distances[getLocationIndex("REG") * SIZE + getLocationIndex("COENG")];
                    routeCount++;
                    routeDescriptions[routeCount] = "CAS → CAFE → REG";
                    routeDistances[routeCount] = distances[getLocationIndex("CAS") * SIZE + getLocationIndex("CAFE")] + distances[getLocationIndex("CAFE") * SIZE + getLocationIndex("REG")];
                    routeCount++;
                    routeDescriptions[routeCount] = "CAS → CCMS → CAFE";
                    routeDistances[routeCount] = distances[getLocationIndex("CAS") * SIZE + getLocationIndex("CCMS")] + distances[getLocationIndex("CCMS") * SIZE + getLocationIndex("CAFE")];
                    routeCount++;
                    break;
                case "REG":
                    currentStamina = playerTooWeak(currentStamina, scanner);
                    routeDescriptions[routeCount] = "REG → COENG → CBPA";
                    routeDistances[routeCount] = distances[getLocationIndex("REG") * SIZE + getLocationIndex("COENG")] + distances[getLocationIndex("COENG") * SIZE + getLocationIndex("CBPA")];
                    routeCount++;
                    routeDescriptions[routeCount] = "REG → CAFE → CAS";
                    routeDistances[routeCount] = distances[getLocationIndex("REG") * SIZE + getLocationIndex("CAFE")] + distances[getLocationIndex("CAFE") * SIZE + getLocationIndex("CAS")];
                    routeCount++;
                    routeDescriptions[routeCount] = "REG → CBPA → CAFE";
                    routeDistances[routeCount] = distances[getLocationIndex("REG") * SIZE + getLocationIndex("CBPA")] + distances[getLocationIndex("CBPA") * SIZE + getLocationIndex("CAFE")];
                    routeCount++;
                    break;
                case "CAFE":
                    currentStamina = playerTooWeak(currentStamina, scanner);
                    currentStamina = cafeteria(currentStamina);                                  //CAFETERIA METHOD
                    routeDescriptions[routeCount] = "CAFE → CAS → REG";
                    routeDistances[routeCount] = distances[getLocationIndex("CAFE") * SIZE + getLocationIndex("CAS")] + distances[getLocationIndex("CAS") * SIZE + getLocationIndex("REG")];
                    routeCount++;
                    routeDescriptions[routeCount] = "CAFE → REG → CBPA";
                    routeDistances[routeCount] = distances[getLocationIndex("CAFE") * SIZE + getLocationIndex("REG")] + distances[getLocationIndex("REG") * SIZE + getLocationIndex("CBPA")];
                    routeCount++;
                    routeDescriptions[routeCount] = "CAFE → CAS → CCMS";
                    routeDistances[routeCount] = distances[getLocationIndex("CAFE") * SIZE + getLocationIndex("CAS")] + distances[getLocationIndex("CAS") * SIZE + getLocationIndex("CCMS")];
                    routeCount++;
                    break;
            }
            // WHEN PLAYER RUNS INTO PROF

            String profAtCCMS = ANSI_CYAN +
                "                                 ┌─────────────────────────────────────────────────────────────────────────────────────────────────────┐ \n" +
                "	                         │   |\\                                                                                            /|  │ \n" +
                "	                         │   | \\	  	                           .:=:=:.                                        / |  │ \n" +
                "	                         │   |  \\ 	                                  i;'~ ~`:i                                      /  |  │ \n" +
                "	                         │   |   \\_______________________________________!  ~   ~  !____________________________________/   |  │ \n" +
                "	                         │   |	  |	                                 (. O   O .)                                    |  /|  │ \n" +
                "	                         │   |	  |  __________	                          \\-------/                   ___               | / |  │ \n" +
                "	                         │   |	  |  |  |     |      CCMS                  \\     /                 __|___|___           ||  |  │ \n" +
                "	                         │   |	  |  |	|    o|                            |\\___/|           |__  /| /___/  |           ||  |  │ \n" +
                "	                         │   |	  |__|__|_____|___________________________/`-. .-'\\__________|  |  |________| __________|| o|  │ \n" +
                "	                         │   |	 /	      	                     _.-~'\\_/\\ /\\_/`~-._	  /         /           \\|  |  │ \n" +
                "	                         │   |	/          _________               /'      \\  V  /      `\\	       _________         \\  |  │ \n" +
                "	                         │   | /      |__  /|       |  ___|       /         \\ o /         \\      |__  /|       |  ___|    \\ |  │ \n" +
                "	                         │   |/       |  |  |_______|  |  |      /           \\ /           \\     |  |  |_______|  |  |     \\|  │ \n" +
                "				 │   |	            /	    /	        /______|   |-----|   |______\\ 	       /      /	            |  │ \n" +
                "                                 └─────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET;

String profAtCAS = ANSI_CYAN +
                "                                 ┌─────────────────────────────────────────────────────────────────────────────────────────────────────┐ \n" +
                "	                         │   |\\                                                                                            /|  │ \n" +
                "	                         │   | \\	  	                          .:=:=:.                                         / |  │ \n" +
                "	                         │   |  \\ 	                                 i;'~ ~`:i                                       /  |  │ \n" +
                "	                         │   |   \\______________________________________!  ~   ~  !_____________________________________/   |  │ \n" +
                "	                         │   |	  |	                                (. O   O .)                                    |   /|  │ \n" +
                "	                         │   |	  |  ______	                 ______  \\-------/  ______                      ______ |  / |  │ \n" +
                "	                         │   |	  |  |    |        CAS           |    |   \\     /   |    |                      |    | | |  |  │ \n" +
                "	                         │   |	  |  |	 o|                      |   o|   |\\___/|   |   o|		        |   o| | |  |  │ \n" +
                "	                         │   |	  |__|____|______________________|____|__/`-. .-'\\__|____|______________________|____|_| |o |  │ \n" +
                "	                         │   |	  /	                            _.-~'\\_/\\ /\\_/`~-._ 		               \\ |  |  │ \n" +
                "	                         │   |	 /                                /'      \\  V  /      `\\	  	                \\|  |  │ \n" +
                "	                         │   |  /                                /         \\ o /         \\                               \\  |  │ \n" +
                "	                         │   | /                                /           \\ /           \\                               \\ |  │ \n" +
                "				 │   |/	             	     	       /______|   |-----|   |______\\    	             	   \\|  │ \n" +
                "                                 └─────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET;

String profAtCOENG = ANSI_CYAN +
                "                                 ┌─────────────────────────────────────────────────────────────────────────────────────────────────────┐ \n" +
                "	                         │   |\\                                                                                            /|  │ \n" +
                "	                         │   | \\	  	                          .:=:=:.                                         / |  │ \n" +
                "	                         │   |  \\ 	                                 i;'~ ~`:i                                       /  |  │ \n" +
                "	                         │   |   \\______________________________________!  ~   ~  !_____________________________________/   |  │ \n" +
                "	                         │   |	  |	                                (. O   O .)                                    |   /|  │ \n" +
                "	                         │   |	  |  ______	                 ______  \\-------/  ______                      ______ |  / |  │ \n" +
                "	                         │   |	  |  |    |        COENG         |    |   \\     /   |    |                      |    | | |  |  │ \n" +
                "	                         │   |	  |  |	 o|                      |   o|   |\\___/|   |   o|		        |   o| | |  |  │ \n" +
                "	                         │   |	  |__|____|______________________|____|__/`-. .-'\\__|____|______________________|____|_| |o |  │ \n" +
                "	                         │   |	  /	                            _.-~'\\_/\\ /\\_/`~-._ 		               \\ |  |  │ \n" +
                "	                         │   |	 /                                /'      \\  V  /      `\\	  	                \\|  |  │ \n" +
                "	                         │   |  /                                /         \\ o /         \\                               \\  |  │ \n" +
                "	                         │   | /                                /           \\ /           \\                               \\ |  │ \n" +
                "				 │   |/	             	     	       /______|   |-----|   |______\\    	             	   \\|  │ \n" +
                "                                 └─────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET;

String profAtCBPA = ANSI_CYAN +
                "                                 ┌─────────────────────────────────────────────────────────────────────────────────────────────────────┐ \n" +
                "	                         │   |\\                                                                                            /|  │ \n" +
                "	                         │   | \\	  	                          .:=:=:.                                         / |  │ \n" +
                "	                         │   |  \\ 	                                 i;'~ ~`:i                                       /  |  │ \n" +
                "	                         │   |   \\______________________________________!  ~   ~  !_____________________________________/   |  │ \n" +
                "	                         │   |	  |	                                (. O   O .)                                    |   /|  │ \n" +
                "	                         │   |	  |  ___________	                 \\-------/                        ___________  |  / |  │ \n" +
                "	                         │   |	  |  |    |    |       CBPA               \\     /                         |    |    |  | |  |  │ \n" +
                "	                         │   |	  |  |	  o|o  |                          |\\___/|    		          |   o|o   |  | |  |  │ \n" +
                "	                         │   |	  |__|____|____|_________________________/`-. .-'\\________________________|____|____|__| |o |  │ \n" +
                "	                         │   |	  /	                            _.-~'\\_/\\ /\\_/`~-._ 		               \\ |  |  │ \n" +
                "	                         │   |	 /                                /'      \\  V  /      `\\	  	                \\|  |  │ \n" +
                "	                         │   |  /                                /         \\ o /         \\                               \\  |  │ \n" +
                "	                         │   | /                                /           \\ /           \\                               \\ |  │ \n" +
                "				 │   |/	             	     	       /______|   |-----|   |______\\    	             	   \\|  │ \n" +
                "                                 └─────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET;

            String congrats = ANSI_GREEN +
                        "                         ╔╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╗ \n" +
                        "                         ╠╬╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╬╣ \n" +
                        "                         ╠╣                                                                                                                   ╠╣ \n" +
                        "                         ╠╣                                                                                                                   ╠╣ \n" +
                        "                         ╠╣     ██╗   ██╗ ██████╗ ██╗   ██╗    ███████╗ ██████╗ ██╗   ██╗███╗   ██╗██████╗     ████████╗██╗  ██╗███████╗      ╠╣ \n" +
                        "                         ╠╣     ╚██╗ ██╔╝██╔═══██╗██║   ██║    ██╔════╝██╔═══██╗██║   ██║████╗  ██║██╔══██╗    ╚══██╔══╝██║  ██║██╔════╝      ╠╣ \n" +
                        "                         ╠╣      ╚████╔╝ ██║   ██║██║   ██║    █████╗  ██║   ██║██║   ██║██╔██╗ ██║██║  ██║       ██║   ███████║█████╗        ╠╣ \n" +
                        "                         ╠╣       ╚██╔╝  ██║   ██║██║   ██║    ██╔══╝  ██║   ██║██║   ██║██║╚██╗██║██║  ██║       ██║   ██╔══██║██╔══╝        ╠╣ \n" +
                        "                         ╠╣        ██║   ╚██████╔╝╚██████╔╝    ██║     ╚██████╔╝╚██████╔╝██║ ╚████║██████╔╝       ██║   ██║  ██║███████╗      ╠╣ \n" +
                        "                         ╠╣        ╚═╝    ╚═════╝  ╚═════╝     ╚═╝      ╚═════╝  ╚═════╝ ╚═╝  ╚═══╝╚═════╝        ╚═╝   ╚═╝  ╚═╝╚══════╝      ╠╣ \n" +
                        "                         ╠╣                                                                                                                   ╠╣ \n" +
                        "                         ╠╣                  ██████╗ ██████╗  ██████╗ ███████╗███████╗███████╗███████╗ ██████╗ ██████╗ ██╗                    ╠╣ \n" +
                        "                         ╠╣                  ██╔══██╗██╔══██╗██╔═══██╗██╔════╝██╔════╝██╔════╝██╔════╝██╔═══██╗██╔══██╗██║                    ╠╣ \n" +
                        "                         ╠╣                  ██████╔╝██████╔╝██║   ██║█████╗  █████╗  ███████╗███████╗██║   ██║██████╔╝██║                    ╠╣ \n" +
                        "                         ╠╣                  ██╔═══╝ ██╔══██╗██║   ██║██╔══╝  ██╔══╝  ╚════██║╚════██║██║   ██║██╔══██╗╚═╝                    ╠╣ \n" + 
                        "                         ╠╣                  ██║     ██║  ██║╚██████╔╝██║     ███████╗███████║███████║╚██████╔╝██║  ██║██╗                    ╠╣ \n" +
                        "                         ╠╣                  ╚═╝     ╚═╝  ╚═╝ ╚═════╝ ╚═╝     ╚══════╝╚══════╝╚══════╝ ╚═════╝ ╚═╝  ╚═╝╚═╝                    ╠╣ \n" +
                        "                         ╠╣                                                                                                                   ╠╣ \n" +
                        "                         ╠╣                                                                                                                   ╠╣ \n" +
                        "                         ╠╬╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╦╬╣ \n" +
                        "                         ╚╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╩╝ " + ANSI_RESET;

            String win = ANSI_GREEN+
                        "                         ┌─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐\n" +
                        "                         │                                                                                                                     │ \n" + 
                        "                         │                           ██╗   ██╗ ██████╗ ██╗   ██╗    ██╗    ██╗██╗███╗   ██╗██╗██╗██╗			       │ \n" +
                        "                         │                           ╚██╗ ██╔╝██╔═══██╗██║   ██║    ██║    ██║██║████╗  ██║██║██║██║			       │ \n" +
                        "                         │                            ╚████╔╝ ██║   ██║██║   ██║    ██║ █╗ ██║██║██╔██╗ ██║██║██║██║			       │ \n" +
                        "                         │                             ╚██╔╝  ██║   ██║██║   ██║    ██║███╗██║██║██║╚██╗██║╚═╝╚═╝╚═╝			       │ \n" +
                        "                         │                              ██║   ╚██████╔╝╚██████╔╝    ╚███╔███╔╝██║██║ ╚████║██╗██╗██╗			       │ \n" +
                        "                         │                              ╚═╝    ╚═════╝  ╚═════╝      ╚══╝╚══╝ ╚═╝╚═╝  ╚═══╝╚═╝╚═╝╚═╝			       │ \n" +
                        "                         │                                                                                                                     │ \n" +
                        "                         └─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET;
        

            char query = '0';
            char req;
            if (currentLocation.equals(professorLocation)) {
            	System.err.println(congrats);
                switch(professorLocation) {
                    case "CCMS": 
                        System.out.println(profAtCCMS);
                        break;
                    case "COENG": 
                        System.out.println(profAtCOENG);
                        break;
                    case "CAS": 
                        System.out.println(profAtCAS);
                        break;
                    case "CBPA": 
                        System.out.println(profAtCBPA);
                        break;
                }
                
                playTalk("C:\\Users\\Trisha Miranda\\Downloads\\MeetMeFaculty\\talking.wav");
                System.out.println("    ");
                System.out.println("    ");
                System.out.println(ANSI_CYAN +     "                         ┌─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐");
                System.out.println(              "                         │                                                                                                                     │");
                System.out.println(              "                         │                                           Professor: What is your query?                                            │");
                System.out.println(              "                         │                                                                                                                     │");
                System.out.println(                "                         └─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET);

                do {
                    if (questChoice == 'A') {
                        System.out.println("    ");
                        System.out.println(ANSI_BLUE +              "                         ┌─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐");
                        System.out.println(                       "                         │                                                                                                                     │");
                        System.out.println(                       "                         │                                                       QUERY:                                                        │");
                        System.out.println(                       "                         │                                          A. I have Incomplete Grades (INC)                                          │");
                        System.out.println(                       "                         │                                                                                                                     │");
                        System.out.println(                         "                         └─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET);
                        System.out.println("    ");
                        System.out.print(CYAN_BOLD +              "                         Enter 'A' to proceed: ");
                        query = scanner.next().toUpperCase().charAt(0);

                        if (query != 'A') {
                            System.out.println(RED_BOLD +              "                         Invalid input. Please enter 'A' to proceed." + ANSI_RESET);
                        }
                    } else if (questChoice == 'B') {
                        System.out.println("    ");
                        System.out.println(ANSI_BLUE +              "                         ┌─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐");
                        System.out.println(                       "                         │                                                                                                                     │");
                        System.out.println(                       "                         │                                                       QUERY:                                                        │");
                        System.out.println(                       "                         │                                              A. Change LMS Password                                                 │");
                        System.out.println(                       "                         │                                                                                                                     │");
                        System.out.println(                         "                         └─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET);
                        System.out.println("    ");
                        System.out.print(CYAN_BOLD +              "                         Enter 'A' to proceed: ");
                        query = scanner.next().toUpperCase().charAt(0);

                        if (query != 'A') {
                            System.out.println(RED_BOLD +              "                         Invalid input. Please enter 'A' to proceed." + ANSI_RESET);
                        }
                    } else if (questChoice == 'C') {
                        System.out.println("    ");
                        System.out.println(ANSI_BLUE +              "                         ┌─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐");
                        System.out.println(                       "                         │                                                                                                                     │");
                        System.out.println(                       "                         │                                                       QUERY:                                                        │");
                        System.out.println(                       "                         │                                              A. Drop from the Program                                               │");
                        System.out.println(                       "                         │                                                                                                                     │");
                        System.out.println(                         "                         └─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET);
                        System.out.println("    ");
                        System.out.print(CYAN_BOLD +              "                         Enter 'A' to proceed: ");
                        query = scanner.next().toUpperCase().charAt(0);

                        if (query != 'A') {
                            System.out.println(RED_BOLD +              "                         Invalid input. Please enter 'A' to proceed." + ANSI_RESET);
                        }
                    }
                } while (!(query == 'A')); // LOOP UNTIL A IS ENTERED

                if (currentLocation.equals("REG")) {
                    if (query == 'B' && (questChoice == 'A' || questChoice == 'C')) {
                        System.out.println(ANSI_GREEN +              "                         ┌─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐");
                        System.out.println(                        "                         │                                                                                                                     │");
                        System.out.println(                        "                         │                      You have just passed by the Registrars Office, continue your journey.                          │");
                        System.out.println(                        "                         │                                                                                                                     │");
                        System.out.println(                          "                         └─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET);
                    } else {
                        registrar(currentLocation, pqaChallengeDone, questChoice); // Call the registrar method if not just passing by
                    }
                }
                // ONCE EXIT LOOP, ADD CORRECT REQUIRED FORM BASED ON QUEST CHOICE
                if (questChoice == 'A' || questChoice == 'C') {

                    if (questChoice == 'A') {
                        requiredForm = "Completion Form"; // FOR QUEST A OR INC
                    } else if (questChoice == 'C') {
                        requiredForm = "Dropping Form"; // FOR QUEST C OR DROP-OUT
                    }

                    //DISPLAY QUESTION FOR REQUIREMENTS
                    playTalk("C:\\Users\\Trisha Miranda\\Downloads\\MeetMeFaculty\\talking.wav");
                    System.out.println(ANSI_BLUE +              "                         ┌─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐");
                    System.out.println(                       "                         │                                                                                                                     │");
                    System.out.println(                       "                         │                                       DO YOU HAVE THE NECESSARY REQUIREMENTS?                                       │");
                    System.out.println(                         "                         │                                       1. Yes! I have the " + requiredForm + ".                                       │");
                    System.out.println(                       "                         │                                       2. No, I do not have the requirements yet.                                    │");
                    System.out.println(                       "                         │                                                                                                                     │");
                    System.out.println(                         "                         └─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET);
                    System.out.println("    ");
                    System.out.print(CYAN_BOLD +              "                         Enter '1' or '2' to proceed: ");
                    String requirements = scanner.next().trim();

                    if (requirements.equals("1") && requirement) {   //CHECK IF REQUIREMENT IS CORRECT BASED ON QUEST CHOICE
                        //WIN AND END
                        System.out.println(ANSI_GREEN +              "                         ┌─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐");
                        System.out.println(                        "                         │                                                                                                                     │");
                        System.out.println(                          "                         │                                    You handed the " + requiredForm + " to the professor.                                       │");
                        System.out.println(                        "                         │                                                                                                                     │");
                        System.out.println(                        "                         └─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" );


                        System.out.println(win);
                        playVictory("C:\\Users\\Trisha Miranda\\Downloads\\MeetMeFaculty\\victory.wav");
                        playAgain(scanner);

                    } else {
                        System.out.println(ANSI_RED +              "                         ┌─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐");
                        System.out.println(                      "                         │                                                                                                                     │");
                        System.out.println(                      "                         │                           You do not have the necessary forms. Go and acquire them first!                           │");
                        System.out.println(                      "                         │                                                                                                                     │");
                        System.out.println(                        "                         └─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET);

                    }
                    //IF QUEST CHOICE IS B OR LMS PASSWORD
                } else if (questChoice == 'B') {
                    //ASK FOR NAME AND STUDENT ID
                    System.out.println(ANSI_BLUE +              "                         ┌─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐");
                    System.out.println(                       "                         │                                                                                                                     │");
                    System.out.println(                       "                         │                                          What is your full name and student number?                                 │");
                    System.out.println(                       "                         │                                                                                                                     │");
                    System.out.println(                         "                         └─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET);

                    // Clear input buffer (ONLY IF questChoice was read using nextInt() or next() before)
                    scanner.nextLine();

                    // Prompt for full name
                    System.out.print(CYAN_BOLD +              "                         Full Name: ");
                    String fullName = scanner.nextLine().trim();

                    // Prompt for student number
                    System.out.print(CYAN_BOLD +              "                         Student Number: ");
                    String studentId = scanner.nextLine().trim();

                    // DISPLAY DETAILS OF PLAYER
                    System.out.println(ANSI_BLUE +              "                         ┌─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐");
                    System.out.println(                       "                         │                                                                                                                     │");
                    System.out.println(                         "                                                                    Your full name: " + fullName + "                                             ");
                    System.out.println(                         "                                                                    Your student ID: " + studentId + "                                           ");
                    System.out.println(                       "                                                                    Your new LMS Password: LesterCutie123                               ");
                    System.out.println(                       "                         │                                                                                                                     │");
                    System.out.println(                         "                         └─────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┘" + ANSI_RESET);

                    //WIN AND END
                    System.out.println(win);
                    playVictory("C:\\Users\\Trisha Miranda\\Downloads\\MeetMeFaculty\\victory.wav");
                    System.exit(0);
                }
            }

            // CHECK IF PLAYER IS AT REG OFFICE
            if (currentLocation.equals("REG")) {
                registrar(currentLocation, pqaChallengeDone, questChoice);
            }
        }
    }

    private static void enableANSIColors() throws IOException {
        String os = System.getProperty("os.name");
        if (os.startsWith("Windows")) {
            new ProcessBuilder("cmd", "/c", "echo", "\u001B[0m").inheritIO().start();
        }
    }
}