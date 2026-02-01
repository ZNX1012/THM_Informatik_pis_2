package pis.hue2.common;

import pis.hue2.client.Client;
import pis.hue2.client.ClientGUI;
import pis.hue2.server.Server;
import pis.hue2.server.ServerGUI;

import javax.swing.*;

public class LaunchApplication {
    public static void main(String[] args){

        SwingUtilities.invokeLater(() -> {
            try{
                Server s = new Server(7979);
                new ServerGUI(s);

                Client c = new Client("localhost", 7979);
                c.start();
                new ClientGUI(c);
            }catch (NullPointerException nEx){
                System.out.println(nEx.getMessage());
            }

        });
    }
}
