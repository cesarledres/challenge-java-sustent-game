
package br.com.fiap.sustentGame.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Entity
@Table(name = "T_VIDEO")
public class Video {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Setter
    private String urlVideo;

    @Setter
    private String status = "PENDENTE";

    private final LocalDateTime dataEnvio = LocalDateTime.now();

    @Setter
    private Integer pontosRecebidos = 0;

    @Setter
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_USUARIO", nullable = false)
    private Usuario usuario;

    public Video(String urlVideo, Usuario usuario) {
        this.urlVideo = urlVideo;
        this.usuario = usuario;
    }

    public Video() {
    }

}
