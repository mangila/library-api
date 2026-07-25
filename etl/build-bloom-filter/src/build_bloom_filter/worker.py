import datasets
import redis
from redis import ResponseError
from redis.client import Pipeline
from redis.commands.bf import BFBloom

from build_bloom_filter.config import JobConfig, BloomSpec
from build_bloom_filter.config import get_spec


def reserve_bloom(client: redis.Redis, spec: BloomSpec) -> bool:
    try:
        return client.bf().reserve(key=spec.key,
                                   errorRate=spec.error_rate,
                                   capacity=spec.capacity,
                                   expansion=spec.expansion,
                                   noScale=spec.nonscaling
                                   )
    except ResponseError as exc:
        if "item exists" not in str(exc).lower():
            raise
        return False


def run(cfg: JobConfig) -> None:
    spec: BloomSpec = get_spec(cfg)
    client: redis.client.Redis = redis.Redis.from_url(cfg.redis_url)
    client.ping()
    ok = reserve_bloom(client, spec)
    print(spec)
    if not ok:
        print("Bloom filter already exists, skipping")
        client.close()
        return
    ds = datasets.load_dataset("mangila/openlibrary-dumps",
                               data_files=spec.data_files,
                               split="train",
                               streaming=True)
    batch_size: int = 8192
    total: int = 0
    batches_ok: int = 0
    select_columns = ds.select_columns("key")
    batches = select_columns.batch(batch_size)
    pipe: Pipeline = client.pipeline(transaction=False)
    bf_pipe: BFBloom = pipe.bf()
    print("Batch size:", batch_size)
    try:
        for batch in batches:
            raw_keys: list[str] = batch.get("key", [])
            bf_pipe.madd(spec.key, *raw_keys)
            pipe.execute()
            total += len(raw_keys)
            batches_ok += 1
            if batches_ok % 100 == 0:
                print(f"Processed {batches_ok} batches -- total rows {total}")
    finally:
        pipe.reset()
        client.close()
    print(f"Total keys processed: {total}")
    pipe.close()
