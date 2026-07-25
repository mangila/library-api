SELECT json
FROM read_parquet('hf://datasets/mangila/openlibrary-dumps/parquet/editions/**/*.parquet', hive_partitioning = true)
WHERE
    shard_id = hash(?) % 32
    AND key = ?
