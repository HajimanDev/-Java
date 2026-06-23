import java.io.*;
import java.net.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class ChatServer {
    private static final int PORT = 12345;
    private static final String[] CHANNELS = {"general", "technology", "random"};
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final int HISTORY_DAYS = 3;

    private static Map<String, String> users = new HashMap<>();
    private static Map<String, PrintWriter> userWriters = new HashMap<>();
    private static Map<String, String> userChannels = new HashMap<>();
    private static Map<String, List<PrintWriter>> channelMembers = new HashMap<>();
    private static Map<String, List<String>> channelHistory = new HashMap<>();
    private static Map<String, List<String>> privateHistory = new HashMap<>();

    public static void main(String[] args) {
        System.out.println("Чат-сервер запущен на порту " + PORT);

        for (String channel : CHANNELS) {
            channelMembers.put(channel, new ArrayList<>());
            channelHistory.put(channel, new ArrayList<>());
            loadChannelHistory(channel);
        }

        loadUsers();
        loadAllPrivateHistory();

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Сервер запущен!");
            while (true) {
                new ClientHandler(serverSocket.accept()).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void loadChannelHistory(String channel) {
        File file = new File("channel_" + channel + ".log");
        if (!file.exists()) {
            System.out.println("Создан файл: channel_" + channel + ".log");
            return;
        }

        LocalDateTime threeDaysAgo = LocalDateTime.now().minus(HISTORY_DAYS, ChronoUnit.DAYS);
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                if (isMessageWithinDays(line, threeDaysAgo)) {
                    channelHistory.get(channel).add(line);
                }
            }
            System.out.println("Загружено " + channelHistory.get(channel).size() + " сообщений для канала " + channel);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void saveChannelMessage(String channel, String message) {
        channelHistory.get(channel).add(message);

        try (FileWriter fw = new FileWriter("channel_" + channel + ".log", true);
             BufferedWriter bw = new BufferedWriter(fw);
             PrintWriter out = new PrintWriter(bw)) {
            out.println(message);
            System.out.println("Сохранено в файл channel_" + channel + ".log: " + message);
        } catch (IOException e) {
            System.err.println("Ошибка сохранения в файл: " + e.getMessage());
        }
    }

    private static boolean isMessageWithinDays(String message, LocalDateTime threeDaysAgo) {
        try {
            if (message.length() >= 19) {
                String datePart = message.substring(1, 20);
                LocalDateTime msgTime = LocalDateTime.parse(datePart, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                return msgTime.isAfter(threeDaysAgo);
            }
        } catch (Exception e) {}
        return true;
    }

    private static void loadUsers() {
        File file = new File("users.txt");
        if (file.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = br.readLine()) != null) {
                    String[] parts = line.split(":", 2);
                    if (parts.length == 2) users.put(parts[0], parts[1]);
                }
                System.out.println("Загружено " + users.size() + " пользователей");
            } catch (IOException e) {}
        }
    }

    private static void saveUser(String username, String password) {
        try (FileWriter fw = new FileWriter("users.txt", true)) {
            fw.write(username + ":" + password + "\n");
        } catch (IOException e) {}
    }

    private static void loadAllPrivateHistory() {
        File dir = new File(".");
        File[] files = dir.listFiles((d, name) -> name.startsWith("private_") && name.endsWith(".log"));
        if (files == null) return;

        LocalDateTime threeDaysAgo = LocalDateTime.now().minus(HISTORY_DAYS, ChronoUnit.DAYS);
        for (File file : files) {
            String key = file.getName().replace("private_", "").replace(".log", "");
            List<String> history = new ArrayList<>();
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = br.readLine()) != null) {
                    if (isMessageWithinDays(line, threeDaysAgo)) {
                        history.add(line);
                    }
                }
                privateHistory.put(key, history);
            } catch (IOException e) {}
        }
    }

    private static void savePrivateMessage(String from, String to, String message) {
        String key = getPrivateKey(from, to);
        privateHistory.computeIfAbsent(key, k -> new ArrayList<>()).add(message);
        try (FileWriter fw = new FileWriter("private_" + key + ".log", true)) {
            fw.write(message + "\n");
        } catch (IOException e) {}
    }

    private static String getPrivateKey(String user1, String user2) {
        return user1.compareTo(user2) < 0 ? user1 + "_" + user2 : user2 + "_" + user1;
    }

    private static void broadcastToChannel(String channel, String message, PrintWriter sender) {
        for (PrintWriter writer : channelMembers.get(channel)) {
            if (writer != sender) {
                writer.println(message);
            }
        }
    }

    static class ClientHandler extends Thread {
        private Socket socket;
        private BufferedReader in;
        private PrintWriter out;
        private String username;
        private String currentChannel;

        public ClientHandler(Socket socket) { this.socket = socket; }

        public void run() {
            try {
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);

                out.println("AUTH_REQUIRED");
                String choice = in.readLine();

                if ("1".equals(choice)) {
                    String name = in.readLine();
                    String pass = in.readLine();
                    if (users.containsKey(name) && users.get(name).equals(pass)) {
                        username = name;
                        out.println("SUCCESS");
                        System.out.println(username + " вошёл");
                    } else {
                        out.println("FAILED");
                        socket.close();
                        return;
                    }
                } else if ("2".equals(choice)) {
                    String name = in.readLine();
                    String pass = in.readLine();
                    if (users.containsKey(name)) {
                        out.println("FAILED");
                        socket.close();
                        return;
                    }
                    users.put(name, pass);
                    saveUser(name, pass);
                    username = name;
                    out.println("SUCCESS");
                    System.out.println(username + " зарегистрирован");
                } else {
                    socket.close();
                    return;
                }

                userWriters.put(username, out);

                out.println("CHANNELS:" + String.join(",", CHANNELS));
                currentChannel = in.readLine();
                System.out.println(username + " выбрал " + currentChannel);

                if (!channelMembers.containsKey(currentChannel)) {
                    channelMembers.put(currentChannel, new ArrayList<>());
                }
                channelMembers.get(currentChannel).add(out);
                userChannels.put(username, currentChannel);

                sendChannelHistory();

                broadcastToChannel(currentChannel, "*** " + username + " присоединился к чату ***", out);
                out.println("READY");

                String message;
                while ((message = in.readLine()) != null) {
                    System.out.println("[" + username + "]: " + message);

                    if (message.equals("/quit")) break;
                    else if (message.equals("/users")) {
                        out.println("Онлайн: " + userWriters.keySet());
                    } else if (message.startsWith("/join ")) {
                        String newChannel = message.substring(6);
                        if (Arrays.asList(CHANNELS).contains(newChannel)) {
                            channelMembers.get(currentChannel).remove(out);
                            currentChannel = newChannel;
                            channelMembers.get(currentChannel).add(out);
                            userChannels.put(username, currentChannel);
                            out.println("Переключено на " + currentChannel);
                            sendChannelHistory();
                            broadcastToChannel(currentChannel, "*** " + username + " присоединился к каналу ***", out);
                        } else {
                            out.println("Ошибка: нет такого канала");
                        }
                    } else if (message.startsWith("/msg ")) {
                        String[] parts = message.split(" ", 3);
                        if (parts.length == 3) {
                            String target = parts[1];
                            String privateMsg = parts[2];
                            PrintWriter targetOut = userWriters.get(target);
                            if (targetOut != null) {
                                String formatted = "[" + LocalDateTime.now().format(TIME_FORMATTER) + "] [Лично от " + username + "]: " + privateMsg;
                                targetOut.println(formatted);
                                out.println("[" + LocalDateTime.now().format(TIME_FORMATTER) + "] [Лично для " + target + "]: " + privateMsg);
                                savePrivateMessage(username, target, formatted);
                            } else {
                                out.println("Пользователь " + target + " не в сети");
                            }
                        }
                    } else if (!message.trim().isEmpty()) {
                        String formattedMsg = "[" + LocalDateTime.now().format(TIME_FORMATTER) + "] " + username + ": " + message;
                        System.out.println("СОХРАНЯЕМ СООБЩЕНИЕ: " + formattedMsg);
                        saveChannelMessage(currentChannel, formattedMsg);
                        broadcastToChannel(currentChannel, formattedMsg, out);
                    }
                }

            } catch (IOException e) {
                System.out.println(username + " отключился");
            } finally {
                if (username != null) {
                    userWriters.remove(username);
                    if (currentChannel != null && channelMembers.containsKey(currentChannel)) {
                        channelMembers.get(currentChannel).remove(out);
                        broadcastToChannel(currentChannel, "*** " + username + " покинул чат ***", null);
                    }
                }
                try { socket.close(); } catch (IOException e) {}
            }
        }

        private void sendChannelHistory() {
            List<String> history = channelHistory.get(currentChannel);
            out.println("HISTORY_START");
            if (history.isEmpty()) {
                out.println("(Нет сообщений за последние 3 дня)");
            } else {
                for (String msg : history) {
                    out.println(msg);
                }
            }
            out.println("HISTORY_END");
        }
    }
}