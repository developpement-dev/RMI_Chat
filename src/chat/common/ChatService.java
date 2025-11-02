package chat.common;

import chat.client.ChatClient;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface ChatService extends Remote {
    boolean connect(String username, ChatClient client) throws RemoteException;
    void disconnect(String username) throws RemoteException;
    void broadcastMessage(String username, String message) throws RemoteException;
    void sendPriveMessage(String   fromUser, String toUser, String message) throws RemoteException;
    List<String>getConnectUsers() throws RemoteException;

    void sendPrivateMessage(String fromUser, String toUser, String message) throws RemoteException;

    List<String> getConnectedUsers() throws RemoteException;

    boolean isUserConnected(String username) throws RemoteException;

}
