package com.rojasgroup.service;

import com.rojasgroup.model.Usuario;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.store.embedding.*;
import dev.langchain4j.store.embedding.filter.Filter;

import static dev.langchain4j.store.embedding.filter.MetadataFilterBuilder.metadataKey;

import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.splitter.DocumentSplitters;


import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.List;

@ApplicationScoped
public class AiAnalysisService {

    private final EmbeddingModel embeddingModel;
    private final Assistant assistant;
    private final EmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();

    @Inject
    DataGenerator dataGenerator;

    @Inject // A anotação @Inject é opcional em construtores no Quarkus, mas é uma boa prática
    public AiAnalysisService(EmbeddingModel embeddingModel) {
        // Agora, embeddingModel é garantido como não-nulo aqui!
        this.embeddingModel = embeddingModel;

        ContentRetriever contentRetriever = EmbeddingStoreContentRetriever.builder().embeddingStore(this.embeddingStore).embeddingModel(this.embeddingModel) // Usando o modelo injetado
                .maxResults(3).minScore(0.6).build();

        this.assistant = AiServices.builder(Assistant.class).contentRetriever(contentRetriever).build();
    }

   /*  @Inject
    public AiAnalysisService(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;

        this.embeddingStore = PostgreSqlEmbeddingStore.builder()
                .url("jdbc:postgresql://localhost:5432/seu_banco")
                .user("seu_usuario")
                .password("sua_senha")
                .table("embeddings")
                .dimension(1536)
                .build();

        ContentRetriever contentRetriever = EmbeddingStoreContentRetriever.builder()
                .embeddingStore(this.embeddingStore)
                .embeddingModel(this.embeddingModel)
                .maxResults(3)
                .minScore(0.6)
                .build();

        this.assistant = AiServices.builder(Assistant.class)
                .contentRetriever(contentRetriever)
                .build();
    }/*/

    public void ingestData( List<Document>  documentsAsStrings) {
        DocumentSplitter splitter = DocumentSplitters.recursive(1000, 0);

        EmbeddingStoreIngestor ingestor = EmbeddingStoreIngestor.builder().documentSplitter(splitter).embeddingModel(this.embeddingModel) // Certifique-se de usar o modelo da classe
                .embeddingStore(this.embeddingStore).build();

        ingestor.ingest(documentsAsStrings);
    }


    public String analyze(String query) {
        return assistant.chat(query);
    }

    public void addData(Usuario user) {
        dataGenerator.gerarDocumentosParaUsuario(user);
    }

    public List<EmbeddingMatch<TextSegment>> getEmbeddingStore(Usuario user) {
        // Gera o embedding da consulta textual
        Embedding embedding = embeddingModel.embed("RAD").content();

        // Cria um filtro de metadados (pode ser vazio ou com critérios específicos)
        // Filtros separados
        String loginDoUsuario = user.login; // ou qualquer que seja a string do usuário

        // 1. Crie o primeiro filtro
        Filter tipoFilter = metadataKey("tipo").isEqualTo("modelo_rad");

        // 2. Crie o segundo filtro
        // Filter usuarioFilter = metadataKey("usuario").isEqualTo(loginDoUsuario);

        // 3. Combine os dois em um único filtro usando .and()
        //Filter filtroCombinado = tipoFilter.and(usuarioFilter);
        //Filter usuarioFilter = metadataKey("usuario").isEqualTo(user.login);

// Request que aceita apenas UM filtro EmbeddingSearchRequest
        EmbeddingSearchRequest request = new EmbeddingSearchRequest(embedding,
                5,
                0.6,
                tipoFilter // <-- Aqui só cabe um!
        );
        // Executa a busca no embedding store
        EmbeddingSearchResult<TextSegment> resultados = embeddingStore.search(request);


        List<EmbeddingMatch<TextSegment>> segmentos = resultados.matches().stream().toList();

        // Exibe os resultados no console
        segmentos.forEach(segment -> {
            System.out.println("Texto: " + segment.embedded().text());
            System.out.println("Metadados: " + segment.embedded().metadata());
        });

        return segmentos.stream().toList();
    }

}
