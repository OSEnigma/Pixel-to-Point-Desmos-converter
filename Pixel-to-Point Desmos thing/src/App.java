import java.util.Scanner;

public class App {
    public static void main(String[] args) {
        Scanner scnr = new Scanner(System.in);
        boolean on = true;
        String input;

        while (on) {
            System.out.println("\n/===/ App Selection Menu \\===\\");
            System.out.println("0. Close");
            System.out.println("1. Image Handler");
            System.out.print("\n > ");

            input = scnr.nextLine().trim();

            System.out.println();
            switch (input) {
                case "0":
                    on = false;
                    break;
                case "1":
                    ImageHandler.run(scnr);
                    break;
                default:
                    System.out.println("Idk bro try again...");
            }
        }

        System.out.println("Ight bro gn");
        scnr.close();
    }
}