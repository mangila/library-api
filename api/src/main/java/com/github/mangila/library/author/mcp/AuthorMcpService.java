package com.github.mangila.library.author.mcp;

import com.github.mangila.library.author.application.AuthorService;
import com.github.mangila.library.author.shared.AuthorId;
import com.github.mangila.library.author.shared.AuthorMapper;
import io.quarkiverse.mcp.server.ToolCallException;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class AuthorMcpService {

  private final AuthorService authorService;
  private final AuthorMapper authorMapper;

  public AuthorMcpService(AuthorService authorService, AuthorMapper authorMapper) {
    this.authorService = authorService;
    this.authorMapper = authorMapper;
  }

  public AuthorMcpDto findByIdOrThrow(@AuthorId String id) {
    return authorService
        .findByIdOptional(id)
        .map(authorMapper::toMcpDto)
        .orElseThrow(() -> new ToolCallException("Author not found: %s".formatted(id)));
  }
}
