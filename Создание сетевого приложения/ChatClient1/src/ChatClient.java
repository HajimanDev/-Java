import java.io.*;
import java.net.*;

public class ChatClient {
    private static final String SERVER_ADDRESS = "localhost";
    private static final int SERVER_PORT = 12345;

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private BufferedReader console;

    public static void main(String[] args) {
        new ChatClient().start();
    }

    public void start() {
        try {
            socket = new Socket(SERVER_ADDRESS, SERVER_PORT);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);
            console = new BufferedReader(new InputStreamReader(System.in));

            System.out.println("=== ЧАТ ===");
            System.out.println("1 - Вход");
            System.out.println("2 - Регистрация");
            System.out.print("Выберите: ");
            String choice = console.readLine();
            out.println(choice);

            System.out.print("Имя: ");
            out.println(console.readLine());
            System.out.print("Пароль: ");
            out.println(console.readLine());

            String response = in.readLine();
            if (!"SUCCESS".equals(response)) {
                System.out.println("Ошибка!");
                return;
            }
            System.out.println("Успешно!");

            String channelsLine = in.readLine();
            String[] channels = channelsLine.substring(9).split(",");
            System.out.println("\nКаналы:");
            for (int i = 0; i < channels.length; i++) {
                System.out.println((i+1) + ". " + channels[i]);
            }
            System.out.print("Выберите: ");
            int ch = Integer.parseInt(console.readLine());
            out.println(channels[ch-1]);

            // Получение истории
            String line;
            while ((line = in.readLine()) != null) {
                if (line.equals("HISTORY_START")) {
                    System.out.println("\n=== История ===");
                } else if (line.equals("HISTORY_END")) {
                    System.out.println("=== Конец истории ===\n");
                } else if (line.equals("READY")) {
                    break;
                } else {
                    System.out.println(line);
                }
            }

            Thread receiver = new Thread(() -> {
                try {
                    String msg;
                    while ((msg = in.readLine()) != null) {
                        System.out.println(msg);
                    }
                } catch (IOException e) {}
            });
            receiver.setDaemon(true);
            receiver.start();

            System.out.println("=== ЧАТ АКТИВЕН ===");
            System.out.println("Введите сообщение (или /quit для выхода)");
            System.out.println("Команды: /users, /join <канал>, /msg <имя> <текст>");
            System.out.println("----------------------------------------");

            String input;
            while ((input = console.readLine()) != null) {
                out.println(input);
                if (input.equals("/quit")) break;
            }

        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        } finally {
            try { socket.close(); } catch (Exception e) {}
        }
    }
}