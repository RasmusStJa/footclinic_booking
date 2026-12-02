package qTest;

import db.PatientDAO;
import db.PatientDB;
import db.DataAccessException;
import model.Patient;

public class DirectDAOTest {

	public static void main(String[] args) {
		System.out.println("=== TEST AF DATABASELAGET (UDEN CONTROLLER) ===");

		try {
			// 1\. Instansier DAO'en direkte uden om controlleren
			PatientDAO patientDAO = new PatientDB();

			// 2\. Kald databasen direkte med et test-telefonnummer
			String testPhone = "20112233"; // Erstat med et tlf.nr. i din SQL testdata
			Patient p = patientDAO.findPatientByPhone(testPhone);

			if (p != null) {
				System.out.println("✓ SUCCES: DB-forbindelse og SQL-query virker 100 %!");
				System.out.println("Fundet fra SQL Server: " + p.getName() + " (By: " + p.getCity() + ")");
			} else {
				System.out.println("⚠ DB-forbindelsen virker, men der blev ikke fundet nogen patient med tlf: " + testPhone);
			} 
			
		} catch (DataAccessException e) {
			System.err.println("✗ FEJL I DATABASELAGET: " + e.getMessage()); if (e.getCause() != null) { e.getCause().printStackTrace();
			}
		}
	}
}