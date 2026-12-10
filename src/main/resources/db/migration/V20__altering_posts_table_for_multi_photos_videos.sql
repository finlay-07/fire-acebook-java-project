ALTER TABLE posts
ALTER COLUMN photos TYPE TEXT[] --stores the photos as an array of strings
USING CASE --tells POSTGRES how to convert the existing data into new data types.
    WHEN photos is NULL THEN NULL --checks if its null and it remains null
    ELSE ARRAY [photos]

END;

ALTER TABLE posts
ALTER COLUMN videos TYPE TEXT[]
USING CASE
      WHEN videos is NULL THEN NULL
      ELSE ARRAY [videos]

END;