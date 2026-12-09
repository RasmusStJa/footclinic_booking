package gui;

import controller.ReservationController;
import model.Employee;
import model.Treatment;
import model.Reservation;
import db.DataAccessException;

import javax.swing.*;
import java.awt.*;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class DayCalendarPanel extends JPanel {
	private ReservationController resCtrl;
	private Runnable onTimeSelectedCallback;
	
	private JLabel lblStatusHeader;
	private JScrollPane scrollPane;
	
	private LocalTime selectedTimeSlot = null;
	private int selectedEmployeeId = -1;
	
	public DayCalendarPanel(ReservationController resCtrl, Runnable onTimeSelectedCallback) {
		this.resCtrl = resCtrl;
		this.onTimeSelectedCallback = onTimeSelectedCallback;
		
		setLayout(new BorderLayout(5, 5)); 
		setBorder(BorderFactory.createTitledBorder("Dagsoversigt over tider"));
	// Status banner i toppen for tydelig feedback
		lblStatusHeader = new JLabel("Vælg dato og behandler for at se kalender", SwingConstants.CENTER);
		lblStatusHeader.setFont(new Font("SansSerif", Font.BOLD, 12));
		lblStatusHeader.setOpaque(true);
		lblStatusHeader.setBackground(new Color(238, 242, 246));
		lblStatusHeader.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
		add(lblStatusHeader, BorderLayout.NORTH);

	// ScrollPane oprettes ÉN gang og genbruges via setViewportView
		scrollPane = new JScrollPane(); 	scrollPane.getVerticalScrollBar().setUnitIncrement(16);
		add(scrollPane, BorderLayout.CENTER);
	}
	
	public void updateCalendar(LocalDate date, List<Employee> employees, Treatment selectedTreatment) {
		try {
		if (date == null || employees == null || employees.isEmpty()) {
			lblStatusHeader.setText("⚠️ Vælg dato og behandler for at se kalenderen");
			lblStatusHeader.setBackground(new Color(255, 243, 205));
			scrollPane.setViewportView(new JLabel("Vælg dato og behandler for at se kalender", SwingConstants.CENTER));
			revalidate();
			repaint();
			
			return;
		}

	// Opdater status-header med dato og ydelsesinfo
		String treatInfo = (selectedTreatment != null) ? selectedTreatment.getName() + " (" + selectedTreatment.getDurationMin() + " min)" : "Ingen ydelse valgt (std. 30 min)";
		lblStatusHeader.setText("📅 Kalender for " + date + " | Viser " + employees.size() + " behandler(e) | Ydelse: " + treatInfo);
		lblStatusHeader.setBackground(new Color(227, 242, 253));
		
		int durationMin = (selectedTreatment != null && selectedTreatment.getDurationMin() > 0) ? selectedTreatment.getDurationMin() : 30;

		List<Reservation>dayReservations;
		try {
			dayReservations = resCtrl.getReservationsForDate(date);
		} catch (Exception e) {
			System.err.println("Fejl ved hentning af reservationer for " + date + ": " + e.getMessage());
			e.printStackTrace();
			dayReservations = new ArrayList<>();
		}

		LocalTime startTime = LocalTime.of(8, 0);
		LocalTime endTime = LocalTime.of(17, 0);

		int totalSlots = 0;
		LocalTime t = startTime;
		while (t.isBefore(endTime)) {
			totalSlots++;
			t = t.plusMinutes(15);
		}
		
		JPanel gridPanel = new JPanel(new GridBagLayout());
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.fill = GridBagConstraints.BOTH;
		gbc.insets = new Insets(1, 1, 1, 1);

	// --- RÆKKE 0: Kolonneoverskrifter ---
		gbc.gridx = 0;
		gbc.gridy = 0;
		gbc.weightx = 0.0;
		gbc.weighty = 0.0;
		JLabel lblTimeHeader = new JLabel("Tid", SwingConstants.CENTER);
		lblTimeHeader.setFont(new Font("SansSerif", Font.BOLD, 12));
		lblTimeHeader.setPreferredSize(new Dimension(65, 30));
		gridPanel.add(lblTimeHeader, gbc);

		for (int i = 0; i < employees.size(); i++) {
			gbc.gridx = i + 1;
			gbc.weightx = 1.0;
			JLabel lblEmp = new JLabel(employees.get(i).getName(), SwingConstants.CENTER);
			lblEmp.setFont(new Font("SansSerif", Font.BOLD, 12));
			lblEmp.setOpaque(true);
			lblEmp.setBackground(new Color(240, 240, 240));
			lblEmp.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));
			lblEmp.setPreferredSize(new Dimension(120, 30));
			gridPanel.add(lblEmp, gbc);
		}

	// --- VENSTRE KOLONNE: Tidsstempler ---
		for (int slot = 0; slot < totalSlots; slot++) {
			LocalTime slotTime = startTime.plusMinutes(slot * 15);
			gbc.gridx = 0;
			gbc.gridy = slot + 1;
			gbc.gridheight = 1;
			gbc.weightx = 0.0;
			gbc.weighty = 0.0;

			JLabel lblTime = new JLabel(slotTime.toString(), SwingConstants.CENTER);
			lblTime.setFont(new Font("SansSerif", Font.PLAIN, 10));
			lblTime.setPreferredSize(new Dimension(65, 24));
			gridPanel.add(lblTime, gbc);
		}

	// --- BEHANDLER-KOLONNER ---
		for (int empIdx = 0; empIdx < employees.size(); empIdx++) {
			Employee emp = employees.get(empIdx);
			if (emp == null) continue;

			int col = empIdx + 1;
			int slotIndex = 0;
			while (slotIndex < totalSlots) {
				LocalTime slotTime = startTime.plusMinutes(slotIndex * 15);
				int row = slotIndex + 1;
				
				Reservation activeRes = getReservationCoveringSlot(dayReservations, emp.getId(), slotTime);
				
				if (activeRes != null) {
					LocalTime rStart = normalizeTime(activeRes.getStartTime());
					int rDuration = (activeRes.getTreatment() != null && activeRes.getTreatment().getDurationMin() > 0) ? activeRes.getTreatment().getDurationMin() : 30;
					LocalTime rEnd = rStart.plusMinutes(rDuration);

					long remainingMins = Duration.between(slotTime, rEnd).toMinutes();
					int span = (int) Math.ceil(remainingMins / 15.0);
					if (span < 1) span = 1;
					span = Math.min(span, totalSlots - slotIndex);
					JButton btnReserved = new JButton();
					btnReserved.setFocusable(false);
					btnReserved.setFocusPainted(false);
					btnReserved.setFont(new Font("SansSerif", Font.BOLD, 11));
					String treatName = (activeRes.getTreatment() != null && activeRes.getTreatment().getName() != null) ? activeRes.getTreatment().getName() : "Optaget";
					btnReserved.setText(treatName + " (" + rDuration + "m)");
					btnReserved.setBackground(new Color(255, 235, 238));
					btnReserved.setForeground(new Color(198, 40, 40));
					btnReserved.setBorder(BorderFactory.createLineBorder(new Color(239, 154, 154), 1));
					btnReserved.setEnabled(false);
					btnReserved.setToolTipText("Booket aftale: kl. " + rStart + " - " + rEnd);
					btnReserved.setPreferredSize(new Dimension(120, 24 * span));

					gbc.gridx = col;
					gbc.gridy = row;
					gbc.gridheight = span;
					gbc.weightx = 1.0;
					gbc.weighty = 0.0;
					gridPanel.add(btnReserved, gbc);

					slotIndex += span;
				} else {
					boolean fitsBeforeClosing = !slotTime.plusMinutes(durationMin).isAfter(endTime);
					boolean isAvailable = fitsBeforeClosing && isSlotFreeInList(dayReservations, emp.getId(), slotTime, durationMin);
					JButton btnSlot = new JButton();
					btnSlot.setFocusable(false);
					btnSlot.setFocusPainted(false);
					btnSlot.setFont(new Font("SansSerif", Font.PLAIN, 10));
					btnSlot.setPreferredSize(new Dimension(120, 24));

					boolean isCurrentlySelected = (selectedTimeSlot != null && selectedTimeSlot.equals(slotTime) && selectedEmployeeId == emp.getId());
					if (isCurrentlySelected) {
						btnSlot.setText("✓ VALGT (" + slotTime + ")");
						btnSlot.setBackground(new Color(25, 118, 210));
						btnSlot.setForeground(Color.WHITE);
						btnSlot.setFont(new Font("SansSerif", Font.BOLD, 11));
						btnSlot.setBorder(BorderFactory.createLineBorder(new Color(13, 71, 161), 2));
				} else if (isAvailable) {
					btnSlot.setText("Ledig");
					btnSlot.setBackground(new Color(232, 245, 233));
					btnSlot.setForeground(new Color(46, 125, 50));
					btnSlot.setBorder(BorderFactory.createLineBorder(new Color(165, 214, 167), 1));
					btnSlot.setToolTipText("Klik for at booke kl. " + slotTime + " (" + durationMin + " min)");
					btnSlot.addActionListener(e -> {
						try {
							selectedTimeSlot = slotTime;
							selectedEmployeeId = emp.getId();
							
							resCtrl.selectEmployee(emp.getId());
				
							if (selectedTreatment != null) {
								resCtrl.selectTreatment(selectedTreatment.getName());
							}
							resCtrl.selectDateAndTime(date, slotTime);
							updateCalendar(date, employees, selectedTreatment);
							
							if (onTimeSelectedCallback != null) {
								onTimeSelectedCallback.run();
							}
						} catch (DataAccessException ex) {
							JOptionPane.showMessageDialog(this, "Fejl ved reservation: " + ex.getMessage());
						}
					});
					} else {
						btnSlot.setText("-");
						btnSlot.setBackground(new Color(245, 245, 245));
						btnSlot.setForeground(Color.LIGHT_GRAY);
						btnSlot.setBorder(BorderFactory.createLineBorder(new Color(224, 224, 224), 1));
						btnSlot.setEnabled(false);
						btnSlot.setToolTipText(fitsBeforeClosing ? "Tidspunktet overlapper med en anden booking" : "Ikke nok tid før lukketid (17:00)");
					}
					gbc.gridx = col;
					gbc.gridy = row;
					gbc.gridheight = 1;
					gbc.weightx = 1.0;
					gbc.weighty = 0.0;
					gridPanel.add(btnSlot, gbc);
					slotIndex += 1;
				}
			}
		}
		scrollPane.setViewportView(gridPanel);
		SwingUtilities.invokeLater(() -> scrollPane.getViewport().setViewPosition(new Point(0, 0)));
		revalidate();
		repaint();
		} catch (Throwable t) {
			System.err.println("KRITISK FEJL I updateCalendar:"); t.printStackTrace();
		}
	}
	
	public void clearSelection() {
		this.selectedTimeSlot = null;
		this.selectedEmployeeId = -1;
	}
	
	private LocalTime normalizeTime(LocalTime time) {
		if (time == null) return LocalTime.of(8, 0);
	
		return time.withSecond(0).withNano(0);
	}

	private Reservation getReservationCoveringSlot(List<Reservation> reservations, int employeeId, LocalTime slotTime) {
		if (reservations == null) return null;
		for (Reservation r : reservations) {
			if (r != null && r.getEmployee() != null && r.getEmployee().getId() == employeeId) {
				LocalTime rStart = normalizeTime(r.getStartTime());
				int rDuration = (r.getTreatment() != null && r.getTreatment().getDurationMin() > 0) ? r.getTreatment().getDurationMin() : 30;
				LocalTime rEnd = rStart.plusMinutes(rDuration);
				
				if (!slotTime.isBefore(rStart) && slotTime.isBefore(rEnd)) {
					return r;
				}
			}
		}
		return null;
	}
		
	private boolean isSlotFreeInList(List<Reservation> reservations, int employeeId, LocalTime slotTime, int durationMin) {
			if (reservations == null || reservations.isEmpty()) {
				return true;
			}
			
			LocalTime slotEnd = slotTime.plusMinutes(durationMin);
			
			for (Reservation r : reservations) {
				if (r != null && r.getEmployee() != null && r.getEmployee().getId() == employeeId) {
				LocalTime rStart = normalizeTime(r.getStartTime());
				int rDuration = (r.getTreatment() != null && r.getTreatment().getDurationMin() > 0) ? r.getTreatment().getDurationMin() : 30;
				LocalTime rEnd = rStart.plusMinutes(rDuration);
			
				if (slotTime.isBefore(rEnd) && slotEnd.isAfter(rStart)) {
					return false;
				}
			}
		}
		return true;
	}
}	


//package gui;
//
//import controller.ReservationController;
//import model.Employee;
//import model.Treatment;
//import model.Reservation;
//import db.DataAccessException;
//import javax.swing.*;
//import java.awt.*;
//import java.time.Duration;
//import java.time.LocalDate;
//import java.time.LocalTime;
//import java.util.ArrayList;
//import java.util.List;
//
//public class DayCalendarPanel extends JPanel {
//	private ReservationController resCtrl;
//	private Runnable onTimeSelectedCallback;
//	public DayCalendarPanel(ReservationController resCtrl, Runnable onTimeSelectedCallback) {
//		this.resCtrl = resCtrl;
//		this.onTimeSelectedCallback = onTimeSelectedCallback;
//		setLayout(new BorderLayout(5, 5));
//		setBorder(BorderFactory.createTitledBorder("Dagsoversigt over tider"));
//	}
//	public void updateCalendar(LocalDate date, List<Employee> employees, Treatment selectedTreatment) {
//			removeAll();
//			if (date == null || employees == null || employees.isEmpty()) {
//				add(new JLabel("Vælg dato og behandlere for at se kalender", SwingConstants.CENTER));
//				revalidate();
//				repaint();
//				return;
//			}
//			int durationMin = (selectedTreatment != null) ? selectedTreatment.getDurationMin() : 30;
//			List<Reservation >dayReservations; 
//		try {
//			dayReservations = resCtrl.getReservationsForDate(date);
//		} catch (DataAccessException e) {
//			dayReservations = new ArrayList<> ();
//		}
//		LocalTime startTime = LocalTime.of(8, 0); LocalTime endTime = LocalTime.of(17, 0); int totalSlots = 0; LocalTime t = startTime;
//		while(t.isBefore(endTime)) {
//			totalSlots++;
//			t = t.plusMinutes(15);
//		}
//		JPanel gridPanel = new JPanel(new GridBagLayout()); GridBagConstraints gbc = new GridBagConstraints(); gbc.fill = GridBagConstraints.BOTH; gbc.insets = new Insets(1, 1, 1, 1); gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.0; gbc.weighty = 0.0; JLabel lblTimeHeader = new JLabel("Tid", SwingConstants.CENTER); lblTimeHeader.setFont(new Font("SansSerif", Font.BOLD, 12)); gridPanel.add(lblTimeHeader, gbc);
//		for(int i = 0; i < employees.size(); i++) {
//			gbc.gridx = i + 1;
//			gbc.weightx = 1.0;
//			JLabel lblEmp = new JLabel(employees.get(i).getName(), SwingConstants.CENTER);
//			lblEmp.setFont(new Font("SansSerif", Font.BOLD, 12));
//			gridPanel.add(lblEmp, gbc);
//		}
//		for(int slot = 0; slot < totalSlots; slot++) {
//			LocalTime slotTime = startTime.plusMinutes(slot * 15);
//			gbc.gridx = 0;
//			gbc.gridy = slot + 1;
//			gbc.gridheight = 1;
//			gbc.weightx = 0.0;
//			gbc.weighty = 1.0;
//			JLabel lblTime = new JLabel(slotTime.toString(), SwingConstants.CENTER);
//			lblTime.setFont(new Font("SansSerif", Font.PLAIN, 10));
//			gridPanel.add(lblTime, gbc);
//		}
//		for(int empIdx = 0; empIdx < employees.size(); empIdx++) {
//			Employee emp = employees.get(empIdx);
//			int col = empIdx + 1;
//			int slotIndex = 0;
//			while(slotIndex < totalSlots) {
//				LocalTime slotTime = startTime.plusMinutes(slotIndex * 15);
//				int row = slotIndex + 1;
//				Reservation activeRes = getReservationCoveringSlot(dayReservations, emp.getId(), slotTime);
//				if(activeRes != null) {
//					LocalTime rStart = activeRes.getStartTime();
//					int rDuration = (activeRes.getTreatment() != null) ? activeRes.getTreatment().getDurationMin() : 30;
//					LocalTime rEnd = rStart.plusMinutes(rDuration);
//					long remainingMins = Duration.between(slotTime, rEnd).toMinutes();
//					int span = (int) Math.ceil(remainingMins / 15.0);
//					span = Math.min(span, totalSlots - slotIndex);
//					JButton btnReserved = new JButton();
//					btnReserved.setFocusPainted(false);
//					btnReserved.setFont(new Font("SansSerif", Font.BOLD, 11));
//					String treatName = (activeRes.getTreatment() != null) ? activeRes.getTreatment().getName() : "Optaget";
//					btnReserved.setText(treatName + " (" + rDuration + "m)");
//					btnReserved.setBackground(new Color(255, 235, 238));
//					btnReserved.setForeground(new Color(198, 40, 40));
//					btnReserved.setEnabled(false);
//					btnReserved.setToolTipText("Booket aftale: " + rStart + " - " + rEnd);
//					gbc.gridx = col;
//					gbc.gridy = row;
//					gbc.gridheight = span;
//					gbc.weightx = 1.0;
//					gbc.weighty = (double) span;
//					gridPanel.add(btnReserved, gbc);
//					slotIndex += span;
//				} else {
//					boolean fitsBeforeClosing = !slotTime.plusMinutes(durationMin).isAfter(endTime);
//					boolean isAvailable = fitsBeforeClosing && isSlotFreeInList(dayReservations, emp.getId(), slotTime, durationMin);
//					JButton btnSlot = new JButton();
//					btnSlot.setFocusPainted(false);
//					btnSlot.setFont(new Font("SansSerif", Font.PLAIN, 10));
//					if(isAvailable) {
//						btnSlot.setText("Ledig");
//						btnSlot.setBackground(new Color(232, 245, 233));
//						btnSlot.setForeground(new Color(46, 125, 50));
//						btnSlot.setToolTipText("Klik for at booke kl. " + slotTime + " (" + durationMin + " min)");
//						btnSlot.addActionListener(e -> {
//							try {
//								resCtrl.selectEmployee(emp.getId());
//								if(selectedTreatment != null) {
//									resCtrl.selectTreatment(selectedTreatment.getName());
//								}
//								resCtrl.selectDateAndTime(date, slotTime);
//								if(onTimeSelectedCallback != null) {
//									onTimeSelectedCallback.run();
//								}
//							} catch (DataAccessException ex) {
//								JOptionPane.showMessageDialog(this, "Fejl ved reservation: " + ex.getMessage());
//							}
//						});
//					} else {
//						btnSlot.setText("—");
//						btnSlot.setBackground(new Color(245, 245, 245));
//						btnSlot.setForeground(Color.LIGHT_GRAY);
//						btnSlot.setEnabled(false);
//						btnSlot.setToolTipText(fitsBeforeClosing ? "Tidspunktet overlapper med en anden booking" : "Ikke nok tid før lukketid");
//					}
//					gbc.gridx = col;
//					gbc.gridy = row;
//					gbc.gridheight = 1;
//					gbc.weightx = 1.0;
//					gbc.weighty = 1.0;
//					gridPanel.add(btnSlot, gbc);
//					slotIndex += 1;
//				}
//			}
//		}
//		add(new JScrollPane(gridPanel), BorderLayout.CENTER); revalidate(); repaint();
//	}
//	private Reservation getReservationCoveringSlot(List<Reservation> reservations, int employeeId, LocalTime slotTime) {
//		if(reservations == null) return null;
//		for(Reservation r: reservations) {
//			if(r.getEmployee() != null && r.getEmployee().getId() == employeeId) {
//				LocalTime rStart = r.getStartTime();
//				if(rStart == null) continue;
//				int rDuration = (r.getTreatment() != null) ? r.getTreatment().getDurationMin() : 30;
//				LocalTime rEnd = rStart.plusMinutes(rDuration);
//				if(!slotTime.isBefore(rStart) && slotTime.isBefore(rEnd)) {
//					return r;
//				}
//			}
//		}
//		return null;
//	}
//	private boolean isSlotFreeInList(List<Reservation> reservations, int employeeId, LocalTime slotTime, int durationMin) {
//		if(reservations == null || reservations.isEmpty()) {
//			return true;
//		}
//		LocalTime slotEnd = slotTime.plusMinutes(durationMin);
//		for(Reservation r: reservations) {
//			if(r.getEmployee() != null && r.getEmployee().getId() == employeeId) {
//				LocalTime rStart = r.getStartTime();
//				if(rStart == null) continue;
//				int rDuration = (r.getTreatment() != null) ? r.getTreatment().getDurationMin() : 30;
//				LocalTime rEnd = rStart.plusMinutes(rDuration);
//				if(slotTime.isBefore(rEnd) && slotEnd.isAfter(rStart)) {
//					return false;
//				}
//			}
//		}
//		return true;
//	}
//}