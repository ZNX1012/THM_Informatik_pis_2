package pis.hue2.server;

import pis.hue2.common.FileList;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Server is used to open the initial socket which the client uses to connect
 * Spawns a new thread for each connecting client
 */
public class Server extends Thread implements Runnable{

    /**
     * Design by contract:
     * 		a) port != null && port is an actually existing port number
     */
    private int port;
    private ServerSocket serverSocket;
    private ClientList clientList;
    private FileList fList;
    private Map<String, List<String>> instructionMap;

    /**
     * Basic constructor, set port to 7979 
     */
    public Server(){
        this.port = 7979;
    }

    /**
     * Advanced constructor, set port to required port number
     * @param port port int number
     */
    public Server(int port){
        this.port = port;
    }

    /**
     * Open new ServerSocket with the set port number
     * Check for new Client connections until ServerSocket is closed
     */
    @Override
    public void run() {
    	try {
    		serverSocket = new ServerSocket(port);
    		clientList = new ClientList();
    		fList = new FileList();
    		instructionMap = new LinkedHashMap<>();
    		initializeFileList();
    		while (!serverSocket.isClosed()){
    			Socket newClientSocket = serverSocket.accept();
    			System.out.println("Accepted connection : " + newClientSocket);

    			ServerClient newServerClient = new ServerClient(newClientSocket, clientList, fList);
    			clientList.add(newServerClient);

    			Thread startClientHandler = new Thread(newServerClient);
    			startClientHandler.start();
    		}
    	}catch(SocketException ex) {
    		
    	}catch (Exception e){
    		e.printStackTrace();
    	}
    }

    /**
     * Initiate stop of the server.
     * Disconnect all clients
     */
    public void serverStop(){
        try{
            if(clientList.getClientCount() == 0){
            	serverSocket.close();
            }else {
                for (ServerClient s: clientList.getsClientList()){
                    s.disconnectClient();
                }
                serverSocket.close();
            }
        }catch (Exception ex){
        	ex.printStackTrace();
        }
    }

    /**
     * Get the used instruction list between each connect client and server thread
     * @return returns a LinkedHashMap which inherits Client Number and instructionlist
     */
    public Map<String, List<String>> getInstructionMap(){
        Integer counter = 0;
        if(clientList.getClientCount() != 0) {

            for (ServerClient s : clientList.getsClientList()) {

                instructionMap.put(Integer.toString(counter), s.getMessageList());
                counter++;
            }
        }
        return instructionMap;
    }

    private void initializeFileList(){
        fList = new FileList();
        File[] files = new File(".\\server\\").listFiles();
        for(File file : files){
            String name = file.getName();
            System.out.println(name);
            fList.add(name);
        }
    }
}
