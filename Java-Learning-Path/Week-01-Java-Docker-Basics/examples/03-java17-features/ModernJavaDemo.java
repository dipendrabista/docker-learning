// Modern Java 17+ Features Demo
import java.util.*;
import java.util.stream.Collectors;

// Records - Immutable data carriers
public record Person(String name, int age, String email) {
    // Compact constructor for validation
    public Person {
        if (age < 0) {
            throw new IllegalArgumentException("Age cannot be negative");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Invalid email");
        }
    }
    
    // Custom method
    public boolean isAdult() {
        return age >= 18;
    }
    
    // Static factory method
    public static Person createChild(String name, int age) {
        return new Person(name, age, "child@family.com");
    }
}

// Sealed class - Restricted inheritance
public sealed class Shape permits Circle, Rectangle, Triangle {
    protected final String color;
    
    public Shape(String color) {
        this.color = color;
    }
    
    public abstract double area();
}

final class Circle extends Shape {
    private final double radius;
    
    public Circle(String color, double radius) {
        super(color);
        this.radius = radius;
    }
    
    @Override
    public double area() {
        return Math.PI * radius * radius;
    }
}

final class Rectangle extends Shape {
    private final double width, height;
    
    public Rectangle(String color, double width, double height) {
        super(color);
        this.width = width;
        this.height = height;
    }
    
    @Override
    public double area() {
        return width * height;
    }
}

final class Triangle extends Shape {
    private final double base, height;
    
    public Triangle(String color, double base, double height) {
        super(color);
        this.base = base;
        this.height = height;
    }
    
    @Override
    public double area() {
        return 0.5 * base * height;
    }
}

public class ModernJavaDemo {
    public static void main(String[] args) {
        System.out.println("🚀 Modern Java 17+ Features Demo");
        System.out.println("=================================");
        
        // Records Demo
        recordsDemo();
        
        // Pattern Matching Demo
        patternMatchingDemo();
        
        // Sealed Classes Demo
        sealedClassesDemo();
        
        // Text Blocks Demo
        textBlocksDemo();
        
        // Switch Expressions Demo
        switchExpressionsDemo();
        
        // Stream API Enhancements
        streamEnhancementsDemo();
        
        System.out.println("✅ Modern Java features demo completed!");
    }
    
    private static void recordsDemo() {
        System.out.println("\n📋 Records Demo:");
        
        // Creating records
        Person person1 = new Person("John Doe", 25, "john@example.com");
        Person person2 = Person.createChild("Jane", 10);
        
        System.out.println("Person 1: " + person1);
        System.out.println("Person 2: " + person2);
        System.out.println("Is Person 1 adult? " + person1.isAdult());
        System.out.println("Is Person 2 adult? " + person2.isAdult());
        
        // Records in collections
        List<Person> people = List.of(
            new Person("Alice", 30, "alice@example.com"),
            new Person("Bob", 15, "bob@example.com"),
            new Person("Charlie", 45, "charlie@example.com")
        );
        
        List<Person> adults = people.stream()
            .filter(Person::isAdult)
            .collect(Collectors.toList());
        
        System.out.println("Adults: " + adults);
    }
    
    private static void patternMatchingDemo() {
        System.out.println("\n🔍 Pattern Matching Demo:");
        
        Object[] objects = {
            "Hello World",
            42,
            new Person("Pattern", 25, "pattern@example.com"),
            List.of(1, 2, 3),
            null
        };
        
        for (Object obj : objects) {
            String result = switch (obj) {
                case null -> "null value";
                case String s -> "String: " + s.toUpperCase();
                case Integer i when i > 0 -> "Positive Integer: " + i;
                case Integer i -> "Non-positive Integer: " + i;
                case Person(var name, var age, var email) -> 
                    "Person: " + name + " (age: " + age + ")";
                case List<?> list -> "List with " + list.size() + " elements";
                default -> "Unknown type: " + obj.getClass().getSimpleName();
            };
            System.out.println(result);
        }
    }
    
    private static void sealedClassesDemo() {
        System.out.println("\n🔒 Sealed Classes Demo:");
        
        List<Shape> shapes = List.of(
            new Circle("Red", 5.0),
            new Rectangle("Blue", 4.0, 6.0),
            new Triangle("Green", 3.0, 4.0)
        );
        
        for (Shape shape : shapes) {
            String description = switch (shape) {
                case Circle c -> "Circle with radius " + c.radius + ", area: " + c.area();
                case Rectangle r -> "Rectangle " + r.width + "x" + r.height + ", area: " + r.area();
                case Triangle t -> "Triangle with base " + t.base + ", area: " + t.area();
            };
            System.out.println(shape.color + " " + description);
        }
    }
    
    private static void textBlocksDemo() {
        System.out.println("\n📝 Text Blocks Demo:");
        
        // Text block for JSON
        String json = """
            {
                "name": "John Doe",
                "age": 30,
                "email": "john@example.com",
                "address": {
                    "street": "123 Main St",
                    "city": "New York",
                    "country": "USA"
                }
            }
            """;
        
        System.out.println("JSON Text Block:");
        System.out.println(json);
        
        // Text block for SQL
        String sql = """
            SELECT u.name, u.email, p.title
            FROM users u
            JOIN posts p ON u.id = p.user_id
            WHERE u.active = true
            AND p.published_date > '2023-01-01'
            ORDER BY p.published_date DESC
            LIMIT 10
            """;
        
        System.out.println("SQL Text Block:");
        System.out.println(sql);
        
        // Text block for HTML
        String html = """
            <div class="user-card">
                <h2>%s</h2>
                <p>Age: %d</p>
                <p>Email: %s</p>
            </div>
            """.formatted("John Doe", 30, "john@example.com");
        
        System.out.println("HTML Text Block:");
        System.out.println(html);
    }
    
    private static void switchExpressionsDemo() {
        System.out.println("\n🔄 Switch Expressions Demo:");
        
        // Traditional switch vs modern switch expression
        String[] days = {"MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY"};
        
        for (String day : days) {
            String dayType = switch (day) {
                case "MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY" -> "Weekday";
                case "SATURDAY", "SUNDAY" -> "Weekend";
                default -> "Unknown";
            };
            
            int workHours = switch (day) {
                case "MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY" -> 8;
                case "SATURDAY" -> 4;
                case "SUNDAY" -> 0;
                default -> throw new IllegalArgumentException("Invalid day: " + day);
            };
            
            System.out.println(day + " is a " + dayType + " with " + workHours + " work hours");
        }
    }
    
    private static void streamEnhancementsDemo() {
        System.out.println("\n🌊 Stream API Enhancements Demo:");
        
        List<String> names = List.of("Alice", "Bob", "Charlie", "David", "Eve", "Frank");
        
        // takeWhile and dropWhile
        System.out.println("Names starting with A-C:");
        names.stream()
            .takeWhile(name -> name.compareTo("D") < 0)
            .forEach(System.out::println);
        
        System.out.println("Names starting from D:");
        names.stream()
            .dropWhile(name -> name.compareTo("D") < 0)
            .forEach(System.out::println);
        
        // Stream.iterate with predicate
        System.out.println("Even numbers less than 20:");
        Stream.iterate(0, n -> n < 20, n -> n + 2)
            .forEach(System.out::println);
        
        // Collectors.teeing (Java 12+)
        List<Integer> numbers = List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
        
        var stats = numbers.stream()
            .collect(Collectors.teeing(
                Collectors.summingInt(Integer::intValue),
                Collectors.averagingInt(Integer::intValue),
                (sum, avg) -> "Sum: " + sum + ", Average: " + avg
            ));
        
        System.out.println("Number statistics: " + stats);
        
        // Optional enhancements
        Optional<String> optional = Optional.of("Hello World");
        optional.ifPresentOrElse(
            value -> System.out.println("Value present: " + value),
            () -> System.out.println("No value present")
        );
        
        // Stream from Optional
        optional.stream()
            .map(String::toUpperCase)
            .forEach(System.out::println);
    }
}
