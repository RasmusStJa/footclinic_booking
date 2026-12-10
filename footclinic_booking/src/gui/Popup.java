package gui;

import javax.swing.*;

public abstract class Popup {
	static private void General(JPanel panel, String msg, String title, int type) {
		JOptionPane.showMessageDialog(panel, msg, title, type);
	}
	
	static public void error(JPanel panel, String msg) {
		General(panel, msg, "Fejl", JOptionPane.ERROR_MESSAGE);
	}
	static public void info(JPanel panel, String msg) {
		General(panel, msg, "Info", JOptionPane.INFORMATION_MESSAGE);
	}
	static public void warning(JPanel panel, String msg) {
		General(panel, msg, "Advarsel" ,JOptionPane.WARNING_MESSAGE);
	}
}
