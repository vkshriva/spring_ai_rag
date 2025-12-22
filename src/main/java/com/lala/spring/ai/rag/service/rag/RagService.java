package com.lala.spring.ai.rag.service.rag;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

@Service
public class RagService {
    private final ChatClient chatClient;
    public RagService(ChatClient.Builder chatClientBuilder , VectorStore vectorStore){
    this.chatClient = chatClientBuilder.defaultAdvisors(new QuestionAnswerAdvisor(vectorStore)).build();
    }
  public String getAnswer(String question){
      return chatClient.prompt()
              /*
              Here QuestionAnswer Advisor is question ko vector mein convert karega
              or Fir jo VectorStrore mein similar vectors hain unko retrieve karke
              context ke roop mein use karega answer generate karne ke liye
               */
              .user(question)
              .call()
              .content();
  }

}
