package org.example;

import java.sql.*;

public class Filme_SQLite {
	private static final String URL = "jdbc:sqlite:movies.db";

	private static void clearTable(Connection connection) throws SQLException {
		try (Statement statement = connection.createStatement()) {
			statement.execute("DELETE FROM movies");
			statement.execute("DELETE FROM sqlite_sequence WHERE name='movies'"); // reset auto-increment
			System.out.println("Table cleared.");
		}
	}

	public static void main(String[] args) {
		try (Connection connection = DriverManager.getConnection(URL)) {
			System.out.println("Connected to SQLite database.\n");

			createTable(connection);
			clearTable(connection);

			insertMovie(connection, "Inception", "cool");
			insertMovie(connection, "Madagascar", "animation");
			insertMovie(connection, "It", "horror");

			System.out.println("=== ALL MOVIES AFTER INSERT ===");
			printAllMovies(connection);

			updateMovieGenre(connection, 2, "exceptional");
			System.out.println("\n=== ALL MOVIES AFTER UPDATE ===");
			printAllMovies(connection);

			deleteMovie(connection, 1);
			System.out.println("\n=== ALL MOVIES AFTER DELETE ===");
			printAllMovies(connection);

		} catch (Exception e) {
			e.printStackTrace();
		}
	}


	private static void createTable(Connection connection) throws SQLException {
		String sql = """
            CREATE TABLE IF NOT EXISTS movies (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title VARCHAR(100) NOT NULL,
                genre VARCHAR(100) NOT NULL
            )
            """;
		try (Statement statement = connection.createStatement()) {
			statement.execute(sql);
			System.out.println("Table 'movies' created (or already exists).");
		}
	}

	private static void insertMovie(Connection connection, String title, String genre) throws SQLException {
		String sql = "INSERT INTO movies (title, genre) VALUES (?, ?)";
		try (PreparedStatement ps = connection.prepareStatement(sql)) {
			ps.setString(1, title);
			ps.setString(2, genre);
			ps.executeUpdate();
			System.out.println("Inserted: " + title);
		}
	}

	private static void printAllMovies(Connection connection) throws SQLException {
		String sql = "SELECT id, title, genre FROM movies ORDER BY id";
		try (PreparedStatement ps = connection.prepareStatement(sql);
			 ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				System.out.println(
						rs.getInt("id") + " | " +
								rs.getString("title") + " | " +
								rs.getString("genre")
				);
			}
		}
	}

	private static void updateMovieGenre(Connection connection, int id, String newGenre) throws SQLException {
		String sql = "UPDATE movies SET genre = ? WHERE id = ?";
		try (PreparedStatement ps = connection.prepareStatement(sql)) {
			ps.setString(1, newGenre);
			ps.setInt(2, id);
			ps.executeUpdate();
			System.out.println("Updated Movie id " + id);
		}
	}

	private static void deleteMovie(Connection connection, int id) throws SQLException {
		String sql = "DELETE FROM movies WHERE id = ?";
		try (PreparedStatement ps = connection.prepareStatement(sql)) {
			ps.setInt(1, id);
			ps.executeUpdate();
			System.out.println("Deleted Movie id " + id);
		}
	}
}