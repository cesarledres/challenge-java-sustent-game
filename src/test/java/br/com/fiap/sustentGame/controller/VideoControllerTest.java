package br.com.fiap.sustentGame.controller;

import br.com.fiap.sustentGame.dto.request.VideoRequestDTO;
import br.com.fiap.sustentGame.dto.response.VideoResponseDTO;
import br.com.fiap.sustentGame.service.VideoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VideoControllerTest {
    @Mock
    private VideoService videoService;

    @InjectMocks
    private VideoController videoController;

    private VideoResponseDTO respostaPadrao() {
        return new VideoResponseDTO(1L, "https://video.com/1", "PENDENTE", LocalDateTime.now(), 0, 7L);
    }

    @Test
    void deveCriarVideoRetornando201() {
        var request = new VideoRequestDTO("https://video.com/1", 7L);
        var response = respostaPadrao();
        when(videoService.criar(request)).thenReturn(response);

        var resultado = videoController.criar(request);

        assertEquals(HttpStatus.CREATED, resultado.getStatusCode());
        assertEquals(response, resultado.getBody());
        verify(videoService).criar(request);
    }

    @Test
    void deveListarVideos() {
        var videos = List.of(respostaPadrao());
        when(videoService.listar()).thenReturn(videos);

        assertEquals(videos, videoController.listar());
    }

    @Test
    void deveBuscarVideoPorId() {
        var response = respostaPadrao();
        when(videoService.buscarPorId(1L)).thenReturn(response);

        assertEquals(response, videoController.buscarPorId(1L));
    }

    @Test
    void deveAtualizarVideo() {
        var request = new VideoRequestDTO("https://video.com/novo", 7L);
        var response = respostaPadrao();
        when(videoService.atualizar(1L, request)).thenReturn(response);

        assertEquals(response, videoController.atualizar(1L, request));
        verify(videoService).atualizar(1L, request);
    }

    @Test
    void deveExcluirVideo() {
        videoController.excluir(1L);

        verify(videoService).excluir(1L);
    }

    @Test
    void deveValidarVideo() {
        var response = respostaPadrao();
        when(videoService.validar(1L)).thenReturn(response);

        assertEquals(response, videoController.validar(1L));
        verify(videoService).validar(1L);
    }
}
