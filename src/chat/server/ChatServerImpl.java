package chat.server;

import chat.common.ChatService;
import chat.client.ChatClient;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class ChatServerImpl extends UnicastRemoteObject implements ChatService {

    private final Map<String, ChatClient> connectedUsers;
    private final Set<String> activeUsers;

    public ChatServerImpl() throws RemoteException {
        super();
        this.connectedUsers = new ConcurrentHashMap<>();
        this.activeUsers = Collections.synchronizedSet(new HashSet<>());
    }

    @Override
    public boolean connect(String username, ChatClient client) throws RemoteException {
        synchronized (activeUsers) {
            if (activeUsers.contains(username)) {
                return false;
            }

            activeUsers.add(username);
            connectedUsers.put(username, client);
            broadcastSystemMessage(username + " a rejoint le chat");
            updateAllUserLists();

            System.out.println("Utilisateur connecté: " + username);
            return true;
        }
    }

    @Override
    public void disconnect(String username) throws RemoteException {
        synchronized (activeUsers) {
            activeUsers.remove(username);
            connectedUsers.remove(username);
            broadcastSystemMessage(username + " a quitté le chat");
            updateAllUserLists();
            System.out.println("Utilisateur déconnecté: " + username);
        }
    }

    @Override
    public void broadcastMessage(String username, String message) throws RemoteException {
        String formattedMessage = "[" + username + "]: " + message;
        System.out.println("Message diffusé: " + formattedMessage);

        for (Map.Entry<String, ChatClient> entry : connectedUsers.entrySet()) {
            try {
                if (!entry.getKey().equals(username)) {
                    entry.getValue().receiveMessage(username, message);
                }
            } catch (RemoteException e) {
                System.err.println("Erreur lors de l'envoi à " + entry.getKey());
                activeUsers.remove(entry.getKey());
                connectedUsers.remove(entry.getKey());
            }
        }
    }

    @Override
    public void sendPriveMessage(String fromUser, String toUser, String message) throws RemoteException {

    }

    @Override
    public List<String> getConnectUsers() throws RemoteException {
        return List.of();
    }

    @Override
    public void sendPrivateMessage(String fromUser, String toUser, String message) throws RemoteException {
        if (!activeUsers.contains(toUser)) {
            ChatClient sender = connectedUsers.get(fromUser);
            if (sender != null) {
                sender.receiveSystemMessage("Utilisateur " + toUser + " n'est pas connecté");
            }
            return;
        }

        ChatClient receiver = connectedUsers.get(toUser);
        if (receiver != null) {
            try {
                receiver.receivePrivateMessage(fromUser, message);
                System.out.println("Message privé de " + fromUser + " à " + toUser);
            } catch (RemoteException e) {
                System.err.println("Erreur message privé: " + e.getMessage());
            }
        }
    }

    @Override
    public List<String> getConnectedUsers() throws RemoteException {
        return new ArrayList<>(activeUsers);
    }

    @Override
    public boolean isUserConnected(String username) throws RemoteException {
        return activeUsers.contains(username);
    }

    private void broadcastSystemMessage(String message) throws RemoteException {
        for (Map.Entry<String, ChatClient> entry : connectedUsers.entrySet()) {
            try {
                entry.getValue().receiveSystemMessage(message);
            } catch (RemoteException e) {
                System.err.println("Erreur message système: " + e.getMessage());
            }
        }
    }

    private void updateAllUserLists() throws RemoteException {
        List<String> users = getConnectedUsers();
        for (Map.Entry<String, ChatClient> entry : connectedUsers.entrySet()) {
            try {
                entry.getValue().updateUserList(users);
            } catch (RemoteException e) {
                System.err.println("Erreur mise à jour liste: " + e.getMessage());
            }
        }
    }
}