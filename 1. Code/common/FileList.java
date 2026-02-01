package pis.hue2.common;

import java.util.ArrayList;
import java.util.List;

/**
 * Used to create an ArrayList of names, of all files on the server
 */
public class FileList {
	
    private volatile List<String> fFileList;
    private int fileListCount = 0;

    /**
     * Initialize fFileList with a new ArrayList object
     */
    public FileList() {
        fFileList = new ArrayList<String>();
    }

    /**
     * Adds one file name to the ArrayList as String
     * @param fileName Name of the file wich should be added
     */
    public synchronized void add(String fileName){
        fileListCount++;
        fFileList.add(fileName);
    }
    
    /**
     * Removes one file name from the ArrayList
     * @param fileName Name of the file wich should be deleted
     */
    public synchronized void remove (String fileName){
        fileListCount--;
        fFileList.remove(fileName);
    }

    /**
     * Goes through the ArrayList and looks for a specific file name
     * @param fileName File name as String
     * @return If the ArrayList contains this file name return true, otherwise false
     */
    public synchronized boolean hasFile(String fileName){
        for(String file : fFileList){
            System.out.println(file);
            if (file.equals(fileName))
                return true;
        }
        return false;
    }

    /**
     * Used to get the ArrayList with all file names at this moment
     * @return Returns the ArrayList
     */
    public synchronized List<String> getFileList(){
        return fFileList;
    }

    /**
     * Shows how many file names are in the ArrayList
     * @return Returns an int number of all counted elements inside the ArrayList
     */
    public synchronized int getFileListCount(){
        return fileListCount;
    }
}
