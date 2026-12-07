package br.com.fiap.sustentGame.controller;

import br.com.fiap.sustentGame.dto.request.UsuarioRequestDTO;
import br.com.fiap.sustentGame.dto.response.UsuarioResponseDTO;
import br.com.fiap.sustentGame.service.UsuarioService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioControllerTest {
    @Mock
    private UsuarioService usuarioService;

    @InjectMocks
    private UsuarioController usuarioController;

    @Test
    void deveCriarUsuarioRetornando201() {
        var request = new UsuarioRequestDTO("César", "cesar@email.com");
        var response = new UsuarioResponseDTO(1L, "César", "cesar@email.com", 0);
        when(usuarioService.criar(request)).thenReturn(response);

        var resultado = usuarioController.criar(request);

        assertEquals(HttpStatus.CREATED, resultado.getStatusCode());
        assertEquals(response, resultado.getBody());
        verify(usuarioService).criar(request);
    }

    @Test
    void deveListarUsuarios() {
        var usuarios = List.of(new UsuarioResponseDTO(1L, "César", "cesar@email.com", 0));
        when(usuarioService.listar()).thenReturn(usuarios);

        assertEquals(usuarios, usuarioController.listar());
        verify(usuarioService).listar();
    }

    @Test
    void deveBuscarUsuarioPorId() {
        var response = new UsuarioResponseDTO(1L, "César", "cesar@email.com", 0);
        when(usuarioService.buscarPorId(1L)).thenReturn(response);

        assertEquals(response, usuarioController.buscarPorId(1L));
    }

    @Test
    void deveAtualizarUsuario() {
        var request = new UsuarioRequestDTO("Novo nome", "novo@email.com");
        var response = new UsuarioResponseDTO(1L, "Novo nome", "novo@email.com", 0);
        when(usuarioService.atualizar(1L, request)).thenReturn(response);

        assertEquals(response, usuarioController.atualizar(1L, request));
        verify(usuarioService).atualizar(1L, request);
    }

    @Test
    void deveExcluirUsuario() {
        usuarioController.excluir(1L);

        verify(usuarioService).excluir(1L);
    }
}
