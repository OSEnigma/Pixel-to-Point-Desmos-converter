import java.awt.image.BufferedImage;
import javax.imageio.ImageIO; 
import java.awt.Color;
import java.io.File;
import java.io.IOException;
import java.io.BufferedWriter;
import java.io.FileWriter;

import java.util.*;

public class ImageTech {

    /************/
    // info stored
    /************/

    public boolean imageIsSet = false;
    public BufferedImage image;
    public String imageName;
    public File imageFile;
    public int[] dimentions = new int[2];
    public int size, width, height;
    public int[][] pixelData;

    public int deviation;
    public int fullSegments;
    public int rowOverflow;

    private File libFolder = new File("lib");

    /***************/
    // public methods
    /***************/

    //loads the image and inital data
    public void setImage(Scanner scnr) {

        while (!imageIsSet) {
            System.out.println("Place the image in the '" + libFolder.getName() + "' folder in this same directory. Must be jpg, jpeg, or png.");
            System.out.print("Image name: ");

            imageName = scnr.nextLine().trim();
            System.out.println();

            if (setImageFile()) {
                System.out.println("Found image at " + imageFile.getAbsolutePath());

                try {
                    image = ImageIO.read(imageFile);
                    width = image.getWidth();
                    height = image.getHeight();
                    dimentions = new int[] {width, height};
                    size = width * height;
                    pixelData = new int[size][3];

                    if(height > 1000 || width > 1000) {
                        throw new IllegalAccessError("Your image is too big. It must be less than 1000x1000 pixels. Sorry bro.");
                    }

                    if (size <= 10000) {
                        deviation = width;
                        fullSegments = 1;
                        rowOverflow = 0;
                    } else {
                        deviation = 10000 / height;
                        fullSegments = width / deviation;
                        rowOverflow = width % deviation;
                    }

                    imageIsSet = true;

                } catch (IOException e) {
                    throw new IllegalArgumentException("I have no idea what the IOException error means but ok...");
                }
            } else {
                System.out.println("Could not find image, please try again.");
            }

        }
        
    }

    //returns image dimentions. There is no reason I would ever need this, I just wanted to make it.
    public int[] dimentions() {
        loaded();
        return dimentions;
    }

    //sets the basic rgb colors for an image and places them in a text file for use in DESMOS. Yeah you read that right.
    public void nothingFancy() {
        loaded();

        File text = new File(libFolder, imageName +".txt");

        try{
            if (text.exists() && text.isFile()) {
               text.delete();
            }
            text.createNewFile();

            BufferedWriter writer = new BufferedWriter(new FileWriter(text));
            Color color;

            //Writes all the RGB values for each pixel in DESMOS console format.
            writer.write("Calc.setExpression({"); writer.newLine();
            writer.write("  type: 'table',"); writer.newLine();
            writer.write("  columns: ["); writer.newLine();
            writer.write("    {"); writer.newLine();
            writer.write("      latex: 'x',"); writer.newLine();

            StringBuilder list = new StringBuilder("      values: ['");
            for (int i = 1; i <= height*deviation; i++) {
                list.append(i + "', '");
            }
            list.delete(list.length()-3, list.length());
            list.append("]");
            writer.write(list.toString()); writer.newLine();

            writer.write("    },"); writer.newLine();

            int count = 0;
            int otherCount = 0;
            int i = 0;

            while (i < width) {
                StringBuilder listR = new StringBuilder("      values: ['");
                StringBuilder listG = new StringBuilder("      values: ['");
                StringBuilder listB = new StringBuilder("      values: ['");
                if (i < fullSegments*deviation) {
                    for (int d = 0; d < deviation; d++) {
                        for (int j = 0; j < height; j++) {
                            color = new Color(image.getRGB(i,j));
                            listR.append(color.getRed() + "', '");
                            listG.append(color.getGreen() + "', '");
                            listB.append(color.getBlue() + "', '");
                        }
                        i++;
                    }
                    count++;
                } else if (i >= fullSegments*deviation && i < width) {
                    while (i < width) {
                        for (int j = 0; j < height; j++) {
                            color = new Color(image.getRGB(i,j));
                            listR.append(color.getRed() + "', '");
                            listG.append(color.getGreen() + "', '");
                            listB.append(color.getBlue() + "', '");
                        }
                        i++;
                    }
                    otherCount++;
                }
                
                listR.delete(listR.length()-3, listR.length());
                listG.delete(listG.length()-3, listG.length());
                listB.delete(listB.length()-3, listB.length());
                listR.append("]");
                listG.append("]");
                listB.append("]");

                writer.write("    {"); writer.newLine();
                writer.write("      latex: 'R_{" + (count+otherCount) + "}',"); writer.newLine();
                writer.write("      hidden: true,"); writer.newLine();
                writer.write(listR.toString()); writer.newLine();
                writer.write("    },"); writer.newLine();

                writer.write("    {"); writer.newLine();
                writer.write("      latex: 'G_{" + (count+otherCount) + "}',"); writer.newLine();
                writer.write("      hidden: true,"); writer.newLine();
                writer.write(listG.toString()); writer.newLine();
                writer.write("    },"); writer.newLine();

                writer.write("    {"); writer.newLine();
                writer.write("      latex: 'B_{" + (count+otherCount) + "}',"); writer.newLine();
                writer.write("      hidden: true,"); writer.newLine();
                writer.write(listB.toString()); writer.newLine();
                writer.write("    }"); 
                
                if(i < width) {
                    writer.write(",");
                }
                writer.newLine();
            }

            writer.write("  ]"); writer.newLine();
            writer.write("});"); writer.newLine();

            //writes a color and drawing expression for each segment;
            i = 1;
            while (i < count + 1) {
                writer.write("Calc.setExpression({id: 'C_" + i + "', latex: 'C_{" + i + "}= rgb (R_{" + i + "},G_{" + i + "},B_{" + i + "})'})"); writer.newLine();
                writer.write("Calc.setExpression({id: 'p_" + i + "', latex: '(w+" + ((i-1)*deviation) + ",h) for h=[" + height + "...1], w=[1..." + deviation + "]', color: 'Calc.colors.C_" + i + "'})"); writer.newLine();
                i++;
            }
            if (otherCount > 0) {
                writer.write("Calc.setExpression({id: 'C_" + (i+1) + "', latex: 'C_{" + (i+1) + "}= rgb (R_{" + (i+1) + "},G_{" + (i+1) + "},B_{" + (i+1) + "})'})"); writer.newLine();
                writer.write("Calc.setExpression({id: 'p_" + (i+1) + "', latex: '(w+" + ((i-1)*deviation) + ",h) for h=[" + height + "...1], w=[1..." + rowOverflow + "]', color: 'Calc.colors.C_" + (i+1) + "'})"); writer.newLine();
            }

            writer.close();
            System.out.println("Alright bro everything is done writing...");
            
        } catch (IOException e) {
            throw new IllegalArgumentException("I still have no idea what IOException actually refers to...");
        }

        return;
    }

    /****************/
    // private methods
    /****************/

    //checks to see if an image is loaded. Should be called in every operation except, well, the image loader. duh.
    private void loaded() {
        if (!imageIsSet) {
            throw new IllegalCallerException("You forgot to load the image you dummy.");
        }
    }
    //checks to see if a given file object actually exists
    private boolean setImageFile() {

        String[] types =  {".jpg", ".jpeg", ".png"};
        File[] matches = libFolder.listFiles(file -> {
            if (!file.isFile()) return false;
            String name = file.getName().toLowerCase();
            for (String type : types) {
                if (name.equals(imageName.toLowerCase() + type)) {
                    return true;
                }
            }
            return false;
        });

        if (matches != null && matches.length > 0) {
            imageFile = matches[0];
            return true;
        }

        return false;
    }

}
