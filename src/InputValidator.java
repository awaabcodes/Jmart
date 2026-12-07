import java.util.InputMismatchException;
import java.util.Scanner;

public class InputValidator {
    Scanner scanner = new Scanner(System.in);

    public int getSafeInt(String prompt){
        while(true){
            System.out.println(prompt);
            try{
                return scanner.nextInt();
            }
            catch(InputMismatchException e){
                System.out.println("Error!Enter a number please");
                scanner.next();
            }
        }
    }
    public double getSafeDouble(String prompt){
        while(true){
            System.out.println(prompt);
            try{
                return scanner.nextDouble();
            }
            catch(InputMismatchException e){
                System.out.println("Error!Enter a Valid Amount");
                scanner.next();
            }
        }
    }
}
