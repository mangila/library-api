package com.github.mangila.library.author.shared;

import com.github.mangila.library.author.application.Author;
import com.github.mangila.library.author.data.AuthorEntity;
import com.github.mangila.library.author.graphql.AuthorGraphqlDto;
import com.github.mangila.library.author.grpc.generated.AuthorRpcDto;
import com.github.mangila.library.author.mcp.AuthorMcpDto;
import com.github.mangila.library.author.rest.AuthorRestDto;
import com.github.mangila.library.shared.JsonMapper;
import com.github.mangila.library.shared.StringCollection;
import com.google.protobuf.InvalidProtocolBufferException;
import com.google.protobuf.Struct;
import com.google.protobuf.util.JsonFormat;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.json.JsonObject;

@ApplicationScoped
public class AuthorMapper {

  private final JsonMapper jsonMapper;

  public AuthorMapper(JsonMapper jsonMapper) {
    this.jsonMapper = jsonMapper;
  }

  public Author toDomain(AuthorEntity authorEntity) {
    final StringCollection books = new StringCollection(authorEntity.getBooks());
    final StringCollection works = new StringCollection(authorEntity.getWorks());
    return new Author(
        authorEntity.getId(),
        authorEntity.getOpenLibraryKey(),
        books,
        works,
        authorEntity.getOpenLibraryJson());
  }

  public AuthorEntity toEntity(Author author) {
    final AuthorEntity entity = new AuthorEntity();
    entity.setId(author.id());
    entity.setOpenLibraryKey(author.openLibraryKey());
    entity.setBooks(author.books().value());
    entity.setWorks(author.works().value());
    entity.setOpenLibraryJson(author.openLibraryJson());
    return entity;
  }

  public AuthorGraphqlDto toGraphqlDto(Author author) {
    final JsonObject jsonObject = jsonMapper.toJsonObject(author.openLibraryJson());
    return new AuthorGraphqlDto(
        author.id(),
        author.openLibraryKey(),
        jsonObject,
        author.books().value(),
        author.works().value());
  }

  public AuthorMcpDto toMcpDto(Author author) {
    return new AuthorMcpDto(author.id().toString(), author.openLibraryKey());
  }

  public AuthorRestDto toRestDto(Author author) {
    return new AuthorRestDto(
        author.id().toString(),
        author.openLibraryKey(),
        author.openLibraryJson(),
        author.books().value(),
        author.works().value());
  }

  public AuthorRpcDto toRpcDto(Author author) {
    final AuthorRpcDto.Builder builder =
        AuthorRpcDto.newBuilder()
            .setId(author.id().toString())
            .setOpenLibraryKey(author.openLibraryKey())
            .setOpenLibraryJson(parseJson(author))
            .addAllBooks(author.books().value())
            .addAllWorks(author.works().value());
    return builder.build();
  }

  private Struct parseJson(Author author) {
    final String openLibraryJson = jsonMapper.writeValueAsString(author.openLibraryJson());
    final Struct.Builder json = Struct.newBuilder();
    try {
      JsonFormat.parser().ignoringUnknownFields().merge(openLibraryJson, json);
    } catch (InvalidProtocolBufferException e) {
      throw new RuntimeException(e);
    }
    return json.build();
  }
}
