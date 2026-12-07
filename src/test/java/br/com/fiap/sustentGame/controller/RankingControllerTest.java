package br.com.fiap.sustentGame.controller;

import br.com.fiap.sustentGame.dto.response.RankingResponseDTO;
import br.com.fiap.sustentGame.service.RankingService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RankingControllerTest {
    @Mock
    private RankingService rankingService;

    @InjectMocks
    private RankingController rankingController;

    @Test
    void deveRetornarRanking() {
        var ranking = List.of(new RankingResponseDTO(1, 1L, "César", 100, true));
        when(rankingService.listarRanking()).thenReturn(ranking);

        assertEquals(ranking, rankingController.listarRanking());
        verify(rankingService).listarRanking();
    }
}
