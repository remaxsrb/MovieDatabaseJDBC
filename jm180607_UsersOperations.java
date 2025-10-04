import rs.ac.bg.etf.sab.operations.UsersOperations;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class jm180607_UsersOperations implements UsersOperations {

    public Integer addUser (String username) {

        Integer id = null;

        if(doesUserExist(username)) return null;

        try {

            PreparedStatement stmt = DB.getInstance().getConnection().prepareStatement(
                    "INSERT INTO [User] (Username) VALUES (?)",
                    PreparedStatement.RETURN_GENERATED_KEYS
            );


            stmt.setString(1, username);
            int rows_inserted = stmt.executeUpdate();

            if (rows_inserted == 0) return id;

            ResultSet rs = stmt.getGeneratedKeys();

            if (rs.next()) id = rs.getInt(1);

            rs.close();
            stmt.close();


        }
        catch (SQLException e) {e.printStackTrace();}


        return id;
    }

    public Integer updateUser (Integer id, String newUsername) {

        Integer ret = null;

        try {

            PreparedStatement stmt = DB.getInstance().getConnection().prepareStatement(
                    "UPDATE [User] SET username = ? where idUser = ? "
            );

            stmt.setString(1, newUsername);
            stmt.setInt(2, id);

            int rows_updated= stmt.executeUpdate();

            if (rows_updated == 1)  ret = id;

            stmt.close();


        }
        catch (SQLException e) {e.printStackTrace();}

        return  ret;

    }


    public Integer removeUser (Integer id) {

        Integer ret = null;

        try {

            PreparedStatement stmt = DB.getInstance().getConnection().prepareStatement(
                    "DELETE FROM [User] where idUser = ? "
            );


            stmt.setInt(1, id);

            int rows_deleted = stmt.executeUpdate();

            if (rows_deleted == 1) ret = id;

            stmt.close();


        }
        catch (SQLException e) {e.printStackTrace();}


        return  ret;

    }


    public boolean doesUserExist (String username) {

        boolean exists = false;

        try {

            PreparedStatement stmt = DB.getInstance().getConnection().prepareStatement(
                    "SELECT 1 FROM [User] Where username =  ?"
            );

            stmt.setString(1, username);

            ResultSet rs = stmt.executeQuery();

            if(rs.next()) exists = true;

            rs.close();
            stmt.close();

        }
        catch (SQLException e) {e.printStackTrace();}

        return  exists;

    }


    public Integer getUserId (String username) {
        Integer id = null;

        try {

            PreparedStatement stmt = DB.getInstance().getConnection().prepareStatement(
                    "SELECT idUser FROM [User] Where username =  ?"
            );

            stmt.setString(1, username);

            ResultSet rs = stmt.executeQuery();

            if(rs.next()) id = rs.getInt(1);

            rs.close();
            stmt.close();

        }
        catch (SQLException e) {e.printStackTrace();}

        return id;
    }

    public List<Integer> getAllUserIds (){
        List<Integer> users = new ArrayList<>();

        try {

            PreparedStatement stmt = DB.getInstance().getConnection().prepareStatement(
                    "SELECT * FROM [User]"
            );

            ResultSet rs = stmt.executeQuery();

            while(rs.next()) users.add(rs.getInt(1));

            rs.close();
            stmt.close();

        }
        catch (SQLException e) {e.printStackTrace();}



        return users;

    }

    public List<Integer> getRecommendedMoviesFromFavoriteGenres(Integer userId) {
        List<Integer> recommendedMovies = new ArrayList<>();
        String sql = "SELECT f.idFilm\n" +
                "FROM Film f\n" +
                "JOIN FilmGenre fg ON f.idFilm = fg.idFilm\n" +
                "JOIN Rating r ON f.idFilm = r.idFilm\n" +
                "WHERE fg.idGenre IN (\n" +
                "    -- Favorite genres (average rating >= 8)\n" +
                "    SELECT fg2.idGenre\n" +
                "    FROM Rating r2\n" +
                "    JOIN FilmGenre fg2 ON r2.idFilm = fg2.idFilm\n" +
                "    WHERE r2.idUser = ?\n" +
                "    GROUP BY fg2.idGenre\n" +
                "    HAVING AVG(CAST(r2.Value AS FLOAT)) >= 8\n" +
                ")\n" +
                "AND f.idFilm NOT IN (\n" +
                "    -- Exclude rated movies\n" +
                "    SELECT idFilm FROM Rating WHERE idUser = ?\n" +
                ")\n" +
                "AND f.idFilm NOT IN (\n" +
                "    -- Exclude watchlisted movies\n" +
                "    SELECT idFilm FROM Playlist WHERE idUser = ?\n" +
                ")\n" +
                "GROUP BY f.idFilm\n" +
                "HAVING (\n" +
                "    (COUNT(r.idFilm) >= 4 AND AVG(CAST(r.Value AS FLOAT)) >= 7.5)\n" +
                "    OR\n" +
                "    (COUNT(r.idFilm) < 4 AND COUNT(r.idFilm) > 0 AND AVG(CAST(r.Value AS FLOAT)) >= 9)\n" +
                ")\n" +
                "ORDER BY AVG(CAST(r.Value AS FLOAT)) DESC, f.idFilm ASC;";
        try {
            PreparedStatement stmt = DB.getInstance().getConnection().prepareStatement(sql);
            stmt.setInt(1, userId);
            stmt.setInt(2, userId);
            stmt.setInt(3, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                recommendedMovies.add(rs.getInt("idFilm"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return recommendedMovies;
    }



    public Integer getRewards (Integer id) {

        int count = 0;

        try {

            PreparedStatement stmt = DB.getInstance().getConnection().prepareStatement(
                    "SELECT RewardCount FROM [User] Where idUser =  ?"
            );

            stmt.setInt(1, id);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) count = rs.getInt("RewardCount");


            rs.close();
            stmt.close();


        }
        catch (SQLException e) {e.printStackTrace();}


        return  count;

    }

    public List<String> getThematicSpecializations(Integer userId) {
        List<String> specializations = new ArrayList<>();
        String sql = "SELECT DISTINCT ft.Tag " +
                "FROM Rating r " +
                "JOIN FilmTag ft ON r.idFilm = ft.idFilm " +
                "WHERE r.idUser = ? AND r.Value >= 8 " +
                "GROUP BY ft.Tag " +
                "HAVING COUNT(DISTINCT ft.idFilm) >= 2";
        try (PreparedStatement stmt = DB.getInstance().getConnection().prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    specializations.add(rs.getString("Tag"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return specializations;
    }



    public String getUserDescription(Integer userID) {
        String query = "SELECT CASE " +
                "WHEN COUNT(DISTINCT r.idFilm) < 10 THEN 'undefined' " +
                "WHEN COUNT(DISTINCT ft.Tag) >= 10 THEN 'curious' " +
                "ELSE 'focused' " +
                "END AS UserDescription " +
                "FROM Rating r " +
                "LEFT JOIN FilmTag ft ON r.idFilm = ft.idFilm " +
                "WHERE r.idUser = ?";

        try (PreparedStatement stmt = DB.getInstance().getConnection().prepareStatement(query)) {
            stmt.setInt(1, userID);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getString("UserDescription");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }


}
