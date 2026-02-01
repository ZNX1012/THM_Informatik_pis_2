package pis.hue2.client;

import pis.hue2.common.Protocol;
import pis.hue2.common.FileList;
import java.io.*;
import java.net.Socket;

/**
 * Implementation of a client, that can be connected via socket(host, port) to a server.
 * Communication uses the Protocol Instructions
 * After connection is done, Client can get a list with file names on the server and upload/download/delete files to/from the server
 */
public class Client extends Thread implements Runnable{

	/**
	 * Design by contract:
	 * 		a) host != null;
	 * 		b) port != null && port is an actually existing port number
	 */
	private Socket socket;
	private String host;
	private int port;
	private String fileName = null;
	private String path = null;
	private FileList fList;
	private boolean listFiles = false;
	private boolean deletedFile = false;
	private boolean getFile = false;
	private String currentState = null;

	/**
	 * Constructor of Client
	 * Creates a new file list for LST instruction
	 * Saves host and port into class attributes
	 * @param host Name of the host
	 * @param port int number of the port
	 */
	public Client(String host, int port) {
		if (host != null){
			this.host = host;
		}else
			throw new NullPointerException("Host can´t be null");
		//primitive type int cant be null
		this.port = port;
		fList = new FileList();
	}

	/**
	 * Continuous loop to check wich instructions server is sending
	 * Communication followes the Protocol and uses Instructions
	 */
	@Override
	public void run() {
		try {
			
			//Wait till user wants to connect to server 
			while(socket == null) {
				Thread.sleep(2000);
			}
			System.out.println("socket init");
			
			String readline = null;
			while(true) {
				//System.out.println("sas");
				if(socket != null){
					BufferedReader inSocket = new BufferedReader(new InputStreamReader(socket.getInputStream()));
					readline = inSocket.readLine();

					if (readline != null){
						Protocol.Instruction cInstruction = Protocol.Instruction.valueOf(readline);
						
						switch (cInstruction) {
						case DSC: {
							System.out.println("Disconnect from Server, closing client");
							currentState = "Disconnected from Server!";
							socket.close();
							socket = null;
							deletedFile = false;
							fileName = null;
							listFiles = false;
							getFile = false;
							break;
						}
						case ACK: {
							System.out.println("ACK!!!");
							if (this.fileName != null){
								printInstruction(Protocol.Instruction.DAT);
								sendFile(this.path, this.fileName);
								break;
							}else if(listFiles){
								printInstruction(Protocol.Instruction.ACK);
							}else if(deletedFile)
							{
								currentState = "File deleted!";
								deletedFile = false;
								break;
							}else if(getFile)
								printInstruction(Protocol.Instruction.ACK);


							break;
						}
						case DND: {
							if (fileName!= null){
								currentState = "File already exists on Server!";
							}
							if (getFile){
								currentState = "File does not exist on Server!";
							}
							currentState = "Server error!";
							deletedFile = false;
							fileName = null;
							listFiles = false;
							getFile = false;

							System.out.println("Server error");
							break;
						}
						case DAT: {
							if (listFiles){
								System.out.println("Dat List Files");
								recieveFileList();
							}else{
								System.out.println("DAT Store file");
								storeFile();
								break;
							}
						}
						default: break;
						}
					}
				}
			}
		}
		catch (Exception e) {
			deletedFile = false;
			fileName = null;
			listFiles = false;
			getFile = false;
			socket = null;
			e.printStackTrace();
		}
	}

	/**
	 * Initialize a connection with the server
	 * @return if connection is ACK'ed returns true, otherwise false
	 */
	public boolean initializeConnection(){
		try {
			socket = new Socket(host, port);
			PrintStream pWriter = new PrintStream(socket.getOutputStream());
			pWriter.print(Protocol.Instruction.CON.toString() + "\n");

			BufferedReader inSocket = new BufferedReader(new InputStreamReader(socket.getInputStream()));
			String isConnected = inSocket.readLine();
			System.out.println(isConnected);
			if (Protocol.Instruction.valueOf(isConnected) == Protocol.Instruction.ACK) {
				System.out.println(true);
				currentState = "Connected";
				return true;
			}

		} catch (IOException ex){
			ex.printStackTrace();
			currentState = "Connection Error";
			return false;
		}
		currentState = "Connection Error";
		return false;
	}
	
	/**
	 * Uploading a file from client to server
	 * File needs to be selected in GUI first
	 * Every file can be selected, as long as it is on the same system with the client
	 * @param path Filepath from local system, so FileInputStream knows where the file is located
	 * @param fName Name of the file that will be uploaded to server
	 */
	public void put(String path, String fName){
		try {

			PrintStream pWriter = new PrintStream(socket.getOutputStream());
			pWriter.print(Protocol.Instruction.PUT.toString() + "\n");
			pWriter.print(fName + "\n");
			currentState = "Upload File: " + fName;
			this.fileName = fName;
			this.path = path;

		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	/**
	 * Downloading a selected file from the server
	 * @param fName Filename from the selected file
	 */
	public  void get(String fName){
		try {
			PrintStream pWriter = new PrintStream(socket.getOutputStream());
			pWriter.print(Protocol.Instruction.GET.toString() + "\n");
			currentState = "Retrieve File: " + fName;
			System.out.println(fName);
			pWriter.print(fName + "\n");
			getFile = true;

		} catch (EOFException ex) {
			ex.printStackTrace();

		}catch (IOException ex){
			ex.printStackTrace();
		}
	}

	private void sendFile(String path, String fileName) {
		try {

			System.out.println(fileName);
			//File fileToSend = new File(".\\client\\"+ fileName);
			File fileToSend = new File(path);
			byte[] fileByteArray = new byte[(int) fileToSend.length()];
			if (!fileToSend.exists()) {

				System.out.println("File does not exist.");
				return;
			}

			FileInputStream fInputStream = new FileInputStream(fileToSend);
			BufferedInputStream bis = new BufferedInputStream(fInputStream);

			DataInputStream dInputStream = new DataInputStream(bis);
			dInputStream.readFully(fileByteArray, 0, fileByteArray.length);

			OutputStream outputStream = socket.getOutputStream();

			DataOutputStream dOutputStream = new DataOutputStream(outputStream);
			dOutputStream.writeUTF(fileName);
			dOutputStream.writeLong(fileByteArray.length);
			dOutputStream.write(fileByteArray, 0, fileByteArray.length);
			dOutputStream.flush();

			fInputStream.close();
			this.fileName = null;
			this.path = null;
		} catch (Exception e) {
			printInstruction(Protocol.Instruction.DND);
			e.printStackTrace();
		}
	}

	private void storeFile(){
		try {
			InputStream inStream = socket.getInputStream();
			DataInputStream serverData = new DataInputStream(inStream);

			// read filename from stream
			String fileName = serverData.readUTF();
			System.out.println(fileName + "ss");

			// write to new file with filename
			OutputStream fileOut = new FileOutputStream(".\\client\\" + fileName);
			long size = serverData.readLong();
			System.out.println(size);

			byte[] buffer = new byte[(int)size];
			serverData.readFully(buffer, 0, buffer.length);
			fileOut.write(buffer, 0, buffer.length);

			fileOut.close();
			printInstruction(Protocol.Instruction.ACK);
			currentState = "File downloaded: "  + fileName;
			getFile = false;
		} catch (IOException ex){
			ex.printStackTrace();
			getFile = false;
		} finally {
			getFile = false;
		}
	}

	/**
	 * Delete selected server file
	 * @param fileName Filename of file wich should be deleted
	 */
	public void deleteFile(String fileName) {
		printInstruction(Protocol.Instruction.DEL);
		deletedFile = true;
		try {
			System.out.println("Want to delete file: " +fileName);
			PrintStream pWriter;
			pWriter = new PrintStream(socket.getOutputStream());
			pWriter.print(fileName + "\n");
			fList.remove(fileName);
			currentState = "Delete file: "  + fileName;
		} catch (IOException e) {
			e.printStackTrace();
		}
		
	}

	/**
	 * Initialize protocol to ask the server for a list of all files located on the server
	 */
	public void listFiles() {
		listFiles = true;
		printInstruction(Protocol.Instruction.LST);
		currentState = "Get file list";
		System.out.println("LST instruction sent");
	}
	
	/**
	 * After recieving the file list, this method just returns the ArrayList of file names
	 * @return FileList: ArrayList of Strings with all existing file names on server
	 */
	public FileList getFileList(){
		return fList;
	}

	private void recieveFileList() {
		String[] fileList = null;
		try {	
			BufferedInputStream bis = new BufferedInputStream(socket.getInputStream());
			DataInputStream dis = new DataInputStream(bis);
			int filesCount = dis.readInt();
			System.out.println(filesCount);
			fileList = new String[filesCount];

			BufferedReader inSocket = new BufferedReader(new InputStreamReader(socket.getInputStream()));
			for(int i = 0; i < filesCount; i++){
				String fileName = inSocket.readLine();
				fileList[i] = fileName;
			}
			System.out.println(fList.getFileListCount());
			fList.getFileList().clear();
			for(int i = 0; i < fileList.length; i++) {
				fList.add(fileList[i].replace("\n", ""));
			}
			printInstruction(Protocol.Instruction.ACK);
			currentState = "Received file list";
		} catch (IOException e) {
			e.printStackTrace();
		}
		listFiles = false;
	}

	/**
	 * Provides the current state of the connection.
	 * @return current phase of connection between server and client as string
	 */
	public String getCurrentState(){
		return currentState;
	}

	private void printInstruction(Protocol.Instruction instruction){
		try {
			PrintStream pWriter = new PrintStream(socket.getOutputStream());
			pWriter.print(instruction.toString()  + "\n");
		} catch (IOException ex){
			ex.printStackTrace();
		}
	}

	/**
	 * Send DSC Instruction to disconnect from server and close socket
	 */
	public void disconnect() {
		if (socket != null){
			printInstruction(Protocol.Instruction.DSC);
		}
	}
}
