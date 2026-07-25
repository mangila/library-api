from dataclasses import dataclass
from dotenv import load_dotenv
import os

@dataclass(frozen=True)
class JobConfig:
    dataset_type: str
    redis_url: str

    @classmethod
    def from_env(cls) -> "JobConfig":
        if os.getenv("LOAD_DOTENV") == "1":
            try:
                load_dotenv(override=False)
            except ImportError:
                pass

        return cls(
            dataset_type=os.environ["DATASET_TYPE"],
            redis_url=os.environ["REDIS_URL"],
        )

@dataclass(frozen=True)
class BloomSpec:
    key: str
    data_files: str
    error_rate: float = 0.01
    capacity: int = 1_500_000
    expansion: int = 2
    nonscaling: bool = False

BLOOM_SPECS: dict[str, BloomSpec] = {
    "authors": BloomSpec(
        key="openlibrary:bloom:authors",
        data_files="parquet/authors/**/*.parquet",
        capacity=8_000_000,
    ),
    "editions": BloomSpec(
        key="openlibrary:bloom:editions",
        data_files="parquet/editions/**/*.parquet",
        capacity=24_000_000,
    ),
    "works": BloomSpec(
        key="openlibrary:bloom:works",
        data_files="parquet/works/**/*.parquet",
        capacity=24_000_000,
    ),
}

def get_spec(cfg: JobConfig) -> BloomSpec:
    try:
        return BLOOM_SPECS[cfg.dataset_type]
    except KeyError as exc:
        available = ", ".join(sorted(BLOOM_SPECS))
        raise ValueError(f"Unknown DATASET_TYPE {cfg.dataset_type!r}. Available: {available}") from exc
