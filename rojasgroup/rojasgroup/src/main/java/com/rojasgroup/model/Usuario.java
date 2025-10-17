package com.rojasgroup.model;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;

/**
 * Entidade que representa um Usuário no sistema.
 */
@Entity
public class Usuario extends PanacheEntity {

    /**
     * Nome completo do usuário. Campo obrigatório.
     */
    @Column(nullable = false, length = 100)
    public String nome;

    /**
     * Uma breve descrição ou biografia do usuário. Campo opcional.
     * Pode ser um texto mais longo, então definimos um tamanho maior no banco.
     */
    @Column(length = 500)
    public String descricao;

    /**
     * Login único do usuário para acesso ao sistema. Campo obrigatório.
     */
    @Column(unique = true, nullable = false, length = 50)
    public String login;

    @Column(length = 10)
    public String tipo;

}
