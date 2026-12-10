package gui;

import javax.swing.*;
import java.awt.*;
import controller.ReservationController;
import db.DataAccessException;

public class ReservationMainPanel extends JPanel {
	private CardLayout cardLayout;
	private JPanel cardsPanel;
	private JComboBox<String> comboMode;
	
	private ReservationController resCtrl;
	private ReservationUI createPanel;
	private UpdateReservationUI updatePanel;

	public ReservationMainPanel() {
		setLayout(new BorderLayout(5, 5));
		
		try {
			this.resCtrl = new ReservationController();
		} catch (DataAccessException e) {
			JOptionPane.showMessageDialog(this, "Kunne ikke oprette forbindelse til databasen: " + e.getMessage());
		}
		
		this.createPanel = new ReservationUI(resCtrl);
		this.updatePanel = new UpdateReservationUI(resCtrl);
		
		JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
		topBar.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
		topBar.add(new JLabel("Vælg funktion"));
		
		String[] modes = {"Opret reservation (UC1)", "Opdater reservation (UC5)"};
		comboMode = new JComboBox<>(modes);
		comboMode.setFont(new Font("SansSerif", Font.BOLD, 12));
		topBar.add(comboMode);
		
		add(topBar, BorderLayout.NORTH);
		
		cardLayout = new CardLayout();
		cardsPanel = new JPanel(cardLayout);
		createPanel = new ReservationUI(resCtrl);
		updatePanel = new UpdateReservationUI(resCtrl);
		
		cardsPanel.add(createPanel, "CREATE");
		cardsPanel.add(updatePanel, "UPDATE");
		add(cardsPanel, BorderLayout.CENTER);
		
		comboMode.addActionListener(e -> {
			int selectedIndex = comboMode.getSelectedIndex();
			if (selectedIndex == 0) {
				cardLayout.show(cardsPanel, "CREATE");
			} else {
				cardLayout.show(cardsPanel, "UPDATE");
			}
		});
	}
}
