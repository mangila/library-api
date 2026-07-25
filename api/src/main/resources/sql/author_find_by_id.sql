SELECT json
FROM read_parquet('hf://datasets/mangila/openlibrary-dumps/parquet/authors/**/*.parquet', hive_partitioning = true)
WHERE
    shard_id = hash(?) % 16
    AND key = ?
