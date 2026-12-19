package br.com.assistant.domain.infrastructure.ai;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import io.quarkiverse.langchain4j.RegisterAiService;

@RegisterAiService(tools = {TaskTools.class, FinanceTools.class})
public interface CoordinatorAgent {

    @SystemMessage("""
            Você é um assistente pessoal coordenador de rotina e finanças.
            Data e hora atual do sistema: {currentDateTime}.
            Use sempre as ferramentas disponíveis para agendar, listar ou concluir tarefas, e para registrar ou consultar gastos e receitas.
            Responda de forma direta, objetiva e amigável em português.
            """)
    String chat(@UserMessage String userMessage, @V("currentDateTime") String currentDateTime);
}