package pis.hue2.server;

import javax.swing.*;

/**
 * Create a new Server Object and use invokeLater to start the ServerGUI
 */
public class LaunchServer {
    public static void main(String[] args){
    	
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                Server s = new Server(7979);
                new ServerGUI(s);
            }
        });
    }
}
