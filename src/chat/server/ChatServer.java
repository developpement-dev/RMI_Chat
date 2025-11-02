package chat.server;

import chat.common.ChatService;
import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;

public class ChatServer {

    public static void main(String[] args) {
        try {
            LocateRegistry.createRegistry(1099);
            System.out.println("✅ Registre RMI créé sur le port 1099");

            ChatService chatService = new ChatServerImpl();

            Naming.rebind("rmi://localhost/ChatService", chatService);

            System.out.println(" Serveur de chat RMI démarré avec succès!");
            System.out.println(" Service enregistré sous: rmi://localhost/ChatService");
            System.out.println(" En attente de connexions clients...");
            System.out.println("----------------------------------------");

        } catch (Exception e) {
            System.err.println("❌ Erreur du serveur: " + e.getMessage());
            e.printStackTrace();

            // Gestion spécifique des erreurs courantes
            if (e instanceof java.rmi.ConnectException) {
                System.err.println("Problème de connexion RMI - vérifiez que le port 1099 est disponible");
            } else if (e instanceof java.net.MalformedURLException) {
                System.err.println("Erreur d'URL - l'URL RMI doit être en minuscules: rmi://localhost/ChatService");
            }
        }
    }
}