import rs.ac.bg.etf.sab.operations.WatchlistsOperations;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class jm180607_WatchlistsOperations implements WatchlistsOperations {

     public boolean addMovieToWatchlist (Integer userID, Integer movieID) {

         boolean inserted = false;

         if(isMovieInWatchlist(userID, movieID)) return inserted;

         try {
             PreparedStatement stmt = DB.getInstance().getConnection()
                     .prepareStatement("SELECT 1 FROM Film WHERE IdFilm = ?");
             stmt.setInt(1, movieID);
             ResultSet rs = stmt.executeQuery();
             if (!rs.next()) {
                 rs.close(); stmt.close();
                 return false;
             }
             rs.close(); stmt.close();
         }
         catch (SQLException e) {e.printStackTrace();}

        try {
           PreparedStatement stmt = DB.getInstance().getConnection()
                    .prepareStatement("SELECT 1 FROM [User] WHERE IdUser = ?");
            stmt.setInt(1, userID);
           ResultSet rs = stmt.executeQuery();
            if (!rs.next()) {
                rs.close(); stmt.close();
                return false;
            }
            rs.close(); stmt.close();
        }
        catch (SQLException e) {e.printStackTrace();}


         try {

             PreparedStatement stmt = DB.getInstance().getConnection().prepareStatement(
               " INSERT  INTO Playlist (IdFilm, IdUser) VALUES (?, ?)"
             );

             stmt.setInt(1, movieID);
             stmt.setInt(2, userID);

             int res = stmt.executeUpdate();

             if(res == 1) inserted = true;

             stmt.close();

         }
         catch (SQLException e) {e.printStackTrace();}


         return  inserted;

     }

    public boolean removeMovieFromWatchlist (Integer userID, Integer movieID) {

        boolean deleted = false;

        try {

            PreparedStatement stmt = DB.getInstance().getConnection().prepareStatement(
                    "DELETE FROM Playlist WHERE idFilm = ? AND idUser = ?"
            );

            stmt.setInt(1, movieID);
            stmt.setInt(2, userID);

            int rowsDeleted = stmt.executeUpdate();

            if(rowsDeleted == 1) deleted = true;

            stmt.close();

        }
        catch (SQLException e) {e.printStackTrace();}


        return  deleted;

    }

    public boolean isMovieInWatchlist (Integer userID, Integer movieID) {

         boolean exists = false;

        try {

            PreparedStatement stmt = DB.getInstance().getConnection().prepareStatement(
                    "SELECT * FROM Playlist WHERE idFilm = ? AND idUser = ?"
            );

            stmt.setInt(1, movieID);
            stmt.setInt(2, userID);

            ResultSet rs = stmt.executeQuery();

            if(rs.next()) exists = true;

            rs.close();
            stmt.close();

        }
        catch (SQLException e) {e.printStackTrace();}


        return  exists;

    }

    public List<Integer> getMoviesInWatchlist (Integer userID) {

         List <Integer> movies = new ArrayList<>();

        try {

            PreparedStatement stmt = DB.getInstance().getConnection().prepareStatement(
                    "SELECT IdFilm FROM Playlist WHERE idUser = ?"
            );

            stmt.setInt(1, userID);

            ResultSet rs = stmt.executeQuery();

            while(rs.next()) movies.add(rs.getInt(1));

            rs.close();
            stmt .close();

        }
        catch (SQLException e) {e.printStackTrace();}


        return  movies;

    }

    public List<Integer> getUsersWithMovieInWatchlist (Integer movieID) {

        List <Integer> users = new ArrayList<>();

        try {

            PreparedStatement stmt = DB.getInstance().getConnection().prepareStatement(
                    "SELECT idUser FROM Playlist WHERE IdFilm = ?"
            );

            stmt.setInt(1, movieID);

            ResultSet rs = stmt.executeQuery();

            while(rs.next()) users.add(rs.getInt(1));

            rs.close();
            stmt.close();

        }
        catch (SQLException e) {e.printStackTrace();}


        return  users;

    }

}
