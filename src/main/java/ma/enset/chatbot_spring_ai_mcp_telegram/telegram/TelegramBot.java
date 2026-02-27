package ma.enset.chatbot_spring_ai_mcp_telegram.telegram;

import jakarta.annotation.PostConstruct;
import ma.enset.chatbot_spring_ai_mcp_telegram.agent.AiAgent;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.content.Media;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Component;
import org.springframework.util.MimeTypeUtils;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.api.methods.ActionType;
import org.telegram.telegrambots.meta.api.methods.GetFile;
import org.telegram.telegrambots.meta.api.methods.send.SendChatAction;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.File;
import org.telegram.telegrambots.meta.api.objects.PhotoSize;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;

@Component
public class TelegramBot extends TelegramLongPollingBot {
    @Value("${telegram.api.key}")
    private String telegrambottoken;
    private AiAgent aiAgent;
    public  TelegramBot(AiAgent aiAgent) {
        this.aiAgent = aiAgent;
    }
    //Subscribe d'agent a l'API
    @PostConstruct
    public void RegisterTelegramBot(){
        try {
            TelegramBotsApi telegramBotsApi=new TelegramBotsApi(
                    DefaultBotSession.class);
            telegramBotsApi.registerBot(this);
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }
    }
    @Override
    public void onUpdateReceived(Update telegramrequest) {
        try {
            if (!telegramrequest.hasMessage()) return;
            String msgtxt= telegramrequest.getMessage().getText();
            Long chatId=telegramrequest.getMessage().getChatId();
            List<PhotoSize> photos= telegramrequest.getMessage().getPhoto();
            List<Media> mediaList =new ArrayList<>();
            String caption=null;
            if (photos!=null){
                caption =telegramrequest.getMessage().getCaption();
                if (caption==null) caption="What do you see in this image";

                for(PhotoSize ps:photos){
                    String fileId= ps.getFileId();
                    GetFile getFile=new GetFile();
                    getFile.setFileId(fileId);
                    File file =execute(getFile);
                    String filePath= file.getFilePath();
                    String texturl="https://api.telegram.org/file/bot"+getBotToken()+"/"+filePath;
                    URL fileurl = new URL(texturl);
                    mediaList.add(Media.builder()
                            .id(fileId)
                            .mimeType(MimeTypeUtils.IMAGE_PNG)
                            .data(new UrlResource(fileurl))
                            .build());

                }
            }
            String query=msgtxt!=null?msgtxt:caption;
            UserMessage userMessage = UserMessage.builder()
                    .text(query)
                    .media(mediaList)
                    .build();
            sendTypingQuestion(chatId);
            String answer =aiAgent.askagent(new Prompt(userMessage));
            sendTextMsg(chatId,answer);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }
    @Override
    public String getBotUsername() {
        return "AIENSETBOT";
    }
    @Override
    public String getBotToken() {
        return telegrambottoken;
    }
    private void sendTextMsg(long chatId,String text) throws TelegramApiException {
        SendMessage sendMessage=new SendMessage(String.valueOf(chatId),text);
        execute(sendMessage);
    }

    private void sendTypingQuestion(long chatId) throws TelegramApiException {
        SendChatAction sendChatAction= new SendChatAction();
        sendChatAction.setChatId(String.valueOf(chatId));
        sendChatAction.setAction(ActionType.TYPING);
        execute(sendChatAction);
    }
}
