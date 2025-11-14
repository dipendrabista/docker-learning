public class HelloWorld {
    public static void main(String[] args) {
        System.out.println("🚀 Hello from Java Container!");
        System.out.println("=================================");
        System.out.println("📊 System Information:");
        System.out.println("- Java Version: " + System.getProperty("java.version"));
        System.out.println("- JVM Vendor: " + System.getProperty("java.vendor"));
        System.out.println("- OS: " + System.getProperty("os.name"));
        System.out.println("- Architecture: " + System.getProperty("os.arch"));
        System.out.println("- Available Processors: " + Runtime.getRuntime().availableProcessors());
        System.out.println("- Max Memory: " + Runtime.getRuntime().maxMemory() / 1024 / 1024 + " MB");
        System.out.println("=================================");
        
        // Check if running in container
        String containerEnv = System.getenv("CONTAINER_ENV");
        if (containerEnv != null) {
            System.out.println("🐳 Running in Docker Container: " + containerEnv);
        } else {
            System.out.println("💻 Running on Local Machine");
        }
        
        // Keep container running if requested
        if (args.length > 0 && args[0].equals("--keep-alive")) {
            System.out.println("⏰ Keeping container alive for 5 minutes...");
            try {
                Thread.sleep(300000); // 5 minutes
            } catch (InterruptedException e) {
                System.out.println("⛔ Application interrupted");
            }
        }
        
        System.out.println("✅ Java Container Example Complete!");
    }
}
