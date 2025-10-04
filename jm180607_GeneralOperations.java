import rs.ac.bg.etf.sab.operations.GeneralOperations;

import java.sql.SQLException;
import java.sql.Statement;

public class jm180607_GeneralOperations implements GeneralOperations {
    public void eraseAll() {
        String erase_JointMovieGenre = "DELETE FROM FilmGenre";
        String erase_JointMovieTag = "DELETE FROM FilmTag";
        String erase_Ratings = "DELETE FROM Rating";
        String erase_Watchlists = "DELETE FROM Playlist";
        String erase_Movies = "DELETE FROM Film";
        String erase_User = "DELETE FROM [User]";
        String erase_Genre = "DELETE FROM Genre";



        try {
            Statement stmt = DB.getInstance().getConnection().createStatement();

            int num_of_row_changed = stmt.executeUpdate(erase_JointMovieGenre);
            num_of_row_changed = stmt.executeUpdate(erase_JointMovieTag);
            num_of_row_changed = stmt.executeUpdate(erase_Ratings);
            num_of_row_changed = stmt.executeUpdate(erase_Watchlists);
            num_of_row_changed = stmt.executeUpdate(erase_Movies);
            num_of_row_changed = stmt.executeUpdate(erase_User);
            num_of_row_changed = stmt.executeUpdate(erase_Genre);
            stmt.close();


        } catch (SQLException e) {e.printStackTrace();}


    }
}
