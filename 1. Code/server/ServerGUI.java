package pis.hue2.server;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

/**
 * Graphical User Interface for Server
 * Starts and Stops server
 * List all instructions the server receives and send from/to client
 */
public class ServerGUI extends JFrame implements ActionListener {
	private static final long serialVersionUID = 1L;
	
	private Server server;
    private JFrame serverFrame;
    private JPanel leftPanel, rightPanel;
    private JButton startButton, stopButton;
    private JList<String> instructionJList;
    private DefaultListModel<String> instructionListModel;
    private boolean isRunning = false;

    /**
     * Construct the GUI for the Server to start and stop it
     * Adds ActionListener to all buttons
     * @param server Server object to use server methods
     */
    public ServerGUI(Server server){
        this.server = server;

        //Jframe
        serverFrame = new JFrame("Server GUI");
        serverFrame.setSize(600, 600);
        serverFrame.setVisible(true);
        serverFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        serverFrame.setLayout(new BorderLayout());

        leftPanel = new JPanel();
        leftPanel.setLayout(new BorderLayout());
        serverFrame.add(leftPanel, BorderLayout.WEST);
        rightPanel = new JPanel();
        rightPanel.setLayout(new BorderLayout());
        serverFrame.add(rightPanel, BorderLayout.EAST);

        startButton = new JButton("Start Server");
        stopButton = new JButton("Stop Server");
        startButton.addActionListener(this);
        stopButton.addActionListener(this);
        serverFrame.add(startButton, BorderLayout.NORTH);
        serverFrame.add(stopButton, BorderLayout.SOUTH);


        instructionListModel = new DefaultListModel<String>();
        instructionJList = new JList<>(instructionListModel);
        instructionJList.setPreferredSize(new Dimension(500, 1500));
        JScrollPane sp = new JScrollPane(instructionJList);
        sp.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        serverFrame.add(sp, BorderLayout.CENTER);
    }

    /**
     * SwingWorker to show incoming and outgoing instructions
     */
    class lstWorker extends SwingWorker<List<String>, String>{
        @Override
        protected List<String> doInBackground() throws Exception {
            while (isRunning){
                instructionListModel.clear();
                Thread.sleep(2500);
                server.getInstructionMap().entrySet().forEach(entry ->{
                    for (String s: entry.getValue()){
                        publish(String.format("Client %s: %s", entry.getKey(), s));
                    }
                });
            }
            return new ArrayList<>();
        }
        @Override
        protected void process(List<String> chunks) {
            for (String s: chunks){
                instructionListModel.addElement(s);
            }
        }
    }

    /**
     * Specifies what happens, if start or stop buttons are pressed
     */
    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == startButton){
            server.start();
            isRunning = true;
            new lstWorker().execute();
            instructionListModel.addElement("Server Running");
            startButton.setEnabled(false);
        }else if (e.getSource() == stopButton){
            server.serverStop();
            isRunning = false;
            serverFrame.dispose();
        }
    }
}
