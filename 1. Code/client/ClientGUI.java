package pis.hue2.client;

import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import pis.hue2.common.FileList;

/**
 * Graphical User Interface GUI for Client.
 * Connect and disconnect from server
 * Selectable files on client and server
 * Upload, download and deleting of files
 * Simple JTextField to show what is happening
 */
public class ClientGUI extends JFrame implements ActionListener {
	private static final long serialVersionUID = 1L;

	private static Client client;
	private JFrame c;
	private JPanel left, right;
	private JButton con, dsc, lst, put, get, del;
	private JLabel stateLabel;
	private static JFileChooser putSelect;
	private JList<String> serverFiles;
	private DefaultListModel<String> fileModelList;
	private Boolean isConnected = false;
	
	/**
	 * Construct the GUI with usable protocols for CON/DSC/LST/PUT/GET/DEL
	 * Adds ActionListener to all buttons
	 * Selectable files on client and server
	 * @param client Output object which represents the client
	 */
	public ClientGUI(Client client) {
		ClientGUI.client = client;

		//JFrame
		c = new JFrame("Client GUI");
		c.setSize(1200, 600);
		c.setVisible(true);
		c.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		c.setLayout(new BorderLayout());

		//JTextField
		stateLabel = new JLabel();
		c.add(stateLabel, BorderLayout.CENTER);

		//JPanel
		left = new JPanel();
		left.setLayout(new BorderLayout());
		c.add(left, BorderLayout.WEST);
		right = new JPanel();
		right.setLayout(new BorderLayout());
		c.add(right, BorderLayout.EAST);

		//BUTTONS CON + DSC
		con = new JButton("Connect");
		dsc = new JButton("Disconnect");
		con.addActionListener(this);
		dsc.addActionListener(this);
		c.add(con, BorderLayout.NORTH);
		c.add(dsc, BorderLayout.SOUTH);

		//BUTTONS PUT + GET + DEL + LST
		put = new JButton("PUT");
		get = new JButton("GET");
		del = new JButton("DEL");
		lst = new JButton("LST");
		put.addActionListener(this);
		get.addActionListener(this);
		del.addActionListener(this);
		lst.addActionListener(this);
		left.add(put, BorderLayout.CENTER);
		right.add(get, BorderLayout.WEST);
		right.add(del, BorderLayout.EAST);
		right.add(lst, BorderLayout.SOUTH);
		put.setEnabled(false);
		get.setEnabled(false);
		del.setEnabled(false);
		lst.setEnabled(false);
		dsc.setEnabled(false);

		//JFileChooser to select file for PUT
		putSelect = new JFileChooser();
		putSelect.setControlButtonsAreShown(false); 
		putSelect.setCurrentDirectory(new File(System.getProperty("user.home") + System.getProperty("file.separator") + "git//pis.hue2//client//"));
		left.add(putSelect, BorderLayout.SOUTH);

		//JList to select file on server for GET / DEL
		fileModelList = new DefaultListModel<String>();
		serverFiles = new JList<String>(fileModelList);
		serverFiles.setPreferredSize(new Dimension(255, 1000));
		JScrollPane sp = new JScrollPane(serverFiles);
		sp.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
		right.add(sp, BorderLayout.CENTER);

		//WindowListener for closing window
		c.addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				if (isConnected){
					System.out.println("Disconnect window closing!!");
					client.disconnect();
				}
			}
		});

	}

	/**
	 * SwingWorker for uploading files to server
	 */
	class putWorker extends SwingWorker<Object, Object> {
		protected Object doInBackground() throws Exception {
			client.put(putSelect.getSelectedFile().getPath(), putSelect.getSelectedFile().getName());
			return null;
		}
	}

	/**
	 * SwingWorker to download files from server
	 */
	class getWorker extends SwingWorker<Object, Object> {
		protected Object doInBackground() throws Exception {
			client.get((String)serverFiles.getSelectedValue());
			return null;
		}
	}

	class lblWorker extends SwingWorker<String, String>{

		@Override
		protected String doInBackground() throws Exception {
			while (isConnected){
				ArrayList<String> sList = new ArrayList<>();
				sList.add(client.getCurrentState());

				process(sList);
			}
			return null;
		}

		@Override
		protected void process(List<String> chunks) {
			stateLabel.setText(chunks.get(0));
		}
	}

	/**
	 * SwingWorker to get a file list from server
	 */
	class lstWorker extends SwingWorker<List<String>, String > {
		protected List<String> doInBackground() throws Exception {
			FileList fListStore = client.getFileList();
			while(fListStore == null){
				fListStore = client.getFileList();
			}
			return  fListStore.getFileList();
		}

		@Override
		protected void done() {
			try {
				for(String f : get()){
					fileModelList.addElement(f);
				}
			}catch(Exception ignore){
				System.out.println(ignore);
			}
		}
	}

	/**
	 * Specifies what happens, if any button is pressed or wich file is choosen
	 */
	@Override
	public void actionPerformed(ActionEvent e) {
		//CON
		try{
			if(e.getSource() == con) {

				boolean x = client.initializeConnection();
				new lblWorker().execute();
				if(x) {

					isConnected = true;
					put.setEnabled(true);
					get.setEnabled(true);
					del.setEnabled(true);
					lst.setEnabled(true);
					dsc.setEnabled(true);
					con.setEnabled(false);
				}
				else {
					stateLabel.setText("Connection could not be established!");
				}
			}
			//DSC
			else if(e.getSource() == dsc) {
				client.disconnect();
				put.setEnabled(false);
				get.setEnabled(false);
				del.setEnabled(false);
				lst.setEnabled(false);
				dsc.setEnabled(false);
				con.setEnabled(true);

				fileModelList.clear();
			}
			//PUT
			else if(e.getSource() == put) {
				if(putSelect.getSelectedFile() != null) {
					putWorker process = new putWorker();
					try {
						process.execute();
					} catch (Exception ex) {
						System.out.println(ex);
					}

					putSelect.updateUI();
					return;
				}
				else {
					stateLabel.setText("Please select a file first!");
				}
			}
			//GET
			else if(e.getSource() == get) {
				if(serverFiles.getSelectedValue() != null) {
					getWorker process = new getWorker();
					try {
						process.execute();
					} catch (Exception ex) {
						System.out.println(ex);
					}

					putSelect.updateUI();
				}
				else {
					stateLabel.setText("Please select a file first!");
				}
			}
			//DEL
			else if(e.getSource() == del) {
				if(serverFiles.getSelectedValue() != null) {
					client.deleteFile((String)serverFiles.getSelectedValue());
					stateLabel.setText("Deleting file: " + serverFiles.getSelectedValue());
				}else {
					stateLabel.setText("Please select a file first!");
				}
			}
			//LST
			else if(e.getSource() == lst) {

				client.listFiles();
				fileModelList.clear();
				new lstWorker().execute();
			}
		}catch(Exception ex){
			fileModelList.clear();
			JOptionPane.showMessageDialog(null, "Server shutdown!!");
			c.dispose();
		}
	}
}
