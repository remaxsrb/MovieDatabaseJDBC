import rs.ac.bg.etf.sab.operations.MoviesOperations;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class jm180607_MoviesOperations implements MoviesOperations {

    @Override
    public Integer addMovie(String title, Integer genreID, String director) {
        Integer movieId = null;
        Connection conn = DB.getInstance().getConnection();

        try {
            // Check if movie exists
            PreparedStatement stmt = conn.prepareStatement(
                    "SELECT idFilm FROM Film WHERE Title = ? AND Director = ?");
            stmt.setString(1, title);
            stmt.setString(2, director);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                movieId = rs.getInt(1);
                rs.close();
                stmt.close();
                return movieId;
            }
            rs.close();
            stmt.close();

            // Insert movie
            stmt = conn.prepareStatement(
                    "INSERT INTO Film (Title, Director) VALUES (?, ?)", Statement.RETURN_GENERATED_KEYS);
            stmt.setString(1, title);
            stmt.setString(2, director);
            stmt.executeUpdate();
            rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                movieId = rs.getInt(1);
            } else {
                rs.close();
                stmt.close();
                return null;
            }
            rs.close();
            stmt.close();

            // Validate genre
            stmt = conn.prepareStatement("SELECT 1 FROM Genre WHERE idGenre = ?");
            stmt.setInt(1, genreID);
            rs = stmt.executeQuery();
            if (!rs.next()) {
                rs.close();
                stmt.close();
                return null;
            }
            rs.close();
            stmt.close();

            // Insert into FilmGenre
            stmt = conn.prepareStatement("INSERT INTO FilmGenre (IdFilm, IdGenre) VALUES (?, ?)");
            stmt.setInt(1, movieId);
            stmt.setInt(2, genreID);
            stmt.executeUpdate();
            stmt.close();

        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }

        return movieId;
    }

    @Override
    public Integer addGenreToMovie(Integer movieID, Integer genreID) {
        Connection conn = DB.getInstance().getConnection();
        try {
            // Check movie exists
            PreparedStatement stmt = conn.prepareStatement("SELECT 1 FROM Film WHERE idFilm = ?");
            stmt.setInt(1, movieID);
            ResultSet rs = stmt.executeQuery();
            if (!rs.next()) { rs.close(); stmt.close(); return null; }
            rs.close();
            stmt.close();

            // Check genre exists
            stmt = conn.prepareStatement("SELECT 1 FROM Genre WHERE idGenre = ?");
            stmt.setInt(1, genreID);
            rs = stmt.executeQuery();
            if (!rs.next()) { rs.close(); stmt.close(); return null; }
            rs.close();
            stmt.close();

            // Check already linked
            stmt = conn.prepareStatement("SELECT 1 FROM FilmGenre WHERE idFilm = ? AND idGenre = ?");
            stmt.setInt(1, movieID);
            stmt.setInt(2, genreID);
            rs = stmt.executeQuery();
            if (rs.next()) { rs.close(); stmt.close(); return null; }
            rs.close();
            stmt.close();

            // Insert link
            stmt = conn.prepareStatement("INSERT INTO FilmGenre (IdFilm, IdGenre) VALUES (?, ?)");
            stmt.setInt(1, movieID);
            stmt.setInt(2, genreID);
            stmt.executeUpdate();
            stmt.close();

        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }

        return movieID;
    }

    @Override
    public Integer removeGenreFromMovie(Integer movieID, Integer genreID) {
        try {
            PreparedStatement stmt = DB.getInstance().getConnection()
                    .prepareStatement("DELETE FROM FilmGenre WHERE IdFilm = ? AND IdGenre = ?");
            stmt.setInt(1, movieID);
            stmt.setInt(2, genreID);
            int deleted = stmt.executeUpdate();
            stmt.close();
            return deleted > 0 ? movieID : null;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public Integer updateMovieTitle(Integer id, String newTitle) {
        return updateField("Title", newTitle, id);
    }

    @Override
    public Integer updateMovieDirector(Integer id, String newDirector) {
        return updateField("Director", newDirector, id);
    }

    private Integer updateField(String field, String value, Integer id) {
        try {
            PreparedStatement stmt = DB.getInstance().getConnection()
                    .prepareStatement("UPDATE Film SET " + field + " = ? WHERE IdFilm = ?");
            stmt.setString(1, value);
            stmt.setInt(2, id);
            int updated = stmt.executeUpdate();
            stmt.close();
            return updated > 0 ? id : null;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public Integer removeMovie(Integer id) {
        try {
            PreparedStatement stmt = DB.getInstance().getConnection().prepareStatement("DELETE FROM FilmGenre WHERE IdFilm = ?");
            stmt.setInt(1, id);
            stmt.executeUpdate();
            stmt.close();

            stmt = DB.getInstance().getConnection().prepareStatement("DELETE FROM Film WHERE IdFilm = ?");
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
    public List<Integer> getMovieIds(String title, String director) {
        return selectList("SELECT IdFilm FROM Film WHERE Title = ? AND Director = ?", title, director);
    }

    @Override
    public List<Integer> getAllMovieIds() {
        return selectList("SELECT IdFilm FROM Film");
    }

    @Override
    public List<Integer> getMovieIdsByGenre(Integer genreId) {
        return selectList("SELECT IdFilm FROM FilmGenre WHERE IdGenre = ?", genreId);
    }

    @Override
    public List<Integer> getGenreIdsForMovie(Integer movieId) {
        return selectList("SELECT IdGenre FROM FilmGenre WHERE IdFilm = ?", movieId);
    }

    @Override
    public List<Integer> getMovieIdsByDirector(String director) {
        return selectList("SELECT IdFilm FROM Film WHERE Director = ?", director);
    }

    private List<Integer> selectList(String query, Object... params) {
        List<Integer> result = new ArrayList<>();
        try {
            PreparedStatement stmt = DB.getInstance().getConnection().prepareStatement(query);
            for (int i = 0; i < params.length; i++)
                stmt.setObject(i + 1, params[i]);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) result.add(rs.getInt(1));
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }
}
