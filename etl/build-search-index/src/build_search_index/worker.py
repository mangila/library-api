import json
from compression import gzip

import datasets
import meilisearch
from datasets import IterableDataset
from meilisearch import Client

from build_search_index.config import SearchSpec, get_spec, JobConfig


def parse_row(row) -> dict[str, str]:
    json_doc = json.loads(row)
    _type = json_doc.get("type")["key"]
    if _type == "/type/author":
        return {
            "id": str(json_doc.get("key")).strip("/authors/"),
            "name": json_doc.get("name"),
        }
    if _type == "/type/work":
        return {
            "id": str(json_doc.get("key")).strip("/works/"),
            "title": json_doc.get("title"),
        }
    raise ValueError("Unknown type")


def extract_and_compress_batch(batch) -> tuple[bytes, int]:
    _list = []
    for row in batch.get("json", []):
        json_doc = parse_row(row)
        _list.append(json_doc)
    raw_bytes = json.dumps(_list, separators=(",", ":")).encode("utf-8")
    return gzip.compress(raw_bytes), len(_list)


def get_meilisearch_client(cfg: JobConfig) -> Client:
    client = meilisearch.Client(url=cfg.meili_url,
                                api_key=cfg.meili_key,
                                timeout=30_000,
                                custom_headers={
                                    "Content-Encoding": "gzip"
                                })
    healthy: bool = client.is_healthy()
    if not healthy:
        raise AssertionError("MeiliSearch is not healthy")
    return client


def get_batch_dataset(spec: SearchSpec) -> IterableDataset:
    ds = datasets.load_dataset("mangila/openlibrary-dumps",
                               data_files=spec.data_files,
                               split="train",
                               streaming=True)
    return ds.select_columns("json").batch(batch_size=spec.batch_size)


def run(cfg: JobConfig) -> None:
    spec = get_spec(cfg)
    print(spec, cfg.meili_url)
    client = get_meilisearch_client(cfg)
    meili_index = client.index(spec.index)
    batch_dataset = get_batch_dataset(spec)
    total_rows: int = 0
    batches_ok: int = 0
    log_progress = batches_ok % 64 == 0
    max_pending = 6
    pending_uids: list[int] = []
    for batch in batch_dataset:
        compressed_batch, batch_length = extract_and_compress_batch(batch)
        task_info = meili_index.add_documents_raw(compressed_batch,
                                                  primary_key="id",
                                                  content_type="application/json")
        pending_uids.append(task_info.task_uid)
        batches_ok += 1
        total_rows += batch_length
        while len(pending_uids) >= max_pending:
            uid = pending_uids.pop(0)
            client.wait_for_task(
                uid,
                timeout_in_ms=600_000,
                interval_in_ms=5_000,
                raise_on_failure=True,
            )
        if log_progress:
            print(f"==> Batch Size: {spec.batch_size} ==> Batches: {batches_ok} ==> Rows: {total_rows}")
    print(f" ==> Batches: {batches_ok} ==> Rows: {total_rows}")
