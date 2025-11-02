package chat.client;

import java.util.Scanner;

public class ChatClientMain {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== Client de Chat RMI ===");
        System.out.print("Entrez votre nom d'utilisateur: ");
        String username = scanner.nextLine().trim();

        if (username.isEmpty()) {
            System.out.println("Le nom d'utilisateur ne peut pas être vide!");
            return;
        }

        try {
            ChatClientImpl client = new ChatClientImpl(username);
            client.start();
        } catch (Exception e) {
            System.err.println("Erreur démarrage client: " + e.getMessage());
            e.printStackTrace();
        }
    }
}