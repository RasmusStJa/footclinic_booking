package db;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

// husk implementeres som singleton
public class DBConnection {
	
	private Connection connection = null;
	private static DBConnection dbConnection;
	
//	DB Config
	private static final String DB_NAME = "DMA-CSD-V26_10730816";
	private static final String SERVER_ADDRESS = "hildur.ucn.dk";
	private static final int SERVER_PORT = 1433;
	private static final String USERNAME = "DMA-CSD-V26_10730816";
	private static final String PASSWORD = "Password1!";
	
	private DBConnection() throws DataAccessException {
		connect();
	}
	
	/**
	* Opretter eller genetablerer JDBC-forbindelsen til SQL Server.
	*
	* BEMÆRK: Holdes i sin egen metode (adskilt fra konstruktøren), så getInstance() 
	* direkte kan genetablere en afbrudt eller lukket forbindelse på den eksisterende 
	* Singleton-instans uden at oprette et nyt Java-objekt. 
	*/

	private void connect() throws DataAccessException {
		String connectionString = String.format(
				"jdbc:sqlserver://%s:%d;databaseName=%s;user=%s;password=%s;encrypt=false", SERVER_ADDRESS, SERVER_PORT,
				DB_NAME, USERNAME, PASSWORD);
		
		try {
			connection = DriverManager.getConnection(connectionString);
		} catch (SQLException e) {
			throw new DataAccessException(
				String.format("Could not connect to database %s@%s:%d user %s. Connection string was: %s", DB_NAME,
				SERVER_ADDRESS, SERVER_PORT, USERNAME,
				connectionString.substring(0, connectionString.length() - PASSWORD.length()) + "...."),
				e);
		}
	}
	
	public static synchronized DBConnection getInstance() throws DataAccessException {
		if (dbConnection == null) {
			dbConnection = new DBConnection();
		} else {
			Connection conn = dbConnection.getConnection();
			try {
				if (conn == null || conn.isClosed()) {
					dbConnection.connect(); //genåbn hvis forbindelsen er lukket
				}
			} catch (SQLException e) {
				throw new DataAccessException("Fejl ved genåbning af databaseforbindelse.", e);
			}
		}
		return dbConnection;
	}
	
	// returnerer den aktive forbindelse
	public Connection getConnection() {
		return connection;
	}
	
	// kontrollere nedlukning af forbindelsen
	public void disconnect() throws DataAccessException {
		try {
			if (connection != null && !connection.isClosed()) {
				connection.close();
			}
		} catch (SQLException e) {
			throw new DataAccessException("Fejl ved lukning af databaseforbindelsen.", e);
		}
	}
	
	// -- TRANSAKTIONSSTYRING --
	public void startTransaction() throws SQLException {
		if (connection != null) {
			connection.setAutoCommit(false);
		}
	}
	
	public void commitTransaction() throws SQLException {
		if (connection != null) {
			connection.commit();
			connection.setAutoCommit(true);
		}
	}
	
	public void rollbackTransaction() throws SQLException {
		if (connection != null) {
			connection.rollback();
			connection.setAutoCommit(true);
		}
	}
	
	// -- metoder for hjælp til INSERT med IDENTITY (fx. PK ID's) --
	
	// primær metode til INSERT i databaselaget.
	// mere sikker mod SQL Injection
	public int executeInsertWithIdentity(PreparedStatement ps) throws SQLException {
		int res = -1;
		try {
			res = ps.executeUpdate();
			if (res > 0) {
				try (ResultSet rs = ps.getGeneratedKeys()) {
					if (rs.next()) {
						res = rs.getInt(1); // returnerer nyligt genereret ID SQL Server
					}
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
			throw e;
		}
		return res;
	}
	
	// alternativ metode til INSERT i databaselaget.
	// mindre sikker mod SQL Injection
	public int executeInsertWithIdentity(String sql) throws SQLException {
		int res = -1;
		try (Statement s = connection.createStatement()) {
			res = s.executeUpdate(sql, Statement.RETURN_GENERATED_KEYS);
			if (res > 0) {
				try (ResultSet rs = s.getGeneratedKeys()) {
					if (rs.next()) {
						res = rs.getInt(1);
					}
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
			throw e;
		}
		return res;
	}
	
//	bruges til UPDATE- og DELETE-handlinger
//	returnerer en heltals værdi med res som repræsentere antallet påvirkede rækker
	public int executeUpdate(String sql) throws SQLException {
		int res = -1;
		try (Statement s = connection.createStatement()) {
			res = s.executeUpdate(sql);
		} catch (SQLException e) {
			e.printStackTrace();
			throw e;
		}
		return res;
	}
	
	// udskriver database metadata (evt brugbar til debugging)
	public void printMetadata() throws SQLException {
		if (connection != null) {
			DatabaseMetaData metadata = connection.getMetaData();
			System.out.println("Database Name: " + metadata.getDatabaseProductName());
			System.out.println("Database Version: " + metadata.getDatabaseProductVersion());
			System.out.println("Logged User: " + metadata.getUserName());
			System.out.println("JDBC Driver: " + metadata.getDriverName());
		}
	}
}
