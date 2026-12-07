package br.com.fiap.sustentGame.service;

import br.com.fiap.sustentGame.model.Usuario;
import br.com.fiap.sustentGame.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RankingServiceTest {
    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private RankingService rankingService;

    @Test
    void deveMontarRankingComPosicoesERecompensaParaOsTresPrimeiros() {
        when(usuarioRepository.findTop5ByOrderByPontosDescIdAsc()).thenReturn(List.of(
                new Usuario(1L, "Ana", "ana@email.com"),
                new Usuario(2L, "Bia", "bia@email.com"),
                new Usuario(3L, "Caio", "caio@email.com"),
                new Usuario(4L, "Davi", "davi@email.com"),
                new Usuario(5L, "Eva", "eva@email.com")));

        var ranking = rankingService.listarRanking();

        assertEquals(5, ranking.size());
        assertEquals(1, ranking.get(0).posicao());
        assertTrue(ranking.get(2).acessoRecompensa());
        assertFalse(ranking.get(3).acessoRecompensa());
        assertEquals("Eva", ranking.get(4).nome());
        verify(usuarioRepository).findTop5ByOrderByPontosDescIdAsc();
    }

    @Test
    void deveRetornarListaVaziaQuandoNaoHouverUsuarios() {
        when(usuarioRepository.findTop5ByOrderByPontosDescIdAsc()).thenReturn(List.of());

        assertTrue(rankingService.listarRanking().isEmpty());
    }
}
