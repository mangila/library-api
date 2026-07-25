package com.github.mangila.library.integration.duckdb.internal;

public enum DuckDbQuery {
  WORK_FIND_BY_ID,
  AUTHOR_FIND_BY_ID,
  EDITION_FIND_BY_ID;

  public static DuckDbQuery fromPath(String path) {
    return switch (path) {
      case "sql/work_find_by_id.sql" -> WORK_FIND_BY_ID;
      case "sql/author_find_by_id.sql" -> AUTHOR_FIND_BY_ID;
      case "sql/edition_find_by_id.sql" -> EDITION_FIND_BY_ID;
      default -> null;
    };
  }
}
