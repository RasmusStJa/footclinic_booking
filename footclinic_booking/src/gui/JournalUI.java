package gui;

import javax.swing.*;
import java.util.List;

import javax.swing.Box;

import controller.*;
import db.*;
import model.*;
import java.awt.*;

public class JournalUI extends JPanel implements PanelSetup{
	private ReservationController reservationCtrl;
	private PatientController patientCtrl;
	
	private JLabel patientLabel;
	private Box patientBox;
	private JComboBox<Patient> patientCombo;
	
	
	private static final long serialVersionUID = 1L;
	private JPanel leftPanel;
	private GridBagConstraints gbcLeft;
	private JPanel rightPanel;
	private GridBagConstraints gbcRight;
	private JPanel centerPanel;
	private GridBagConstraints gbcCenter;
	private JTextArea textArea;
	private JPanel topPanel;
	private JPanel bottomPanel;
	private GridBagConstraints gbcBottom;

	/**
	 * Create the panel.	
	 */
	public JournalUI(){
		try {
			patientCtrl = new PatientController();
		} catch (DataAccessException e) {
			Popup.error(this, "Kunne ikke forbinde til databasen ved opstart: "+e.getMessage());
		}
		//list patients
		//list reservations
		//open journal entry
		
        initComponents();
        setupLayout();
        setupListeners();
	}

	@Override
	public void initComponents() {
		//patientBox = Box.createVerticalBox();
		patientLabel = new JLabel("Patienter:");
		patientCombo = new JComboBox<Patient>();
		
		leftPanel = new JPanel(new GridBagLayout());
		rightPanel = new JPanel(new GridBagLayout());
		GridBagLayout gbl_centerPanel = new GridBagLayout();
		gbl_centerPanel.rowWeights = new double[]{0.0, 1.0};
		gbl_centerPanel.columnWeights = new double[]{1.0};
		centerPanel = new JPanel(gbl_centerPanel);
		topPanel = new JPanel();
		bottomPanel = new JPanel();
		
		gbcLeft = new GridBagConstraints();
		gbcRight = new GridBagConstraints();
		gbcCenter = new GridBagConstraints();
		gbcBottom = new GridBagConstraints();
		
		textArea = new JTextArea();
		textArea.setFont(new Font("Tahoma", Font.PLAIN, 13));
		
		//gbcRight.gridx = 0;
		//gbcRight.gridy = 0;
		loadDataFromDatabase();
	}
	
	private void loadDataFromDatabase() {
        if (reservationCtrl == null || patientCtrl == null) return;
        try {
            patientCombo.removeAllItems();
            patientCtrl.getAllPatients().forEach(p -> patientCombo.addItem(p));
        } catch (DataAccessException e) {
            Popup.error(this, "Fejl ved indlæsning af stamdata fra databasen: " + e.getMessage());
        }
    }

	@Override
	public void setupLayout() {
		setLayout(new BorderLayout());
		
		//add(patientBox, BorderLayout.NORTH);
		topPanel.add(patientLabel);
		topPanel.add(patientCombo);
		add(topPanel, BorderLayout.NORTH);
		
		gbcLeft.anchor = GridBagConstraints.SOUTHWEST;
		gbcLeft.insets = new Insets(0, 10, 10, 10);
		leftPanel.add(new JButton("Tilbage"), gbcLeft);
		add(leftPanel, BorderLayout.WEST);
		
		gbcRight.anchor = GridBagConstraints.SOUTHEAST;
		gbcRight.insets = new Insets(0, 10, 10, 10);
		rightPanel.add(new JButton("Næste"), gbcRight);
		add(rightPanel, BorderLayout.EAST);
		
		gbcCenter.anchor = GridBagConstraints.CENTER;
		gbcCenter.insets = new Insets(0, 10, 10, 10);
		add(centerPanel, BorderLayout.CENTER);
		
		GridBagConstraints gbc_textArea = new GridBagConstraints();
		gbc_textArea.fill = GridBagConstraints.BOTH;
		gbc_textArea.gridx = 0;
		gbc_textArea.gridy = 1;
		centerPanel.add(textArea, gbc_textArea);
		
		gbcBottom.anchor = GridBagConstraints.SOUTH;
		gbcBottom.insets = new Insets(0, 10, 10, 10);
		bottomPanel.add(new JButton("Gem"), gbcBottom);
		add(bottomPanel, BorderLayout.SOUTH);
	}

	@Override
	public void setupListeners() {
		// TODO Auto-generated method stub
		
	}
}
