package com.github.mangila.library.author.graphql;

import com.github.mangila.library.author.application.AuthorService;
import com.github.mangila.library.author.shared.AuthorMapper;
import com.github.mangila.library.shared.HttpProblemException;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class AuthorGraphqlService {

  private final AuthorService authorService;
  private final AuthorMapper authorMapper;

  public AuthorGraphqlService(AuthorService authorService, AuthorMapper authorMapper) {
    this.authorService = authorService;
    this.authorMapper = authorMapper;
  }

  public AuthorGraphqlDto findByIdOrThrow(String id) {
    return authorService
        .findByIdOptional(id)
        .map(authorMapper::toGraphqlDto)
        .orElseThrow(() -> HttpProblemException.notFound(id));
  }
}
