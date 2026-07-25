package com.github.mangila.library.author.rest;

import com.github.mangila.library.author.application.AuthorService;
import com.github.mangila.library.author.shared.AuthorMapper;
import com.github.mangila.library.shared.HttpProblemException;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class AuthorRestService {

  private final AuthorMapper authorMapper;
  private final AuthorService authorService;

  public AuthorRestService(AuthorService authorService, AuthorMapper authorMapper) {
    this.authorService = authorService;
    this.authorMapper = authorMapper;
  }

  public AuthorRestDto findByIdOrThrow(String id) {
    return authorService
        .findByIdOptional(id)
        .map(authorMapper::toRestDto)
        .orElseThrow(() -> HttpProblemException.notFound(id));
  }
}
