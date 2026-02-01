package pis.hue2.client;

import javax.swing.SwingUtilities;

/**
 * Create a new Client Object, start it and use invokeLater to start the ClientGUI
 */
public class LaunchClient {
	public static void main(String[] args){
		
		SwingUtilities.invokeLater(new Runnable() {
			public void run() {
				try{

					Client c = new Client("localhost", 7979);
					c.start();
					new ClientGUI(c);
				}catch (NullPointerException nEx){
					System.out.println(nEx.getMessage());
				}

			}
		}); 
	}
}
