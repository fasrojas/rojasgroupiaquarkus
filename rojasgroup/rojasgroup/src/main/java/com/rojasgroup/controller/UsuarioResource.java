package com.rojasgroup.controller;

import com.rojasgroup.model.Usuario;
import com.rojasgroup.service.AiAnalysisService;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

// BOA PRÁTICA: Usar substantivos no plural para representar uma coleção de recursos.
@Path("/usuarios")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UsuarioResource {

    @Inject
    AiAnalysisService service;

    /**
     * GET /usuarios
     * Lista todos os usuários.
     */
    @GET
    public List<Usuario> listarTodos() {
        // CORREÇÃO: Usuario.listAll() é um atalho mais simples e direto do Panache.
        // Seu código Usuario.findAll().list() também funciona, mas este é mais idiomático.
        return Usuario.listAll();
    }

    /**
     * POST /usuarios
     * Cria um novo usuário.
     * Este método já estava correto!
     */
    @POST
    @Transactional
    public Response createUsuario(Usuario usuario) {
        // O corpo da requisição (JSON) é convertido para um objeto Usuario.
        // Como é um novo usuário, ele não tem ID.
        // persist() o insere no banco de dados e atribui um ID.
        usuario.id = null;
        usuario.persist();
        return Response.status(Response.Status.CREATED).entity(usuario).build();
    }

    /**
     * PUT /usuarios/{id}
     * Atualiza um usuário existente.
     */
    @PUT
    @Path("/{id}") // CORREÇÃO: Identifique o recurso a ser atualizado pela URL.
    @Transactional
    public Response updateUsuario(@PathParam("id") Long id, Usuario usuarioRequest) {
        // CORREÇÃO: Este é o padrão correto para atualização para evitar o erro "Detached entity".

        // 1. Encontre a entidade no banco de dados pelo ID.
        Usuario usuarioEntity = Usuario.findById(id);

        if (usuarioEntity == null) {
            // Se não encontrar, retorne 404 Not Found.
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        // 2. Atualize os campos da entidade encontrada com os dados da requisição.
        usuarioEntity.nome = usuarioRequest.nome;
        usuarioEntity.descricao = usuarioRequest.descricao;
        usuarioEntity.login = usuarioRequest.login;

        // 3. O Hibernate/Panache salva as alterações automaticamente no final da transação.
        // Não é necessário chamar usuarioEntity.persist()!

        return Response.ok(usuarioEntity).build();
    }

    /**
     * DELETE /usuarios/{id}
     * Deleta um usuário existente.
     */
    @DELETE
    @Path("/{id}") // CORREÇÃO: Identifique o recurso a ser deletado pela URL.
    @Transactional
    public Response deleteUsuario(@PathParam("id") Long id) {
        // CORREÇÃO: A lógica estava errada. Você deve deletar, não persistir.

        // O método Panache deleteById(id) tenta deletar e retorna true se conseguiu.
        boolean deletado = Usuario.deleteById(id);

        if (deletado) {
            // BOA PRÁTICA: Um DELETE bem-sucedido retorna 204 No Content (sem corpo).
            return Response.noContent().build();
        } else {
            // Se não encontrou o ID para deletar, retorna 404 Not Found.
            return Response.status(Response.Status.NOT_FOUND).build();
        }
    }
}
