package pis.hue2.server;

import pis.hue2.common.FileList;
import pis.hue2.common.Protocol;
import java.io.*;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles the connection between server and client
 * Communication uses the Protocol Instructions
 */
public class ServerClient implements Runnable {

    /**
     * Design by contract:
     * 		a) socket != null
     * 	    b) cList != null
     * 	    c) fList != null
     */
    private Socket clientSocket;
    private ClientList clientList;
    private String fileName = null;
    private Boolean listFiles = false;
    private FileList fileList;
    private List<String> messageList;

    /**
     * Used to initialise ServerClient
     * @param socket socket client is connected to
     * @param cList list of currently connected clients
     * @param fileList list of currently stored files on the server
     */
    public ServerClient(Socket socket, ClientList cList, FileList fileList) {
    	this.clientSocket = socket;
    	this.clientList = cList;
    	this.fileList = fileList;
    	this.messageList = new ArrayList<>();
    }

    /**
     * Continuous loop to check wich instructions client is sending, until clientSocket is closed
     * Communication followes the Protocol and uses Instructions
     */
    @Override
    public void run() {
    	try {
    		while (!clientSocket.isClosed()){
    			BufferedReader inSocket = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
    			String test = inSocket.readLine();

    			if (test != null){
    				Protocol.Instruction cInstruction = Protocol.Instruction.valueOf(test);
    				System.out.println(cInstruction.toString());

    				messageList.add(cInstruction.toString() + " From Client");
    				switch (cInstruction) {
    				case CON: {
    					System.out.println(clientList.getClientCount());
    					if (clientList.getClientCount() <= 3) {
    						printInstruction(Protocol.Instruction.ACK);
    					} else {
    						printInstruction(Protocol.Instruction.DND);
    						clientList.remove(this);								
    						clientSocket.close();
    					}
    					break;
    				}
    				case DSC: {
    					printInstruction(Protocol.Instruction.DSC);
    					clientList.remove(this);
    					clientSocket.close();
    					break;
    				}
    				case ACK: {
    					if (fileName != null)
    					{
    						System.out.println(fileName);
    						printInstruction(Protocol.Instruction.DAT);
    						sendFile(fileName);
    					} 
    					else if (listFiles) {
    						listFiles();
    					}
    					break;
    				}
    				case LST: {
    					listFiles = true;
    					printInstruction(Protocol.Instruction.ACK); 
    					break; 
    				}
    				case PUT: {
    					System.out.println(cInstruction);
    					String s = inSocket.readLine();
    					System.out.println(s);
    					this.fileName = s;

    					if (fileList.hasFile(this.fileName)){
    						this.fileName = null;
    						printInstruction(Protocol.Instruction.DND);
    					}
    					else {
    						printInstruction(Protocol.Instruction.ACK);
    					}
    					break;
    				}
    				case GET: {
    					String s = inSocket.readLine();
    					System.out.println(s);
    					if (!fileList.hasFile(s)){
    						System.out.println("Server hasnt file!");
    						printInstruction(Protocol.Instruction.DND);
    						break;
    					}
    					this.fileName = s;
    					if (s == null || s.isBlank()) {
    						System.out.println(fileName);
    					}
    					printInstruction(Protocol.Instruction.ACK);
    					break;
    				}
    				case DEL: {
    					System.out.println("got DEL command");
    					String fileName;
    					if((fileName = inSocket.readLine()) != null) {
    						System.out.println("File to delete: " +fileName);
    						deleteFile(fileName);
    					}
    					break;
    				}
    				case DAT: {
    					storeFile();
    					break;
    				}
    				default:
    					break;
    				}
    			}
    		}
    	} catch (Exception ex) {
    		clientList.remove(this);				
    		ex.printStackTrace();
    	}
    }

    /**
     * Disconnect connected client
     */
    public synchronized void disconnectClient(){
        printInstruction(Protocol.Instruction.DSC);
    }

    /**
     * Get list of used instruction either send or received by server
     * @return messageList
     */
    public List<String> getMessageList(){
        return messageList;
    }

    private synchronized void storeFile(){
        try {
            InputStream inStream = clientSocket.getInputStream();
            DataInputStream serverData = new DataInputStream(inStream);

            // read filename from stream
            String fileName = serverData.readUTF();

            // write to new file with filename
            OutputStream fileOut = new FileOutputStream(".\\server\\" + fileName);
            long size = serverData.readLong();
            System.out.println(size);

            byte[] buffer = new byte[(int)size];
            serverData.readFully(buffer, 0, buffer.length);
            fileOut.write(buffer, 0, buffer.length);

            fileOut.close();
            fileList.add(fileName);
            this.fileName = null;
            printInstruction(Protocol.Instruction.ACK);

        } catch (IOException ex){
            printInstruction(Protocol.Instruction.DND);
        }
    }

    private synchronized void sendFile(String fileName) {
        try {
            System.out.println(fileName);
            File fileToSend = new File(".\\server\\"+ fileName);
            byte[] fileByteArray = new byte[(int) fileToSend.length()];
            if (!fileToSend.exists()) {
                System.out.println("File does not exist.");
                printInstruction(Protocol.Instruction.DND);
                return;
            }
            FileInputStream fInputStream = new FileInputStream(fileToSend);
            BufferedInputStream bis = new BufferedInputStream(fInputStream);

            DataInputStream dInputStream = new DataInputStream(bis);
            dInputStream.readFully(fileByteArray, 0, fileByteArray.length);

            OutputStream outputStream = clientSocket.getOutputStream();

            DataOutputStream dOutputStream = new DataOutputStream(outputStream);
            dOutputStream.writeUTF(fileToSend.getName());
            dOutputStream.writeLong(fileByteArray.length);
            dOutputStream.write(fileByteArray, 0, fileByteArray.length);
            dOutputStream.flush();

            fInputStream.close();
            this.fileName = null;
        } catch (Exception e) {
            this.fileName = null;
            printInstruction(Protocol.Instruction.DND);
            e.printStackTrace();
        }
    }

    private synchronized void deleteFile(String fileName){
        try {
            System.out.println(fileName);
            File fileToDelete = new File(".\\server\\"+ fileName);
            if (!fileToDelete.exists()) {
                System.out.println("File does not exist.");
                return;
            }

            if (fileToDelete.delete()) {
                printInstruction(Protocol.Instruction.ACK);
                fileList.remove(fileToDelete.getName());
            } else {
                printInstruction(Protocol.Instruction.DND);
            }

        } catch(Exception ex){
        	ex.printStackTrace();
        }
    }

    private synchronized void listFiles() {
    	System.out.println("Listing files");
    	File[] files = new File(".\\server\\").listFiles();
    	try {
    	    printInstruction(Protocol.Instruction.DAT);
    		BufferedOutputStream bos = new BufferedOutputStream(clientSocket.getOutputStream());
    		DataOutputStream dos = new DataOutputStream(bos);
    		System.out.println(files.length);
    		dos.writeInt(files.length);
    		dos.flush();
    		
    		PrintStream pWriter = new PrintStream(clientSocket.getOutputStream());
    		for(String file : fileList.getFileList()){
    			String name = file;
    			pWriter.print(name + "\n");
    		}
    		listFiles = false;
    	} catch (IOException e) {
            listFiles = false;
    		e.printStackTrace();
    	}
    }
    
    private synchronized void printInstruction(Protocol.Instruction instruction){
        try {
            PrintStream pWriter = new PrintStream(clientSocket.getOutputStream());
            messageList.add(instruction.toString() + " To CLient");
            pWriter.print(instruction.toString()  + "\n");
        } catch (IOException ex){
        	ex.printStackTrace();
        }
    }
}
