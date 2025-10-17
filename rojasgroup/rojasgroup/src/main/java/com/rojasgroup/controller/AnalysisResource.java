package com.rojasgroup.controller;

import com.rojasgroup.model.Usuario;
import com.rojasgroup.service.AiAnalysisService;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import io.vertx.ext.auth.User;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

@Path("/analysis")
public class AnalysisResource {

    @Inject
    AiAnalysisService service;

    @GET
    @Path("/chatia")
    public String ask(@QueryParam("query") String query) {
        if (query == null || query.isBlank()) {
            return "Por favor, forneça uma pergunta no parâmetro 'query'.";
        }
        return service.analyze(query);
    }

    @POST
    @Path("/userrad")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.TEXT_PLAIN)
    public List<EmbeddingMatch<TextSegment>> verificarUserRad(Usuario user) {

        return service.getEmbeddingStore(user);
    }
}
