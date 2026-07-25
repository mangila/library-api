from build_bloom_filter import worker
from build_bloom_filter.config import JobConfig


def main() -> None:
    cfg = JobConfig.from_env()
    worker.run(cfg)
