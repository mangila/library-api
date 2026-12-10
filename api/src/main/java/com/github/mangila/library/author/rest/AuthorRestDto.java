package com.github.mangila.library.author.rest;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

public record AuthorRestDto(
    String id, Map<String, Object> openLibraryJson, List<String> books, List<String> works)
    implements Serializable {}
