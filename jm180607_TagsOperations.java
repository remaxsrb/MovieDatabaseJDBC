import rs.ac.bg.etf.sab.operations.TagsOperations;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class jm180607_TagsOperations implements TagsOperations {


    public Integer addTag(Integer movieID, String tag) {

        Integer ret = null;


        try
        {
            PreparedStatement stmt = DB.getInstance().getConnection().prepareStatement(
                    " SELECT 1 FROM Film WHERE IdFIlm = ?");

            stmt.setInt(1, movieID);

            ResultSet rs = stmt.executeQuery();

            if (!rs.next()) return ret;

        }
        catch (SQLException e) {e.printStackTrace();}

        try
        {
            PreparedStatement stmt = DB.getInstance().getConnection().prepareStatement(
                    " SELECT 1 FROM FilmTag WHERE IdFIlm = ? AND Tag = ?");

            stmt.setInt(1, movieID);
            stmt.setString(2, tag);


            ResultSet rs = stmt.executeQuery();

            if (rs.next()) return ret;

        }
        catch (SQLException e) {e.printStackTrace();}


        try {

            PreparedStatement stmt = DB.getInstance().getConnection().prepareStatement(
                    " INSERT INTO FilmTag (IdFilm, Tag) VALUES (? ,? )");

            stmt.setInt(1, movieID);
            stmt.setString(2, tag);

            int rows_inserted = stmt.executeUpdate();

            if(rows_inserted > 0) ret = movieID;

            stmt.close();

        }
        catch (SQLException e) {e.printStackTrace();}

        return ret;
    }

    public Integer removeTag(Integer movieID, String tag) {

        Integer ret = null;

        try {

            PreparedStatement stmt = DB.getInstance().getConnection().prepareStatement(
                    "DELETE FROM FilmTag Where idFilm = ? AND Tag = ?"
            );

            stmt.setInt(1, movieID);
            stmt.setString(2, tag);

            int rowsDeleted = stmt.executeUpdate();
            if(rowsDeleted > 0)  ret =  movieID;

            stmt.close();

        }
        catch (SQLException e) {e.printStackTrace();}


        return ret;

    }

    public int removeAllTagsForMovie(Integer movieID) {

        int rowsDeleted = 0;

        try {

            PreparedStatement stmt = DB.getInstance().getConnection().prepareStatement(
                    "DELETE FROM FilmTag Where idFilm = ?"
            );

            stmt.setInt(1, movieID);

            rowsDeleted = stmt.executeUpdate();
            stmt.close();

        }
        catch (SQLException e) {e.printStackTrace();}


        return rowsDeleted;
    }

    public boolean hasTag(Integer movieId, String tag) {

        boolean hasTag = false;

        try {

            PreparedStatement stmt = DB.getInstance().getConnection().prepareStatement(
                    "SELECT 1 FROM FilmTag WHERE idFIlm = ? and Tag = ?"
            );

            stmt.setInt(1, movieId);
            stmt.setString(2, tag);

            ResultSet rs = stmt.executeQuery();

            if  (rs.next()) hasTag = true;
            rs.close();
            stmt.close();

        }
        catch (SQLException e) {e.printStackTrace();}

        return  hasTag;

    }

    public List<String> getTagsForMovie(Integer movieID) {

        List<String> tags = new ArrayList<>();

        try {

            PreparedStatement stmt = DB.getInstance().getConnection().prepareStatement(
                    "SELECT DISTINCT Tag FROM FilmTag WHERE  idFilm = ?"
            );

            stmt.setInt(1, movieID);

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) tags.add(rs.getString(1));

            rs.close();
            stmt.close();


        }
        catch (SQLException e) {e.printStackTrace();}

        return tags;

    }

    public List<Integer> getMovieIdsByTag(String tag) {

        List<Integer> movies = new ArrayList<>();

        try {

            PreparedStatement stmt = DB.getInstance().getConnection().prepareStatement(
                    "SELECT DISTINCT idFilm FROM FilmTag WHERE Tag = ?"
            );

            stmt.setString(1, tag);

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) movies.add(rs.getInt(1));

            rs.close();
            stmt.close();

        }
        catch (SQLException e) {e.printStackTrace();}

        return movies;

    }

    public List<String> getAllTags() {

        List<String> tags = new ArrayList<>();

        try {

            PreparedStatement stmt = DB.getInstance().getConnection().prepareStatement(
                    "SELECT DISTINCT Tag FROM FilmTag"
            );

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) tags.add(rs.getString(1));

            rs.close();
            stmt.close();

        }
        catch (SQLException e) {e.printStackTrace();}

        return tags;

    }




}
