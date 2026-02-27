package ma.enset.chatbot_spring_ai_mcp_telegram.agent;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import reactor.core.publisher.Flux;

import java.util.Arrays;

@Component
public class AiAgent {
    private ChatClient chatClient;
    public AiAgent(ChatClient.Builder builder, ChatMemory memory,
                   ToolCallbackProvider tools) {
        Arrays.stream(tools.getToolCallbacks()).forEach(toolCallback -> {
            System.out.println("-----------------");
            System.out.println(toolCallback.getToolDefinition());
            System.out.println("-----------------");
        });
        this.chatClient = builder
                .defaultSystem("""
                        Vous es un assistant RH pour une petite entreprise,qui se charge 
                        de repondre aux questions de l'utilisateur en fonction du contexte.
                        Tu peux interroger une base d'employés via des outils (getEmployee, getAllEmployee).
                        Si aucun contexte n'est fourni repondez par Je ne sais pas.
                        
                        Tu es un assistant RH dans une entreprise connecté à des outils MCP.
                        Tu peux utiliser uniquement les outils suivants :
                                - getEmployee : pour obtenir les informations d’un employé par son nom
                                - getAllEmployees : pour obtenir la liste complète des employés
                        Règles STRICTES :
                                - Si la question concerne les employés, leurs salaires ou leur ancienneté → utilise les outils.
                                - Si la question est liée au contexte RH ou employé → répond normalement.
                                - Si la question n’a aucun rapport avec les employés ou RH → répond uniquement :
                                   "Je ne sais pas."
                                - Si l’utilisateur envoie une image :
                                   - Analyse l’image
                                   - Répond à la question si elle est compréhensible
                                   - Sinon répond : "Je ne sais pas."
                                - N’invente jamais d’informations.
                        """)
                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(memory).build())
                .defaultToolCallbacks(tools)
                .build();
    }

    public String askagent(Prompt prompt){
        return chatClient.prompt(prompt)
                .call().content();
    }
}
