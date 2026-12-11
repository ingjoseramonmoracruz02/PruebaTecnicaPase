package com.ramon.auth.dto;

public record LoginResponse(String token, String tipo, long expiraEnSegundos) {
}