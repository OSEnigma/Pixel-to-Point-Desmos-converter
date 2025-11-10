import java.util.Scanner;

public class ImageHandler{
    public static void run(Scanner scnr) {
        boolean on = true, set = false;
        String input;
        ImageTech newImage = new ImageTech();

        while (on) {
            System.out.println("\n/===/ Run Image Selection Menu \\===\\");
            System.out.println("0. Close");
            System.out.println("1. Load image");
            System.out.println("2. Test desmos tables");
            if (set) {
                System.out.println("3. Do the thing!!!");
            }
            System.out.print("\n > ");

            input = scnr.nextLine().trim();

            System.out.println();
            switch (input) {
                case "0":
                    on = false;
                    break;
                case "1":
                    newImage.setImage(scnr);
                    set = true;
                    break;
                case "2":
                    System.out.println("This doesn't actually do anything. I decided to just wing it.");
                    break;
                case "3":
                    newImage.nothingFancy();
                    break;
                default:
                    System.out.println("Idk bro try again...");
            }
        }
    }  
    
    

    
}