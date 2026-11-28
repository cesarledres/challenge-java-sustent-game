package br.com.fiap.sustentGame.dto.response;

public record UsuarioResponseDTO(
        Long id,
        String nome,
        String email,
        Integer pontos
) {
}
