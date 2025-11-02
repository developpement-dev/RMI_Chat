package chat.client;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;
import java.util.Scanner;

public interface ChatClient extends Remote {
    void receiveMessage(String fromUser,String username) throws RemoteException;
    void receivePrivateMessage(String fromUser, String message) throws RemoteException;
    void updateUserList(List<String> users) throws RemoteException;
    void receiveSystemMessage( String message) throws RemoteException;
    String getUsername() throws RemoteException;

}
