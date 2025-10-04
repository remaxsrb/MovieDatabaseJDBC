import rs.ac.bg.etf.sab.operations.RatingsOperations;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class jm180607_RatingsOperations implements RatingsOperations {


    @Override
    public boolean addRating(Integer userId, Integer movieId, Integer value) {
        String existsSql = "SELECT * FROM Rating WHERE idUser = ? AND idFilm = ?";
        String insertSql = "INSERT INTO Rating (idUser, idFilm, Value) VALUES (?, ?, ?)";

        // Check if user already rated the film
        try (PreparedStatement stExists = DB.getInstance().getConnection().prepareStatement(existsSql)) {
            stExists.setInt(1, userId);
            stExists.setInt(2, movieId);
            try (ResultSet rs = stExists.executeQuery()) {
                if (rs.next()) {
                    return false;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }

        // Attempt to insert rating
        try (PreparedStatement stInsert = DB.getInstance().getConnection().prepareStatement(insertSql)) {
            stInsert.setInt(1, userId);
            stInsert.setInt(2, movieId);
            stInsert.setInt(3, value);

            stInsert.executeUpdate();

            // Call reward stored procedure after successful insert
            callRewardSP(userId, movieId);

            return true; // insert succeeded
        }catch (SQLException ex) {
            System.err.println("SQLException: " + ex.getMessage() + ", SQLState: " + ex.getSQLState() + ", ErrorCode: " + ex.getErrorCode());
            ex.printStackTrace();
            if (ex.getMessage() != null && ex.getMessage().contains("Blocked:")) {
                return false;
            }
            return false;
        }
    }




    @Override
    public boolean updateRating(Integer userID, Integer movieID, Integer newScore) {

        boolean updated = false;
        try {
            PreparedStatement stmt = DB.getInstance().getConnection().prepareStatement(
                    "UPDATE Rating SET Value = ? WHERE idUser = ? AND idFilm = ?");
            stmt.setInt(1, newScore);
            stmt.setInt(2, userID);
            stmt.setInt(3, movieID);
            updated = stmt.executeUpdate() == 1;

            if(updated) callRewardSP(userID, movieID);


            stmt.close();

        }catch (SQLException ex) {
            System.err.println("SQLException: " + ex.getMessage() + ", SQLState: " + ex.getSQLState() + ", ErrorCode: " + ex.getErrorCode());
            ex.printStackTrace();
            if (ex.getMessage() != null && ex.getMessage().contains("Blocked:")) {
                return false;
            }
            return false;
        }

        return updated;
    }

    @Override
    public boolean removeRating(Integer userID, Integer movieID) {
        boolean removed = false;
        try {
            PreparedStatement stmt = DB.getInstance().getConnection().prepareStatement(
                    "DELETE FROM Rating WHERE idUser = ? AND idFilm = ?");
            stmt.setInt(1, userID);
            stmt.setInt(2, movieID);
            removed = stmt.executeUpdate() == 1;
            stmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return removed;
    }

    @Override
    public Integer getRating(Integer userID, Integer movieID) {
        Integer rating = null;
        try {
            PreparedStatement stmt = DB.getInstance().getConnection().prepareStatement(
                    "SELECT Value FROM Rating WHERE idUser = ? AND idFilm = ?");
            stmt.setInt(1, userID);
            stmt.setInt(2, movieID);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) rating = rs.getInt(1);
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return rating;
    }

    @Override
    public List<Integer> getRatedMoviesByUser(Integer userID) {
        return selectList("SELECT idFilm FROM Rating WHERE idUser = ?", userID);
    }

    @Override
    public List<Integer> getUsersWhoRatedMovie(Integer movieID) {
        return selectList("SELECT idUser FROM Rating WHERE idFilm = ?", movieID);
    }

    // Helper: check if user already rated a movie
    private boolean exists(Integer userID, Integer movieID) {
        boolean exists = false;
        try {
            PreparedStatement stmt = DB.getInstance().getConnection().prepareStatement(
                    "SELECT 1 FROM Rating WHERE idUser = ? AND idFilm = ?");
            stmt.setInt(1, userID);
            stmt.setInt(2, movieID);
            ResultSet rs = stmt.executeQuery();
            exists = rs.next();
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return exists;
    }



    private void callRewardSP(Integer userId, Integer movieId) {
        try (CallableStatement cs = DB.getInstance().getConnection().prepareCall("{call SP_REWARD_USER_(?, ?)}")) {
            cs.setInt(1, userId);
            cs.setInt(2, movieId);
            cs.execute();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }


    // Generic helper to select integer list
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
