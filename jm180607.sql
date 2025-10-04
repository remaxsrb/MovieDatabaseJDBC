CREATE TABLE [Film] (
	[idFilm] INTEGER NOT NULL IDENTITY UNIQUE,
	[Title] NVARCHAR(100) NOT NULL,
	[Director] NVARCHAR(100) NOT NULL,
	PRIMARY KEY([idFilm])
);
GO

CREATE TABLE [User] (
	[idUser] INTEGER NOT NULL IDENTITY UNIQUE,
	[Username] NVARCHAR(100) NOT NULL,
	[RewardCount] INTEGER NOT NULL DEFAULT 0,
	PRIMARY KEY([idUser])
);
GO

CREATE TABLE [Genre] (
	[idGenre] INTEGER NOT NULL IDENTITY UNIQUE,
	[Name] NVARCHAR(100) NOT NULL,
	PRIMARY KEY([idGenre])
);
GO

CREATE TABLE [FilmGenre] (
	[idFilm] INTEGER NOT NULL,
	[idGenre] INTEGER NOT NULL,
	PRIMARY KEY([idFilm], [idGenre])
);
GO

CREATE TABLE [FilmTag] (
	[idFilm] INTEGER NOT NULL,
	[Tag] NVARCHAR(100) NOT NULL,
	PRIMARY KEY([idFilm], [Tag])
);
GO

CREATE TABLE [Rating] (
	[idFilm] INTEGER NOT NULL,
	[idUser] INTEGER NOT NULL,
	[Value] INTEGER NOT NULL DEFAULT 1 CHECK([Value] BETWEEN 1 AND 10),
	PRIMARY KEY([idFilm], [idUser])
);
GO

CREATE TABLE [Playlist] (
	[idPlaylist] INTEGER NOT NULL IDENTITY UNIQUE,
	[idFilm] INTEGER NOT NULL,
	[idUser] INTEGER NOT NULL,
	PRIMARY KEY([idPlaylist])
);
GO


ALTER TABLE [FilmGenre]
ADD FOREIGN KEY([idGenre])
REFERENCES [Genre]([idGenre])
ON UPDATE CASCADE ON DELETE NO ACTION;
GO
ALTER TABLE [FilmGenre]
ADD FOREIGN KEY([idFilm])
REFERENCES [Film]([idFilm])
ON UPDATE CASCADE ON DELETE NO ACTION;
GO
ALTER TABLE [FilmTag]
ADD FOREIGN KEY([idFilm])
REFERENCES [Film]([idFilm])
ON UPDATE CASCADE ON DELETE NO ACTION;
GO
ALTER TABLE [Rating]
ADD FOREIGN KEY([idFilm])
REFERENCES [Film]([idFilm])
ON UPDATE CASCADE ON DELETE NO ACTION;
GO
ALTER TABLE [Rating]
ADD FOREIGN KEY([idUser])
REFERENCES [User]([idUser])
ON UPDATE CASCADE ON DELETE NO ACTION;
GO
ALTER TABLE [Playlist]
ADD FOREIGN KEY([idUser])
REFERENCES [User]([idUser])
ON UPDATE CASCADE ON DELETE NO ACTION;
GO
ALTER TABLE [Playlist]
ADD FOREIGN KEY([idFilm])
REFERENCES [Film]([idFilm])
ON UPDATE CASCADE ON DELETE NO ACTION;
GO

CREATE TRIGGER TR_BLOCK_EXTREME_RATINGS
ON Rating
AFTER INSERT, UPDATE
AS
BEGIN
    SET NOCOUNT ON;

    DECLARE @idUser INT, @idFilm INT, @Value INT, @idGenre INT;

    SELECT @idUser = idUser, @idFilm = idFilm, @Value = Value
    FROM inserted;

    IF @Value IN (1, 10)
    BEGIN
        DECLARE genre_cursor CURSOR FOR
        SELECT idGenre
        FROM FilmGenre
        WHERE idFilm = @idFilm;

        OPEN genre_cursor;
        FETCH NEXT FROM genre_cursor INTO @idGenre;

        WHILE @@FETCH_STATUS = 0
        BEGIN
            DECLARE @ExtremeCount INT;
            SELECT @ExtremeCount = COUNT(*)
            FROM Rating r
            JOIN FilmGenre fg ON r.idFilm = fg.idFilm
            WHERE r.idUser = @idUser
              AND fg.idGenre = @idGenre
              AND r.Value IN (1, 10)
              AND NOT (r.idUser = @idUser AND r.idFilm = @idFilm);

            DECLARE @NeutralCount INT;
            SELECT @NeutralCount = COUNT(*)
            FROM Rating r
            JOIN FilmGenre fg ON r.idFilm = fg.idFilm
            WHERE r.idUser = @idUser
              AND fg.idGenre = @idGenre
              AND r.Value IN (6, 7, 8);

            IF @ExtremeCount > 3 AND @NeutralCount < 3
            BEGIN
                ROLLBACK;
                RAISERROR ('Blocked: Too many extreme ratings in this genre without enough neutral ratings.', 16, 1);
                RETURN;
            END;

            FETCH NEXT FROM genre_cursor INTO @idGenre;
        END;

        CLOSE genre_cursor;
        DEALLOCATE genre_cursor;
    END;
END;
GO
CREATE PROCEDURE SP_REWARD_USER_
    @idUser INT,
    @idFilm INT
AS
BEGIN
    SET NOCOUNT ON;

    -- Check if user has >= 10 ratings
    DECLARE @UserRatingCount INT;
    SELECT @UserRatingCount = COUNT(*)
    FROM Rating
    WHERE idUser = @idUser;

    IF @UserRatingCount >= 10
    BEGIN
        -- Get favorite genres (average rating >= 8)
        DECLARE @FavoriteGenre TABLE (idGenre INT);
        INSERT INTO @FavoriteGenre
        SELECT fg.idGenre
        FROM Rating r
        JOIN FilmGenre fg ON r.idFilm = fg.idFilm
        WHERE r.idUser = @idUser
        GROUP BY fg.idGenre
        HAVING AVG(CAST(r.Value AS FLOAT)) >= 8;

        -- Check if film is in a favorite genre
        DECLARE @IsFavoriteGenre BIT = 0;
        IF EXISTS (
            SELECT 1
            FROM FilmGenre fg
            JOIN @FavoriteGenre f ON fg.idGenre = f.idGenre
            WHERE fg.idFilm = @idFilm
        )
        BEGIN
            SET @IsFavoriteGenre = 1;
        END;

        -- Global average rating excluding user's rating
        DECLARE @GlobalAvgRating FLOAT;
        SELECT @GlobalAvgRating = AVG(CAST(r.Value AS FLOAT))
        FROM Rating r
        WHERE r.idFilm = @idFilm
          AND r.idUser != @idUser;

        -- Reward if in favorite genre and global average < 6
        IF @IsFavoriteGenre = 1 AND (@GlobalAvgRating IS NOT NULL AND @GlobalAvgRating < 6)
        BEGIN
            UPDATE [User]
            SET RewardCount = RewardCount + 1
            WHERE idUser = @idUser;
        END;
    END;
END;
GO