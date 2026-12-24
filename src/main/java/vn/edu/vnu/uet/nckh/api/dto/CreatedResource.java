package vn.edu.vnu.uet.nckh.api.dto;

import com.fasterxml.jackson.annotation.JsonUnwrapped;

/** Keeps the existing id field alongside the resource returned after creation. */
public record CreatedResource<T>(String id, @JsonUnwrapped T resource) {}
