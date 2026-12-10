COPY staging (type, key, revision, last_modified, json) FROM STDIN
WITH (FORMAT text, DELIMITER E'\t', HEADER TRUE, ON_ERROR IGNORE);
