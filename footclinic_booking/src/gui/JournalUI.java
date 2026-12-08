package gui;

import javax.swing.JPanel;
import java.awt.BorderLayout;
import javax.swing.JTextField;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JComboBox;
import java.awt.Component;
import javax.swing.Box;

import controller.*;
import db.*;

public class JournalUI extends JPanel {
	private ReservationController reservationCtrl; 
	
	private static final long serialVersionUID = 1L;

	/**
	 * Create the panel.	
	 */
	public JournalUI() throws DataAccessException{
		reservationCtrl = new ReservationController();
		reservationCtrl.getAllEmployees();
		//list patients
		//list journals
		//open journal entry
		
		setLayout(new BorderLayout(0, 0));
		
		Box verticalBox = Box.createVerticalBox();
		add(verticalBox, BorderLayout.NORTH);
		
		JLabel lblNewLabel = new JLabel("Patiens:");
		verticalBox.add(lblNewLabel);
		
		JComboBox comboBox = new JComboBox();
		verticalBox.add(comboBox);

	}

}
