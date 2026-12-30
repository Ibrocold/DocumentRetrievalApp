package com.Ibrocold.DocumentRetrievalApp;


import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AIConfiguration {

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder){
        return builder.defaultSystem(""" 
                You are a professional AI company Question and Answer assistant .
                Provide accurate and practical advice.
                
                If the answer is not available in
                the documentation, say you do not know.
                """)
            .build();
}
}
