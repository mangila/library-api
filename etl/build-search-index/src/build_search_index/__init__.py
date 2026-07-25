from build_search_index import worker
from build_search_index.config import JobConfig


def main() -> None:
    cfg = JobConfig.from_env()
    worker.run(cfg)
