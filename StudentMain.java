import rs.ac.bg.etf.sab.operations.*;
import rs.ac.bg.etf.sab.tests.TestHandler;
import rs.ac.bg.etf.sab.tests.TestRunner;

public class StudentMain {
    public static void main(String[] args) throws Exception {
        GeneralOperations generalOperations = new jm180607_GeneralOperations();
        GenresOperations genresOperations = new jm180607_GenresOperations();
        MoviesOperations moviesOperations = new jm180607_MoviesOperations();
        RatingsOperations ratingsOperation = new jm180607_RatingsOperations();
        TagsOperations tagsOperations = new jm180607_TagsOperations();
        UsersOperations usersOperations = new jm180607_UsersOperations();
        WatchlistsOperations watchlistsOperations = new jm180607_WatchlistsOperations();

        TestHandler.createInstance(
                genresOperations,
                moviesOperations,
                ratingsOperation,
                tagsOperations,
                usersOperations,
                watchlistsOperations,
                generalOperations);
        TestRunner.runTests();
    }
}