package br.com.fiap.sustentGame.dto.response;

public record RankingResponseDTO(
        Integer posicao,
        Long idUsuario,
        String nome,
        Integer pontos,
        Boolean acessoRecompensa
) {
}