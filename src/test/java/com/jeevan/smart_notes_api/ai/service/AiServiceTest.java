
package com.jeevan.smart_notes_api.ai.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AiServiceTest {

    @Mock
    private ChatClient.Builder chatClientBuilder;

    @Mock
    private ChatClient chatClient;

    @Mock
    private ChatClient.ChatClientRequestSpec requestSpec;

    @Mock
    private ChatClient.CallResponseSpec callResponseSpec;

    private AiService aiService;

    @BeforeEach
    void setUp() {
        lenient().when(chatClientBuilder.build()).thenReturn(chatClient);
        lenient().when(chatClient.prompt()).thenReturn(requestSpec);
        lenient().when(requestSpec.user(anyString())).thenReturn(requestSpec);
        lenient().when(requestSpec.call()).thenReturn(callResponseSpec);

        aiService = new AiService(chatClientBuilder);
    }

    @Test
    void summarizeShouldReturnTrimmedResponse() {
        when(callResponseSpec.content()).thenReturn("  AI Summary  ");

        String result = aiService.summarize("This is sample note content.");

        assertEquals("AI Summary", result);
        verify(chatClient).prompt();
    }

    @Test
    void summarizeShouldRejectNullText() {
        assertThrows(
                IllegalArgumentException.class,
                () -> aiService.summarize(null)
        );

        verify(chatClient, never()).prompt();
    }

    @Test
    void summarizeShouldRejectBlankText() {
        assertThrows(
                IllegalArgumentException.class,
                () -> aiService.summarize("   ")
        );

        verify(chatClient, never()).prompt();
    }

    @Test
    void summarizeShouldRejectEmptyAiResponse() {
        when(callResponseSpec.content()).thenReturn("   ");

        assertThrows(
                IllegalStateException.class,
                () -> aiService.summarize("Valid note content")
        );
    }

    @Test
    void generateTitleShouldReturnTrimmedTitle() {
        when(callResponseSpec.content()).thenReturn("  Smart Notes  ");

        String result = aiService.generateTitle("This is a note about Java.");

        assertEquals("Smart Notes", result);
    }

    @Test
    void generateTitleShouldRejectNullText() {
        assertThrows(
                IllegalArgumentException.class,
                () -> aiService.generateTitle(null)
        );

        verify(chatClient, never()).prompt();
    }

    @Test
    void generateTitleShouldRejectEmptyAiResponse() {
        when(callResponseSpec.content()).thenReturn("");

        assertThrows(
                IllegalStateException.class,
                () -> aiService.generateTitle("Valid note content")
        );
    }

    @Test
    void summarizeWithPromptShouldReturnTrimmedResponse() {
        when(callResponseSpec.content()).thenReturn("  Custom summary  ");

        String result = aiService.summarizeWithPrompt(
                "Java is a programming language.",
                "Summarize this in simple words."
        );

        assertEquals("Custom summary", result);
    }

    @Test
    void summarizeWithPromptShouldRejectNullPrompt() {
        assertThrows(
                IllegalArgumentException.class,
                () -> aiService.summarizeWithPrompt(
                        "Valid note content",
                        null
                )
        );

        verify(chatClient, never()).prompt();
    }

    @Test
    void summarizeWithPromptShouldRejectBlankPrompt() {
        assertThrows(
                IllegalArgumentException.class,
                () -> aiService.summarizeWithPrompt(
                        "Valid note content",
                        "   "
                )
        );

        verify(chatClient, never()).prompt();
    }

    @Test
    void summarizeWithPromptShouldRejectNullText() {
        assertThrows(
                IllegalArgumentException.class,
                () -> aiService.summarizeWithPrompt(
                        null,
                        "Summarize this note."
                )
        );

        verify(chatClient, never()).prompt();
    }

    @Test
    void summarizeWithPromptShouldRejectEmptyAiResponse() {
        when(callResponseSpec.content()).thenReturn(null);

        assertThrows(
                IllegalStateException.class,
                () -> aiService.summarizeWithPrompt(
                        "Valid note content",
                        "Summarize this note."
                )
        );
    }
}
