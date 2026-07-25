package com.github.mangila.library.author.grpc;

import com.github.mangila.library.author.application.AuthorService;
import com.github.mangila.library.author.grpc.generated.AuthorRpcDto;
import com.github.mangila.library.author.shared.AuthorId;
import com.github.mangila.library.author.shared.AuthorMapper;
import com.github.mangila.library.shared.GrpcProblemUtil;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class AuthorGrpcService {

  private final AuthorService authorService;
  private final AuthorMapper authorMapper;

  public AuthorGrpcService(AuthorService authorService, AuthorMapper authorMapper) {
    this.authorService = authorService;
    this.authorMapper = authorMapper;
  }

  public AuthorRpcDto findByIdOrThrow(@AuthorId String id) {
    return authorService
        .findByIdOptional(id)
        .map(authorMapper::toRpcDto)
        .orElseThrow(() -> GrpcProblemUtil.notFound("Author not found with id: %s".formatted(id)));
  }
}
