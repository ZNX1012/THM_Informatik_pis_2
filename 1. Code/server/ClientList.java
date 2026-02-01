package pis.hue2.server;

import java.util.ArrayList;
import java.util.List;

/**
 * ClientList creates a ArrayList of ServerClient objects
 * It contains all ServerClients wich are connected to a Client
 */
public class ClientList {

    private volatile List<ServerClient> sClientList;
    private int clientCount = 0;

    /**
     * Constructor to initialize sClientList with a new ArrayList object
     */
    public ClientList(){
        sClientList = new ArrayList<ServerClient>();
    }

    /**
     * Adds a new ServerClient to the list, increments clientCount
     * @param client ServerClient object
     */
    public synchronized void add(ServerClient client){
        clientCount++;
        sClientList.add(client);
    }

    /**
     * Search and return the ServerClient with a specifil index in the list
     * @param searchFor Index to look for in the list
     * @return ServerClient object
     */
    public synchronized ServerClient get(int searchFor){
        return sClientList.get(searchFor);
    }

    /**
     * Removes a ServerClient from the list
     * @param removeClient ServerClient object
     */
    public synchronized void remove(ServerClient removeClient){
        clientCount--;
        sClientList.remove(removeClient);
    }
    
    /**
     * Getter for clientCount
     * @return clientCount int number of clients
     */
    public synchronized int getClientCount(){
        return clientCount;
    }

    /**
     * Getter for sClientList
     * @return List of ServerClient
     */
    public List<ServerClient> getsClientList(){
        return sClientList;
    }
}
