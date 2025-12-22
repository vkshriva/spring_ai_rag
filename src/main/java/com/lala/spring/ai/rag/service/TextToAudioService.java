package com.lala.spring.ai.rag.service;


import org.springframework.ai.openai.OpenAiAudioSpeechModel;
import org.springframework.ai.openai.OpenAiAudioSpeechOptions;
import org.springframework.ai.openai.api.OpenAiAudioApi;
import org.springframework.ai.openai.audio.speech.SpeechPrompt;
import org.springframework.ai.openai.audio.speech.SpeechResponse;
import org.springframework.stereotype.Service;

@Service
public class TextToAudioService {
    private final OpenAiAudioSpeechModel speechModel;

    public TextToAudioService(OpenAiAudioSpeechModel speechModel){
        this.speechModel = speechModel;
    }

    public byte[] getAudio(String message,String voice, Double speed,String format){

        OpenAiAudioApi.SpeechRequest.Voice voiceEnum = parseVoice(voice);
        OpenAiAudioApi.SpeechRequest.AudioResponseFormat formatEnum = parseFormat(format);
        double speedVal = (speed != null && speed > 0) ? speed : 1.0f;

        OpenAiAudioSpeechOptions speechOptions =
                OpenAiAudioSpeechOptions
                        .builder()
                        .model("tts-1")
                        .voice(voiceEnum)
                        .responseFormat(formatEnum)
                        .speed((float)speedVal)
                        .build();

        SpeechPrompt speechPrompt = new SpeechPrompt(message,speechOptions);
        SpeechResponse response = speechModel.call(speechPrompt);
        return  response.getResult().getOutput();
    }

    private OpenAiAudioApi.SpeechRequest.Voice parseVoice(String voice) {
        if (voice == null) {
            return OpenAiAudioApi.SpeechRequest.Voice.ALLOY;
        }
        try {
            return OpenAiAudioApi.SpeechRequest.Voice.valueOf(voice.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return OpenAiAudioApi.SpeechRequest.Voice.ALLOY;
        }
    }

    private OpenAiAudioApi.SpeechRequest.AudioResponseFormat parseFormat(String format) {
        if (format == null) {
            return OpenAiAudioApi.SpeechRequest.AudioResponseFormat.MP3;
        }
        try {
            return OpenAiAudioApi.SpeechRequest.AudioResponseFormat.valueOf(format.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return OpenAiAudioApi.SpeechRequest.AudioResponseFormat.MP3;
        }
    }
}
