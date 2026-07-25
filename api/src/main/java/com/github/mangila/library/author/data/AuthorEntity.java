package com.github.mangila.library.author.data;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity(name = "Author")
@Table(name = "author")
public class AuthorEntity {

  @Id private UUID id;

  @Column(name = "open_library_key", nullable = false)
  private String openLibraryKey;

  @Column(name = "books")
  @JdbcTypeCode(SqlTypes.JSON_ARRAY)
  private List<String> books = new ArrayList<>();

  @Column(name = "works")
  @JdbcTypeCode(SqlTypes.JSON_ARRAY)
  private List<String> works = new ArrayList<>();

  @Column(name = "open_library_json")
  @JdbcTypeCode(SqlTypes.JSON)
  private Map<String, Object> openLibraryJson = new HashMap<>();

  @Column(name = "created_at")
  @CreationTimestamp
  private Instant createdAt;

  public AuthorEntity() {
    // do nothing for JPA
  }

  public List<String> getBooks() {
    return books;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }

  public UUID getId() {
    return id;
  }

  public Map<String, Object> getOpenLibraryJson() {
    return openLibraryJson;
  }

  public String getOpenLibraryKey() {
    return openLibraryKey;
  }

  public List<String> getWorks() {
    return works;
  }

  public void setBooks(List<String> books) {
    this.books = books;
  }

  public void setCreatedAt(Instant createdAt) {
    this.createdAt = createdAt;
  }

  public void setId(UUID id) {
    this.id = id;
  }

  public void setOpenLibraryJson(Map<String, Object> originalJson) {
    this.openLibraryJson = originalJson;
  }

  public void setOpenLibraryKey(String openLibraryKey) {
    this.openLibraryKey = openLibraryKey;
  }

  public void setWorks(List<String> works) {
    this.works = works;
  }
}
