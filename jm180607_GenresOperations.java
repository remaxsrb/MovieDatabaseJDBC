import rs.ac.bg.etf.sab.operations.GenresOperations;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class jm180607_GenresOperations implements GenresOperations {

    @Override
    public Integer addGenre(String name) {
        Integer id = null;
        Connection conn = DB.getInstance().getConnection();

        try {
            // Check if genre already exists
            PreparedStatement stmt = conn.prepareStatement("SELECT idGenre FROM Genre WHERE name = ?");
            stmt.setString(1, name);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                id = rs.getInt(1);
                rs.close();
                stmt.close();
                return null; // Return null if duplicate
            }
            rs.close();
            stmt.close();

            // Insert genre
            stmt = conn.prepareStatement("INSERT INTO Genre (name) VALUES (?)", Statement.RETURN_GENERATED_KEYS);
            stmt.setString(1, name);
            stmt.executeUpdate();
            rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                id = rs.getInt(1);
            }
            rs.close();
            stmt.close();

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return id;
    }

    @Override
    public boolean doesGenreExist(String name) {
        boolean exists = false;
        try {
            PreparedStatement stmt = DB.getInstance().getConnection().prepareStatement(
                    "SELECT 1 FROM Genre WHERE name = ?");
            stmt.setString(1, name);
            ResultSet rs = stmt.executeQuery();
            exists = rs.next();
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return exists;
    }

    @Override
    public Integer getGenreId(String name) {
        Integer id = null;
        try {
            PreparedStatement stmt = DB.getInstance().getConnection().prepareStatement(
                    "SELECT idGenre FROM Genre WHERE name = ?");
            stmt.setString(1, name);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) id = rs.getInt(1);
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return id;
    }

    @Override
    public List<Integer> getAllGenreIds() {
        return selectList("SELECT idGenre FROM Genre");
    }

    @Override
    public Integer removeGenre(Integer id) {
        try {
            PreparedStatement stmt = DB.getInstance().getConnection().prepareStatement(
                    "DELETE FROM Genre WHERE idGenre = ?");
            stmt.setInt(1, id);
            int deleted = stmt.executeUpdate();
            stmt.close();
            return deleted > 0 ? id : null;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public Integer updateGenre(Integer id, String newName) {
        try {
            PreparedStatement stmt = DB.getInstance().getConnection().prepareStatement(
                    "UPDATE Genre SET name = ? WHERE idGenre = ?");
            stmt.setString(1, newName);
            stmt.setInt(2, id);
            int updated = stmt.executeUpdate();
            stmt.close();
            return updated > 0 ? id : null;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    // Helper method to reduce repetition
    private List<Integer> selectList(String query, Object... params) {
        List<Integer> list = new ArrayList<>();
        try {
            PreparedStatement stmt = DB.getInstance().getConnection().prepareStatement(query);
            for (int i = 0; i < params.length; i++) {
                stmt.setObject(i + 1, params[i]);
            }
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) list.add(rs.getInt(1));
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
