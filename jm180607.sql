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

CREATE TRIGGER TR_BLOCK_EXTREME
ON Rating
INSTEAD OF INSERT
AS
BEGIN
    SET NOCOUNT ON;

    DECLARE @idUser INT;
    DECLARE @idFilm INT;
    DECLARE @Value INT;
    DECLARE @idGenre INT;
    DECLARE @extremeCount INT;
    DECLARE @neutralCount INT;

    -- Cursor za sve redove iz inserted
    DECLARE insert_cursor CURSOR FOR
        SELECT idUser, idFilm, Value
        FROM inserted;

    OPEN insert_cursor;
    FETCH NEXT FROM insert_cursor INTO @idUser, @idFilm, @Value;

    WHILE @@FETCH_STATUS = 0
    BEGIN
        -- Proveravamo sve žanrove ovog filma
        DECLARE genre_cursor CURSOR FOR
            SELECT idGenre
            FROM FilmGenre
            WHERE idFilm = @idFilm;

        OPEN genre_cursor;
        FETCH NEXT FROM genre_cursor INTO @idGenre;

        WHILE @@FETCH_STATUS = 0
        BEGIN
            -- Broj ekstremnih ocena korisnika u ovom žanru
            SELECT @extremeCount = COUNT(*)
            FROM Rating r
            JOIN FilmGenre fg ON r.idFilm = fg.idFilm
            WHERE r.idUser = @idUser
              AND fg.idGenre = @idGenre
              AND r.Value IN (1, 10);

            -- Broj neutralnih ocena korisnika u ovom žanru
            SELECT @neutralCount = COUNT(*)
            FROM Rating r
            JOIN FilmGenre fg ON r.idFilm = fg.idFilm
            WHERE r.idUser = @idUser
              AND fg.idGenre = @idGenre
              AND r.Value IN (6, 7, 8);

            -- Ako je nova ocena ekstremna i pravilo blokira
            IF @Value IN (1, 10) AND @extremeCount >= 3 AND @neutralCount < 3
            BEGIN
                RAISERROR('User cannot have more than 3 extreme ratings in a genre without at least 3 neutral ratings.', 16, 1);
                CLOSE genre_cursor;
                DEALLOCATE genre_cursor;
                CLOSE insert_cursor;
                DEALLOCATE insert_cursor;
                RETURN;
            END

            FETCH NEXT FROM genre_cursor INTO @idGenre;
        END

        CLOSE genre_cursor;
        DEALLOCATE genre_cursor;

        -- Ako nema blokade, ubacimo ocenu
        INSERT INTO Rating (idUser, idFilm, Value)
        VALUES (@idUser, @idFilm, @Value);

        FETCH NEXT FROM insert_cursor INTO @idUser, @idFilm, @Value;
    END

    CLOSE insert_cursor;
    DEALLOCATE insert_cursor;
END;
GO



CREATE PROCEDURE sp_RewardUser
    @userId INT,
    @filmId INT
AS
BEGIN
    SET NOCOUNT ON;

    DECLARE @UserRatingsCount INT;
    DECLARE @FilmAvgRating DECIMAL(5,2);
    DECLARE @FavoriteGenreId INT;
    DECLARE @FavGenreAvg DECIMAL(5,2);
    DECLARE @GlobalAvg DECIMAL(5,2);

    -- Count user's ratings
    SELECT @UserRatingsCount = COUNT(*) FROM Rating WHERE idUser = @userId;

    IF @UserRatingsCount < 10
        RETURN;

    -- Determine user's favorite genre (avg rating >=8)
    SELECT TOP 1 fg.idGenre, AVG(r.Value) AS avgRating
    INTO #FavGenre
    FROM Rating r
    JOIN FilmGenre fg ON r.idFilm = fg.idFilm
    WHERE r.idUser = @userId
    GROUP BY fg.idGenre
    HAVING AVG(r.Value) >= 8
    ORDER BY avgRating DESC;

    IF NOT EXISTS (SELECT * FROM #FavGenre)
        RETURN;

    SELECT @FavoriteGenreId = idGenre, @FavGenreAvg = avgRating FROM #FavGenre;

    -- Film average excluding this user
    SELECT @FilmAvgRating = AVG(Value)
    FROM Rating
    WHERE idFilm = @filmId AND idUser <> @userId;

    -- Global average for favorite genre excluding this user
    SELECT @GlobalAvg = AVG(r.Value)
    FROM Rating r
    JOIN FilmGenre fg ON r.idFilm = fg.idFilm
    WHERE fg.idGenre = @FavoriteGenreId AND r.idUser <> @userId;

    IF @FilmAvgRating <= 6
    BEGIN
        -- Increment reward
        UPDATE [User]
        SET RewardCount = RewardCount + 1
        WHERE idUser = @userId;
    END
END;
GO
