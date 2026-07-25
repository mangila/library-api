package com.github.mangila.library.shared;

public enum DatasetType {
  AUTHOR,
  WORK,
  EDITION;

  private static final String AUTHOR_KEY_PREFIX = "/authors/";
  private static final String WORK_KEY_PREFIX = "/works/";
  private static final String EDITION_KEY_PREFIX = "/books/";

  public static DatasetType fromId(String id) {
    char suffix = Character.toUpperCase(id.charAt(id.length() - 1));
    return switch (suffix) {
      case 'A' -> AUTHOR;
      case 'W' -> WORK;
      case 'M' -> EDITION;
      default -> throw new IllegalStateException("Unexpected value: " + suffix);
    };
  }

  public String appendPrefix(String key) {
    return switch (this) {
      case AUTHOR -> AUTHOR_KEY_PREFIX + key;
      case WORK -> WORK_KEY_PREFIX + key;
      case EDITION -> EDITION_KEY_PREFIX + key;
    };
  }
}
