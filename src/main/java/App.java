
import cli.BackupCommand;
import io.github.cdimascio.dotenv.Dotenv;
import picocli.CommandLine;

public class App {

    public static void main(String[] args) {
        int exitCode = new CommandLine(new BackupCommand()).execute(args);
        System.exit(exitCode);
    }
}


