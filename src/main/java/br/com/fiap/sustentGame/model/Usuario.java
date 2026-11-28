package br.com.fiap.sustentGame.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

@Getter
@Entity
@Table(name = "T_USUARIO")
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_USUARIO")
    private Long id;

    @Setter
    @Column(name = "NM_USUARIO")
    private String nome;

    @Setter
    private String email;

    @Setter
    @Min(value = 0, message = "Os pontos não podem ser negativos")
    private Integer pontos = 0;

    public Usuario(Long id, String nome, String email) {
        this.id = id;
        this.nome = nome;
        this.email = email;
    }

    public Usuario() {
    }
}
