package chat.client;

import chat.common.ChatService;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;
import java.util.Scanner;

public class ChatClientImpl extends UnicastRemoteObject implements ChatClient {

    private final String username;
    private ChatService chatService;
    private boolean connected;
    private Scanner scanner;

    public ChatClientImpl(String username) throws RemoteException {
        super();
        this.username = username;
        this.connected = false;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        try {
            // Connexion au service RMI
            chatService = (ChatService) java.rmi.Naming.lookup("rmi://localhost/ChatService");

            if (chatService.connect(username, this)) {
                connected = true;
                System.out.println("✓ Connecté au serveur de chat!");
                showHelp();
                readUserInput();
            } else {
                System.out.println("✗ Échec de connexion. Nom d'utilisateur déjà utilisé.");
            }

        } catch (Exception e) {
            System.err.println("Erreur client: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void showHelp() {
        System.out.println("\nCommandes disponibles:");
        System.out.println("  message          - Envoyer un message à tous");
        System.out.println("  @user message    - Message privé");
        System.out.println("  /users           - Liste des utilisateurs");
        System.out.println("  /quit            - Quitter");
        System.out.println("----------------------------------------");
    }

    private void readUserInput() {
        while (connected && scanner.hasNextLine()) {
            String input = scanner.nextLine().trim();

            if (input.equalsIgnoreCase("/quit")) {
                disconnect();
                break;
            } else if (input.equalsIgnoreCase("/users")) {
                displayConnectedUsers();
            } else if (input.startsWith("@")) {
                handlePrivateMessage(input);
            } else if (!input.isEmpty()) {
                sendMessage(input);
            }
        }
    }

    private void handlePrivateMessage(String input) {
        int spaceIndex = input.indexOf(' ');
        if (spaceIndex > 1) {
            String toUser = input.substring(1, spaceIndex);
            String message = input.substring(spaceIndex + 1);
            sendPrivateMessage(toUser, message);
        } else {
            System.out.println("Format: @utilisateur message");
        }
    }

    private void sendMessage(String message) {
        try {
            chatService.broadcastMessage(username, message);
        } catch (RemoteException e) {
            System.err.println("Erreur envoi message: " + e.getMessage());
        }
    }

    private void sendPrivateMessage(String toUser, String message) {
        try {
            chatService.sendPrivateMessage(username, toUser, message);
        } catch (RemoteException e) {
            System.err.println("Erreur message privé: " + e.getMessage());
        }
    }

    private void displayConnectedUsers() {
        try {
            List<String> users = chatService.getConnectedUsers();
            System.out.println("\n--- Utilisateurs connectés (" + users.size() + ") ---");
            for (String user : users) {
                System.out.println("• " + user);
            }
            System.out.println("----------------------------------------");
        } catch (RemoteException e) {
            System.err.println("Erreur liste utilisateurs: " + e.getMessage());
        }
    }

    private void disconnect() {
        try {
            if (connected) {
                chatService.disconnect(username);
                connected = false;
            }
        } catch (RemoteException e) {
            System.err.println("Erreur déconnexion: " + e.getMessage());
        }
        System.out.println("Déconnecté. Au revoir!");
    }

    // Méthodes de l'interface ChatClient
    @Override
    public void receiveMessage(String fromUser, String message) throws RemoteException {
        System.out.println(fromUser + ": " + message);
    }

    @Override
    public void receivePrivateMessage(String fromUser, String message) throws RemoteException {
        System.out.println("🔒 [PRIVÉ de " + fromUser + "]: " + message);
    }

    @Override
    public void updateUserList(List<String> users) throws RemoteException {
        // Peut être utilisé pour une interface graphique
    }

    @Override
    public void receiveSystemMessage(String message) throws RemoteException {
        System.out.println("💡 " + message);
    }

    @Override
    public String getUsername() throws RemoteException {
        return username;
    }
}