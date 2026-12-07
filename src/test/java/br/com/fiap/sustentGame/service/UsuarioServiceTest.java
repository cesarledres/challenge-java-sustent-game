package br.com.fiap.sustentGame.service;

import br.com.fiap.sustentGame.dto.request.UsuarioRequestDTO;
import br.com.fiap.sustentGame.dto.response.UsuarioResponseDTO;
import br.com.fiap.sustentGame.model.Usuario;
import br.com.fiap.sustentGame.repository.UsuarioRepository;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {
    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private UsuarioService usuarioService;

    @Test
    void deveCriarUsuarioComPontuacaoInicialZero() {
        UsuarioRequestDTO request = new UsuarioRequestDTO("César", "cesar@email.com");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> {
            Usuario usuario = inv.getArgument(0);
            return new Usuario(1L, usuario.getNome(), usuario.getEmail());
        });

        UsuarioResponseDTO resposta = usuarioService.criar(request);

        assertEquals("César", resposta.nome());
        assertEquals("cesar@email.com", resposta.email());
        assertEquals(0, resposta.pontos());
        verify(usuarioRepository).save(any(Usuario.class));
    }

    @Test
    void deveBuscarUsuarioPorId() {
        Usuario usuario = new Usuario(1L, "César", "cesar@email.com");
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));

        UsuarioResponseDTO resposta = usuarioService.buscarPorId(1L);

        assertEquals(1L, resposta.id());
        assertEquals("César", resposta.nome());
    }

    @Test
    void deveLancar404QuandoUsuarioNaoExistirNaBusca() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException excecao = assertThrows(ResponseStatusException.class,
                () -> usuarioService.buscarPorId(99L));

        assertEquals(HttpStatus.NOT_FOUND, excecao.getStatusCode());
    }

    @Test
    void deveListarUsuarios() {
        when(usuarioRepository.findAll()).thenReturn(List.of(
                new Usuario(1L, "César", "cesar@email.com"),
                new Usuario(2L, "Ana", "ana@email.com")));

        List<UsuarioResponseDTO> resposta = usuarioService.listar();

        assertEquals(2, resposta.size());
        assertEquals("Ana", resposta.get(1).nome());
        verify(usuarioRepository).findAll();
    }

    @Test
    void deveAtualizarUsuario() {
        Usuario usuario = new Usuario(1L, "Nome antigo", "antigo@email.com");
        UsuarioRequestDTO request = new UsuarioRequestDTO("Novo nome", "novo@email.com");
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.save(usuario)).thenReturn(usuario);

        UsuarioResponseDTO resposta = usuarioService.atualizar(1L, request);

        assertEquals("Novo nome", resposta.nome());
        assertEquals("novo@email.com", resposta.email());
        verify(usuarioRepository).save(usuario);
    }

    @Test
    void deveExcluirUsuario() {
        Usuario usuario = new Usuario(1L, "César", "cesar@email.com");
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));

        usuarioService.excluir(1L);

        verify(usuarioRepository).delete(usuario);
    }
}
