import java.util.Scanner;

public class Calculator {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("🧮 Java Container Calculator");
        System.out.println("============================");
        printSystemInfo();
        System.out.println();
        
        while (true) {
            try {
                System.out.print("Enter first number (or 'quit' to exit): ");
                String input = scanner.nextLine().trim();
                
                if (input.equalsIgnoreCase("quit") || input.equalsIgnoreCase("exit")) {
                    System.out.println("👋 Calculator shutting down...");
                    break;
                }
                
                double num1 = Double.parseDouble(input);
                
                System.out.print("Enter operator (+, -, *, /, %, ^): ");
                String operator = scanner.nextLine().trim();
                
                System.out.print("Enter second number: ");
                double num2 = Double.parseDouble(scanner.nextLine().trim());
                
                double result = calculate(num1, num2, operator);
                System.out.println("📊 Result: " + formatResult(result));
                System.out.println();
                
            } catch (NumberFormatException e) {
                System.out.println("❌ Invalid number format. Please enter a valid number.");
                System.out.println();
            } catch (ArithmeticException e) {
                System.out.println("❌ " + e.getMessage());
                System.out.println();
            } catch (Exception e) {
                System.out.println("❌ Error: " + e.getMessage());
                System.out.println();
            }
        }
        
        scanner.close();
        System.out.println("✅ Calculator session ended");
    }
    
    private static void printSystemInfo() {
        System.out.println("📊 Container Information:");
        System.out.println("- Java Version: " + System.getProperty("java.version"));
        System.out.println("- OS: " + System.getProperty("os.name"));
        System.out.println("- Architecture: " + System.getProperty("os.arch"));
        System.out.println("- Available Memory: " + Runtime.getRuntime().maxMemory() / 1024 / 1024 + " MB");
        
        String containerEnv = System.getenv("CONTAINER_ENV");
        if (containerEnv != null) {
            System.out.println("- Environment: " + containerEnv);
        }
    }
    
    private static double calculate(double num1, double num2, String operator) {
        switch (operator) {
            case "+":
                return num1 + num2;
            case "-":
                return num1 - num2;
            case "*":
                return num1 * num2;
            case "/":
                if (num2 == 0) {
                    throw new ArithmeticException("Division by zero is not allowed");
                }
                return num1 / num2;
            case "%":
                if (num2 == 0) {
                    throw new ArithmeticException("Modulo by zero is not allowed");
                }
                return num1 % num2;
            case "^":
                return Math.pow(num1, num2);
            default:
                throw new IllegalArgumentException("Invalid operator: " + operator + ". Use +, -, *, /, %, ^");
        }
    }
    
    private static String formatResult(double result) {
        if (result == (long) result) {
            return String.format("%.0f", result);
        } else {
            return String.format("%.4f", result);
        }
    }
}
