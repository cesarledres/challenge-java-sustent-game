package br.com.fiap.sustentGame.service;

import br.com.fiap.sustentGame.dto.request.VideoRequestDTO;
import br.com.fiap.sustentGame.model.Usuario;
import br.com.fiap.sustentGame.model.Video;
import br.com.fiap.sustentGame.repository.UsuarioRepository;
import br.com.fiap.sustentGame.repository.VideoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VideoServiceTest {
    @Mock
    private VideoRepository videoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private BotValidacao botValidacao;

    @InjectMocks
    private VideoService videoService;

    @Test
    void deveCriarVideoVinculadoAoUsuario() {
        Usuario usuario = new Usuario(7L, "César", "cesar@email.com");
        VideoRequestDTO request = new VideoRequestDTO("https://video.com/1", 7L);
        when(usuarioRepository.findById(7L)).thenReturn(Optional.of(usuario));
        when(videoRepository.save(any(Video.class))).thenAnswer(inv -> inv.getArgument(0));

        var resposta = videoService.criar(request);

        assertEquals("https://video.com/1", resposta.urlVideo());
        assertEquals("PENDENTE", resposta.status());
        assertEquals(7L, resposta.usuarioId());
        assertEquals(0, resposta.pontosRecebidos());
        verify(videoRepository).save(any(Video.class));
    }

    @Test
    void deveLancar404QuandoUsuarioDoVideoNaoExistir() {
        VideoRequestDTO request = new VideoRequestDTO("https://video.com/1", 99L);
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException excecao = assertThrows(ResponseStatusException.class,
                () -> videoService.criar(request));

        assertEquals(HttpStatus.NOT_FOUND, excecao.getStatusCode());
        verify(videoRepository, never()).save(any());
    }

    @Test
    void deveListarVideos() {
        Usuario usuario = new Usuario(7L, "César", "cesar@email.com");
        when(videoRepository.findAll()).thenReturn(List.of(new Video("https://video.com/1", usuario)));

        var resposta = videoService.listar();

        assertEquals(1, resposta.size());
        assertEquals(7L, resposta.get(0).usuarioId());
    }

    @Test
    void deveBuscarVideoPorId() {
        Usuario usuario = new Usuario(7L, "César", "cesar@email.com");
        Video video = new Video("https://video.com/1", usuario);
        when(videoRepository.findById(1L)).thenReturn(Optional.of(video));

        var resposta = videoService.buscarPorId(1L);

        assertEquals("PENDENTE", resposta.status());
        assertEquals("https://video.com/1", resposta.urlVideo());
    }

    @Test
    void deveLancar404QuandoVideoNaoExistir() {
        when(videoRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException excecao = assertThrows(ResponseStatusException.class,
                () -> videoService.buscarPorId(99L));

        assertEquals(HttpStatus.NOT_FOUND, excecao.getStatusCode());
    }

    @Test
    void deveAtualizarVideoEUsuarioAssociado() {
        Usuario usuarioAntigo = new Usuario(7L, "César", "cesar@email.com");
        Usuario usuarioNovo = new Usuario(8L, "Ana", "ana@email.com");
        Video video = new Video("https://video.com/antigo", usuarioAntigo);
        when(videoRepository.findById(1L)).thenReturn(Optional.of(video));
        when(usuarioRepository.findById(8L)).thenReturn(Optional.of(usuarioNovo));
        when(videoRepository.save(video)).thenReturn(video);

        var resposta = videoService.atualizar(1L, new VideoRequestDTO("https://video.com/novo", 8L));

        assertEquals("https://video.com/novo", resposta.urlVideo());
        assertEquals(8L, resposta.usuarioId());
        verify(videoRepository).save(video);
    }

    @Test
    void deveExcluirVideo() {
        Usuario usuario = new Usuario(7L, "César", "cesar@email.com");
        Video video = new Video("https://video.com/1", usuario);
        when(videoRepository.findById(1L)).thenReturn(Optional.of(video));

        videoService.excluir(1L);

        verify(videoRepository).delete(video);
    }

    @Test
    void deveAprovarVideoEAdicionarDezPontosAoUsuario() {
        Usuario usuario = new Usuario(7L, "César", "cesar@email.com");
        Video video = new Video("https://video.com/1", usuario);
        when(videoRepository.findById(1L)).thenReturn(Optional.of(video));
        when(botValidacao.validarVideo()).thenReturn(true);
        when(videoRepository.save(video)).thenReturn(video);

        var resposta = videoService.validar(1L);

        assertEquals("APROVADO", resposta.status());
        assertEquals(10, resposta.pontosRecebidos());
        assertEquals(10, usuario.getPontos());
        verify(usuarioRepository).save(usuario);
        verify(videoRepository).save(video);
    }

    @Test
    void deveRejeitarVideoSemAdicionarPontos() {
        Usuario usuario = new Usuario(7L, "César", "cesar@email.com");
        Video video = new Video("https://video.com/1", usuario);
        when(videoRepository.findById(1L)).thenReturn(Optional.of(video));
        when(botValidacao.validarVideo()).thenReturn(false);
        when(videoRepository.save(video)).thenReturn(video);

        var resposta = videoService.validar(1L);

        assertEquals("REJEITADO", resposta.status());
        assertEquals(0, resposta.pontosRecebidos());
        assertEquals(0, usuario.getPontos());
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void naoDeveValidarNovamenteVideoJaProcessado() {
        Usuario usuario = new Usuario(7L, "César", "cesar@email.com");
        Video video = new Video("https://video.com/1", usuario);
        video.setStatus("APROVADO");
        when(videoRepository.findById(1L)).thenReturn(Optional.of(video));

        ResponseStatusException excecao = assertThrows(ResponseStatusException.class,
                () -> videoService.validar(1L));

        assertEquals(HttpStatus.CONFLICT, excecao.getStatusCode());
        verify(botValidacao, never()).validarVideo();
        verify(videoRepository, never()).save(any());
    }
}
