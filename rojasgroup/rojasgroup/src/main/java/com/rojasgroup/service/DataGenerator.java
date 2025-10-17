package com.rojasgroup.service;

import com.rojasgroup.model.Usuario;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.Metadata;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@ApplicationScoped
public class DataGenerator {

    @Inject
    AiAnalysisService aiService;

    void onStart(@Observes StartupEvent ev) {
        System.out.println("Gerando dados fictícios de atividade...");
        List<Document> todosDocumentos = new ArrayList<>();

        Usuario.listAll().forEach(u -> {
            Usuario user = (Usuario) u;
            List<Document> docsUsuario = gerarDocumentosParaUsuario(user);
            todosDocumentos.addAll(docsUsuario);
        });

        aiService.ingestData(todosDocumentos);
        System.out.println("Todos os dados ingeridos no serviço de IA com sucesso.");
    }

    public List<Document> gerarDocumentosParaUsuario(Usuario user) {
        List<Document> documentos = new ArrayList<>();
        String texto;
        LocalDate date = LocalDate.now();
        String dateStr = date.format(DateTimeFormatter.ISO_LOCAL_DATE);

        Map<String, String> metadataMap = new HashMap<>();
        metadataMap.put("tipo", "modelo_rad");
        metadataMap.put("login", Optional.ofNullable(user.login).orElse("desconhecido"));
        metadataMap.put("nome", Optional.ofNullable(user.nome).orElse("desconhecido"));
        metadataMap.put("cargo", Optional.ofNullable(user.tipo).orElse("desconhecido"));
        metadataMap.put("departamento", Optional.ofNullable(user.descricao).orElse("desconhecido"));
        metadataMap.put("data", dateStr);

        switch (user.tipo) {
            case "bom":
                texto = """
                    Usuário %s (%s) teve desempenho bom em %s.
                    Tempo produtivo: 810 minutos. Tempo ocioso: 0. Tempo proibido: 0.
                    Aplicativos usados: IntelliJ IDEA, Docker Desktop, Eclipse, SqlServer.
                    Sites acessados: quarkus.io, spring.io, mvnrepository.com, dev.azure.com.
                    Qualificação: bom.
                    """.formatted(user.nome, user.login, dateStr);
                break;

            case "ruim":
                texto = """
                    Usuário %s (%s) teve desempenho ruim em %s.
                    Tempo produtivo: 75 minutos. Tempo ocioso: 659. Tempo proibido: 470. Tempo em sites pornográficos: 290.
                    Aplicativos usados: Outlook, Excel.
                    Sites acessados: bet365.com, xvideos.com, splove.com.br, youtube.com, instagram.com, facebook.com.
                    Qualificação: ruim.
                    """.formatted(user.nome, user.login, dateStr);
                break;

            default:
                texto = """
                    Usuário %s (%s) teve desempenho médio em %s.
                    Tempo produtivo: 520 minutos. Tempo ocioso: 240. Tempo proibido: 0.
                    Aplicativos usados: Excel, Eclipse.
                    Sites acessados: github.com, instagram.com, facebook.com.
                    Qualificação: média.
                    """.formatted(user.nome, user.login, dateStr);
                break;
        }

        Metadata metadata = Metadata.from(metadataMap);
        Document doc = Document.from(texto, metadata);
        documentos.add(doc);
        return documentos;
    }
}
