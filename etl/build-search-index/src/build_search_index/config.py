from dataclasses import dataclass
from dotenv import load_dotenv
import os

@dataclass(frozen=True)
class JobConfig:
    dataset_type: str
    meili_url: str
    meili_key: str

    @classmethod
    def from_env(cls) -> "JobConfig":
        if os.getenv("LOAD_DOTENV") == "1":
            try:
                load_dotenv(override=False)
            except ImportError:
                pass

        return cls(
            dataset_type=os.environ["DATASET_TYPE"],
            meili_url=os.environ["MEILI_URL"],
            meili_key=os.environ["MEILI_MASTER_KEY"],
        )

@dataclass(frozen=True)
class SearchSpec:
    index: str
    data_files: str
    batch_size: int

SEARCH_SPECS: dict[str, SearchSpec] = {
    "authors": SearchSpec(
        index="authors",
        data_files="parquet/authors/**/*.parquet",
        batch_size=65536,
    ),
    "works": SearchSpec(
        index="works",
        data_files="parquet/works/**/*.parquet",
        batch_size=65536,
    ),
}

def get_spec(cfg: JobConfig) -> SearchSpec:
    try:
        return SEARCH_SPECS[cfg.dataset_type]
    except KeyError as exc:
        available = ", ".join(sorted(SEARCH_SPECS))
        raise ValueError(f"Unknown DATASET_TYPE {cfg.dataset_type!r}. Available: {available}") from exc
