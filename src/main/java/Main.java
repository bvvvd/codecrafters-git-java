import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.zip.InflaterInputStream;

public class Main {
    public static void main(String[] args) {
        // You can use print statements as follows for debugging, they'll be visible when running tests.
        System.err.println("Logs from your program will appear here!");

        // Uncomment this block to pass the first stage

        final String command = args[0];

        switch (command) {
            case "init" -> {
                final File root = new File(".git");
                new File(root, "objects").mkdirs();
                new File(root, "refs").mkdirs();
                final File head = new File(root, "HEAD");

                try {
                    head.createNewFile();
                    Files.write(head.toPath(), "ref: refs/heads/main\n".getBytes());
                    System.out.println("Initialized git directory");
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
            case "cat-file" -> {
                if (args.length < 3 || !args[1].equalsIgnoreCase("-p")) {
                    System.out.println("incorrect command" + Arrays.toString(args));
                }
                String hash = args[2];
                try {
                    FileInputStream inputStream = new FileInputStream(".git/objects/%s/%s".formatted(hash.substring(0, 2), hash.substring(2)));
                    InflaterInputStream inflaterInputStream = new InflaterInputStream(inputStream);
                    inflaterInputStream.skip(5);
                    while (true) {
                        if (inflaterInputStream.read() == 0x00) break;
                    }
                    inflaterInputStream.transferTo(System.out);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
            default -> System.out.println("Unknown command: " + command);
        }
    }
}
