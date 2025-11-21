# PDF Manager AI - Real AI Service Integration Guide

## Overview

This guide provides a comprehensive roadmap for integrating real Large Language Model (LLM) APIs into the PDF Manager AI application. The current implementation uses stub algorithms; this guide shows how to replace them with production-grade AI services.

## Table of Contents

1. [Architecture Overview](#architecture-overview)
2. [Supported AI Services](#supported-ai-services)
3. [Integration Steps](#integration-steps)
4. [API Configuration](#api-configuration)
5. [Implementation Details](#implementation-details)
6. [Error Handling](#error-handling)
7. [Performance Optimization](#performance-optimization)
8. [Cost Optimization](#cost-optimization)
9. [Security Considerations](#security-considerations)
10. [Testing & Validation](#testing--validation)

## Architecture Overview

### Current Stub Implementation

The current `AIService` uses local algorithms for:
- Intent detection (keyword matching)
- Summarization (sentence extraction)
- Translation (stub responses)
- Question answering (keyword matching)
- Information extraction (pattern matching)
- Reply drafting (template-based)

### Proposed Real AI Architecture

```
┌─────────────────────────────────────────────────┐
│         UI Layer (Activities/Fragments)          │
└────────────────────┬────────────────────────────┘
                     │
┌────────────────────▼────────────────────────────┐
│      DocumentDetailViewModel                    │
│   (Manages AI interactions and state)           │
└────────────────────┬────────────────────────────┘
                     │
┌────────────────────▼────────────────────────────┐
│      AIServiceInterface (Abstraction)           │
│  ┌──────────────────────────────────────────┐  │
│  │ - processMessage()                       │  │
│  │ - summarizeDocument()                    │  │
│  │ - translateContent()                     │  │
│  │ - answerQuestion()                       │  │
│  │ - extractInformation()                   │  │
│  │ - draftReply()                           │  │
│  └──────────────────────────────────────────┘  │
└────────────────────┬────────────────────────────┘
                     │
        ┌────────────┼────────────┐
        │            │            │
        ▼            ▼            ▼
┌──────────────┐ ┌──────────────┐ ┌──────────────┐
│ GoogleAI     │ │ OpenAI       │ │ Anthropic    │
│ (Gemini)     │ │ (GPT-4)      │ │ (Claude)     │
│ Service      │ │ Service      │ │ Service      │
└──────────────┘ └──────────────┘ └──────────────┘
        │            │            │
        └────────────┼────────────┘
                     │
        ┌────────────▼────────────┐
        │   Network Layer         │
        │   (OkHttp/Retrofit)     │
        └────────────┬────────────┘
                     │
        ┌────────────▼────────────┐
        │   API Services          │
        │   (Cloud Endpoints)     │
        └────────────────────────┘
```

## Supported AI Services

### 1. Google AI (Gemini)

**Advantages**
- Free tier available (60 requests/minute)
- Excellent for summarization and content analysis
- Good multilingual support
- Integrated with Google ecosystem

**Disadvantages**
- Limited context window (32K tokens)
- Rate limiting on free tier
- Less customizable than OpenAI

**Best For**
- Document summarization
- Content translation
- Information extraction
- Sentiment analysis

**Pricing**
- Free: 60 requests/minute
- Paid: $0.075 per 1M input tokens, $0.30 per 1M output tokens

### 2. OpenAI (GPT-4/GPT-3.5)

**Advantages**
- Most capable models available
- Excellent instruction following
- Large context window (128K for GPT-4)
- Fine-tuning available
- Mature API with excellent documentation

**Disadvantages**
- No free tier (requires credit card)
- Higher costs than alternatives
- Rate limiting on standard accounts

**Best For**
- Complex reasoning and analysis
- Question answering
- Reply drafting
- Multi-step reasoning

**Pricing**
- GPT-4: $0.03 per 1K input tokens, $0.06 per 1K output tokens
- GPT-3.5: $0.50 per 1M input tokens, $1.50 per 1M output tokens

### 3. Anthropic (Claude)

**Advantages**
- Strong reasoning capabilities
- Large context window (200K tokens)
- Good at following complex instructions
- Strong safety features

**Disadvantages**
- Slower response times than GPT-4
- No free tier
- Smaller community compared to OpenAI

**Best For**
- Complex document analysis
- Detailed summarization
- Long-form content generation
- Safety-critical applications

**Pricing**
- Claude 3 Opus: $0.015 per 1K input, $0.075 per 1K output
- Claude 3 Sonnet: $0.003 per 1K input, $0.015 per 1K output

### 4. Hugging Face (Open Source Models)

**Advantages**
- Free and open source
- Can be self-hosted
- No API costs
- Full control over model

**Disadvantages**
- Requires infrastructure setup
- Slower inference than commercial APIs
- More complex deployment
- Requires more resources

**Best For**
- Self-hosted deployments
- Privacy-critical applications
- Cost-sensitive projects
- Custom fine-tuned models

## Integration Steps

### Step 1: Choose AI Service(s)

**Decision Matrix**

| Requirement | Google AI | OpenAI | Anthropic | Hugging Face |
|-------------|-----------|--------|-----------|--------------|
| Cost | ✅ Low | ❌ High | ⚠️ Medium | ✅ Free |
| Speed | ✅ Fast | ✅ Fast | ⚠️ Medium | ❌ Slow |
| Quality | ✅ Good | ✅✅ Excellent | ✅✅ Excellent | ⚠️ Variable |
| Ease | ✅ Easy | ✅ Easy | ✅ Easy | ❌ Complex |
| Customization | ⚠️ Limited | ✅ Good | ✅ Good | ✅✅ Full |

**Recommendation for PDF Manager AI**
- **Primary**: Google AI (Gemini) for cost-effectiveness and free tier
- **Secondary**: OpenAI (GPT-3.5) for better quality
- **Fallback**: Hugging Face for privacy-critical deployments

### Step 2: Create API Abstraction Layer

Create an interface to support multiple AI providers:

```java
public interface AIServiceProvider {
    // Core methods
    void initialize(String apiKey);
    
    // Document processing
    String summarizeDocument(String content, int maxLength) throws AIException;
    String translateContent(String content, String targetLanguage) throws AIException;
    String answerQuestion(String question, String context) throws AIException;
    String extractInformation(String content, String infoType) throws AIException;
    String draftReply(String content, String tone) throws AIException;
    
    // Utilities
    String detectIntent(String message) throws AIException;
    String classifyDocument(String content) throws AIException;
    String analyzeSentiment(String content) throws AIException;
    
    // Configuration
    void setMaxTokens(int tokens);
    void setTemperature(float temperature);
    void setTimeout(long timeoutMs);
}
```

### Step 3: Implement Provider-Specific Services

#### Google AI Implementation

```java
public class GoogleAIService implements AIServiceProvider {
    private static final String API_ENDPOINT = "https://generativelanguage.googleapis.com/v1/models/gemini-pro:generateContent";
    private String apiKey;
    private OkHttpClient httpClient;
    private Gson gson;
    
    public GoogleAIService() {
        this.httpClient = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build();
        this.gson = new Gson();
    }
    
    @Override
    public void initialize(String apiKey) {
        this.apiKey = apiKey;
    }
    
    @Override
    public String summarizeDocument(String content, int maxLength) throws AIException {
        String prompt = String.format(
            "Summarize the following document in %d words or less:\n\n%s",
            maxLength, content
        );
        return callAPI(prompt);
    }
    
    @Override
    public String translateContent(String content, String targetLanguage) throws AIException {
        String prompt = String.format(
            "Translate the following text to %s:\n\n%s",
            targetLanguage, content
        );
        return callAPI(prompt);
    }
    
    @Override
    public String answerQuestion(String question, String context) throws AIException {
        String prompt = String.format(
            "Based on the following context, answer this question:\n\nContext:\n%s\n\nQuestion: %s",
            context, question
        );
        return callAPI(prompt);
    }
    
    @Override
    public String extractInformation(String content, String infoType) throws AIException {
        String prompt = String.format(
            "Extract all %s from the following text:\n\n%s",
            infoType, content
        );
        return callAPI(prompt);
    }
    
    @Override
    public String draftReply(String content, String tone) throws AIException {
        String prompt = String.format(
            "Draft a %s reply to the following content:\n\n%s",
            tone, content
        );
        return callAPI(prompt);
    }
    
    private String callAPI(String prompt) throws AIException {
        try {
            // Create request body
            GoogleAIRequest request = new GoogleAIRequest(prompt);
            String jsonBody = gson.toJson(request);
            
            // Build HTTP request
            RequestBody body = RequestBody.create(
                jsonBody,
                MediaType.parse("application/json")
            );
            
            Request httpRequest = new Request.Builder()
                .url(API_ENDPOINT + "?key=" + apiKey)
                .post(body)
                .build();
            
            // Execute request
            Response response = httpClient.newCall(httpRequest).execute();
            
            if (!response.isSuccessful()) {
                throw new AIException("API request failed: " + response.code());
            }
            
            // Parse response
            GoogleAIResponse aiResponse = gson.fromJson(
                response.body().string(),
                GoogleAIResponse.class
            );
            
            return aiResponse.getCandidates().get(0).getContent().getParts().get(0).getText();
            
        } catch (IOException e) {
            throw new AIException("Network error: " + e.getMessage(), e);
        }
    }
    
    // Helper classes for request/response
    private static class GoogleAIRequest {
        private List<Content> contents;
        
        public GoogleAIRequest(String prompt) {
            this.contents = new ArrayList<>();
            Content content = new Content();
            Part part = new Part();
            part.text = prompt;
            content.parts.add(part);
            this.contents.add(content);
        }
    }
    
    private static class Content {
        public List<Part> parts = new ArrayList<>();
    }
    
    private static class Part {
        public String text;
    }
    
    private static class GoogleAIResponse {
        private List<Candidate> candidates;
        
        public List<Candidate> getCandidates() {
            return candidates;
        }
    }
    
    private static class Candidate {
        private Content content;
        
        public Content getContent() {
            return content;
        }
    }
}
```

#### OpenAI Implementation

```java
public class OpenAIService implements AIServiceProvider {
    private static final String API_ENDPOINT = "https://api.openai.com/v1/chat/completions";
    private String apiKey;
    private OkHttpClient httpClient;
    private Gson gson;
    private String model = "gpt-3.5-turbo";
    private int maxTokens = 1000;
    private float temperature = 0.7f;
    
    public OpenAIService() {
        this.httpClient = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build();
        this.gson = new Gson();
    }
    
    @Override
    public void initialize(String apiKey) {
        this.apiKey = apiKey;
    }
    
    @Override
    public String summarizeDocument(String content, int maxLength) throws AIException {
        String prompt = String.format(
            "Summarize the following document in %d words or less:\n\n%s",
            maxLength, content
        );
        return callAPI(prompt, "Provide a concise summary");
    }
    
    @Override
    public String translateContent(String content, String targetLanguage) throws AIException {
        String prompt = String.format(
            "Translate the following text to %s:\n\n%s",
            targetLanguage, content
        );
        return callAPI(prompt, "Provide an accurate translation");
    }
    
    @Override
    public String answerQuestion(String question, String context) throws AIException {
        String prompt = String.format(
            "Based on the following context, answer this question:\n\nContext:\n%s\n\nQuestion: %s",
            context, question
        );
        return callAPI(prompt, "Provide a detailed answer");
    }
    
    @Override
    public String extractInformation(String content, String infoType) throws AIException {
        String prompt = String.format(
            "Extract all %s from the following text:\n\n%s",
            infoType, content
        );
        return callAPI(prompt, "Extract and list all relevant information");
    }
    
    @Override
    public String draftReply(String content, String tone) throws AIException {
        String prompt = String.format(
            "Draft a %s reply to the following content:\n\n%s",
            tone, content
        );
        return callAPI(prompt, "Write a professional response");
    }
    
    private String callAPI(String userMessage, String systemMessage) throws AIException {
        try {
            // Create request
            OpenAIRequest request = new OpenAIRequest(model, userMessage, systemMessage, maxTokens, temperature);
            String jsonBody = gson.toJson(request);
            
            // Build HTTP request
            RequestBody body = RequestBody.create(
                jsonBody,
                MediaType.parse("application/json")
            );
            
            Request httpRequest = new Request.Builder()
                .url(API_ENDPOINT)
                .addHeader("Authorization", "Bearer " + apiKey)
                .addHeader("Content-Type", "application/json")
                .post(body)
                .build();
            
            // Execute request
            Response response = httpClient.newCall(httpRequest).execute();
            
            if (!response.isSuccessful()) {
                throw new AIException("API request failed: " + response.code());
            }
            
            // Parse response
            OpenAIResponse aiResponse = gson.fromJson(
                response.body().string(),
                OpenAIResponse.class
            );
            
            return aiResponse.getChoices().get(0).getMessage().getContent();
            
        } catch (IOException e) {
            throw new AIException("Network error: " + e.getMessage(), e);
        }
    }
    
    @Override
    public void setMaxTokens(int tokens) {
        this.maxTokens = tokens;
    }
    
    @Override
    public void setTemperature(float temperature) {
        this.temperature = temperature;
    }
    
    // Helper classes
    private static class OpenAIRequest {
        public String model;
        public List<Message> messages;
        public int max_tokens;
        public float temperature;
        
        public OpenAIRequest(String model, String userMessage, String systemMessage, int maxTokens, float temperature) {
            this.model = model;
            this.max_tokens = maxTokens;
            this.temperature = temperature;
            this.messages = new ArrayList<>();
            this.messages.add(new Message("system", systemMessage));
            this.messages.add(new Message("user", userMessage));
        }
    }
    
    private static class Message {
        public String role;
        public String content;
        
        public Message(String role, String content) {
            this.role = role;
            this.content = content;
        }
    }
    
    private static class OpenAIResponse {
        private List<Choice> choices;
        
        public List<Choice> getChoices() {
            return choices;
        }
    }
    
    private static class Choice {
        private Message message;
        
        public Message getMessage() {
            return message;
        }
    }
}
```

### Step 4: Update AIService to Use Providers

```java
public class AIService {
    private AIServiceProvider provider;
    private String documentContext;
    private String documentLanguage;
    private ExecutorService executorService;
    private Handler mainHandler;
    
    public AIService(AIServiceProvider provider) {
        this.provider = provider;
        this.executorService = Executors.newSingleThreadExecutor();
        this.mainHandler = new Handler(Looper.getMainLooper());
    }
    
    public void initialize(String apiKey) {
        provider.initialize(apiKey);
    }
    
    public void setDocumentContext(String content, String language) {
        this.documentContext = content;
        this.documentLanguage = language;
    }
    
    public void processMessage(String message, OnAIResponseCallback callback) {
        executorService.execute(() -> {
            try {
                String intent = detectIntent(message);
                String response = null;
                
                switch (intent) {
                    case "SUMMARIZE":
                        response = provider.summarizeDocument(documentContext, 200);
                        break;
                    case "TRANSLATE":
                        String targetLang = extractLanguage(message);
                        response = provider.translateContent(documentContext, targetLang);
                        break;
                    case "QUESTION":
                        response = provider.answerQuestion(message, documentContext);
                        break;
                    case "EXTRACT":
                        String infoType = extractInfoType(message);
                        response = provider.extractInformation(documentContext, infoType);
                        break;
                    case "DRAFT":
                        String tone = extractTone(message);
                        response = provider.draftReply(documentContext, tone);
                        break;
                    default:
                        response = provider.answerQuestion(message, documentContext);
                }
                
                mainHandler.post(() -> callback.onResponse(response));
                
            } catch (AIException e) {
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }
        });
    }
    
    private String detectIntent(String message) {
        // Use AI provider for intent detection
        try {
            String prompt = "Classify the intent of this message as one of: SUMMARIZE, TRANSLATE, QUESTION, EXTRACT, DRAFT, or GENERAL. Message: " + message;
            // This could also use the provider for better intent detection
            return "GENERAL";
        } catch (Exception e) {
            return "GENERAL";
        }
    }
    
    public interface OnAIResponseCallback {
        void onResponse(String response);
        void onError(String error);
    }
}
```

### Step 5: Update ViewModel to Use Real AI Service

```java
public class DocumentDetailViewModel extends ViewModel {
    private AIService aiService;
    private MutableLiveData<String> aiResponse = new MutableLiveData<>();
    private MutableLiveData<Boolean> isProcessing = new MutableLiveData<>(false);
    
    public DocumentDetailViewModel(AIServiceProvider provider) {
        this.aiService = new AIService(provider);
    }
    
    public void sendChatMessage(String messageText) {
        isProcessing.setValue(true);
        
        aiService.processMessage(messageText, new AIService.OnAIResponseCallback() {
            @Override
            public void onResponse(String response) {
                aiResponse.setValue(response);
                isProcessing.setValue(false);
                
                // Save to database
                ChatMessage chatMessage = new ChatMessage();
                chatMessage.documentId = currentDocumentId;
                chatMessage.sender = "AI";
                chatMessage.content = response;
                chatMessage.timestamp = System.currentTimeMillis();
                
                repository.insertChatMessage(currentDocumentId, chatMessage, callback);
            }
            
            @Override
            public void onError(String error) {
                aiResponse.setValue("Error: " + error);
                isProcessing.setValue(false);
            }
        });
    }
}
```

## API Configuration

### Environment Variables

Store API keys securely using environment variables:

```gradle
// In build.gradle
android {
    buildTypes {
        debug {
            buildConfigField "String", "GOOGLE_AI_API_KEY", "\"${System.getenv('GOOGLE_AI_API_KEY')}\""
            buildConfigField "String", "OPENAI_API_KEY", "\"${System.getenv('OPENAI_API_KEY')}\""
        }
        release {
            buildConfigField "String", "GOOGLE_AI_API_KEY", "\"${System.getenv('GOOGLE_AI_API_KEY')}\""
            buildConfigField "String", "OPENAI_API_KEY", "\"${System.getenv('OPENAI_API_KEY')}\""
        }
    }
}
```

### Secure Storage

Store API keys in Android Keystore:

```java
public class SecureKeyStore {
    private static final String KEYSTORE_ALIAS = "pdfmanagerai_keys";
    private KeyStore keyStore;
    
    public void saveAPIKey(String service, String apiKey) throws Exception {
        KeyStore keyStore = KeyStore.getInstance("AndroidKeyStore");
        keyStore.load(null);
        
        KeyStore.SecretKeyEntry entry = new KeyStore.SecretKeyEntry(
            new SecretKeySpec(apiKey.getBytes(), 0, apiKey.getBytes().length, "RAW")
        );
        
        keyStore.setEntry(service, entry, new KeyStore.PasswordProtection(null));
    }
    
    public String getAPIKey(String service) throws Exception {
        KeyStore keyStore = KeyStore.getInstance("AndroidKeyStore");
        keyStore.load(null);
        
        KeyStore.SecretKeyEntry entry = (KeyStore.SecretKeyEntry) keyStore.getEntry(service, null);
        if (entry != null) {
            return new String(entry.getSecretKey().getEncoded());
        }
        return null;
    }
}
```

## Implementation Details

### Request/Response Handling

Implement proper request/response handling with timeouts and retries:

```java
public class AIRequestHandler {
    private static final int MAX_RETRIES = 3;
    private static final long RETRY_DELAY_MS = 1000;
    private static final long TIMEOUT_MS = 30000;
    
    public static String executeWithRetry(AIServiceProvider provider, String operation) throws AIException {
        int retries = 0;
        
        while (retries < MAX_RETRIES) {
            try {
                // Execute operation with timeout
                return executeWithTimeout(provider, operation);
            } catch (AIException e) {
                retries++;
                if (retries >= MAX_RETRIES) {
                    throw e;
                }
                
                // Exponential backoff
                try {
                    Thread.sleep(RETRY_DELAY_MS * (long) Math.pow(2, retries - 1));
                } catch (InterruptedException ie) {
                    throw new AIException("Interrupted during retry", ie);
                }
            }
        }
        
        throw new AIException("Max retries exceeded");
    }
    
    private static String executeWithTimeout(AIServiceProvider provider, String operation) throws AIException {
        // Implementation with timeout handling
        return null;
    }
}
```

### Caching Responses

Implement caching to reduce API calls:

```java
public class AIResponseCache {
    private static final int CACHE_SIZE = 100;
    private static final long CACHE_DURATION_MS = 24 * 60 * 60 * 1000; // 24 hours
    
    private LruCache<String, CachedResponse> cache;
    
    public AIResponseCache() {
        this.cache = new LruCache<>(CACHE_SIZE);
    }
    
    public String get(String key) {
        CachedResponse response = cache.get(key);
        if (response != null && !isExpired(response)) {
            return response.content;
        }
        return null;
    }
    
    public void put(String key, String content) {
        cache.put(key, new CachedResponse(content, System.currentTimeMillis()));
    }
    
    private boolean isExpired(CachedResponse response) {
        return System.currentTimeMillis() - response.timestamp > CACHE_DURATION_MS;
    }
    
    private static class CachedResponse {
        String content;
        long timestamp;
        
        CachedResponse(String content, long timestamp) {
            this.content = content;
            this.timestamp = timestamp;
        }
    }
}
```

## Error Handling

### Custom Exception Class

```java
public class AIException extends Exception {
    private int errorCode;
    private String errorType;
    
    public AIException(String message) {
        super(message);
    }
    
    public AIException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public AIException(String message, int errorCode, String errorType) {
        super(message);
        this.errorCode = errorCode;
        this.errorType = errorType;
    }
    
    public int getErrorCode() {
        return errorCode;
    }
    
    public String getErrorType() {
        return errorType;
    }
}
```

### Error Handling in UI

```java
public void sendChatMessage(String messageText) {
    isProcessing.setValue(true);
    
    aiService.processMessage(messageText, new AIService.OnAIResponseCallback() {
        @Override
        public void onResponse(String response) {
            // Handle success
            isProcessing.setValue(false);
        }
        
        @Override
        public void onError(String error) {
            // Handle error with user-friendly message
            String userMessage = getErrorMessage(error);
            errorMessage.setValue(userMessage);
            isProcessing.setValue(false);
            
            // Log for debugging
            Log.e("AIService", "Error: " + error);
        }
    });
}

private String getErrorMessage(String error) {
    if (error.contains("401")) {
        return "Invalid API key. Please check your configuration.";
    } else if (error.contains("429")) {
        return "Rate limit exceeded. Please try again later.";
    } else if (error.contains("Network")) {
        return "Network error. Please check your internet connection.";
    } else {
        return "An error occurred. Please try again.";
    }
}
```

## Performance Optimization

### Token Optimization

```java
public class TokenOptimizer {
    // Estimate tokens before API call
    public static int estimateTokens(String text) {
        // Rough estimation: 1 token ≈ 4 characters
        return text.length() / 4;
    }
    
    // Truncate content to fit token limits
    public static String truncateToTokenLimit(String text, int maxTokens) {
        int estimatedTokens = estimateTokens(text);
        if (estimatedTokens <= maxTokens) {
            return text;
        }
        
        int maxChars = maxTokens * 4;
        return text.substring(0, Math.min(maxChars, text.length()));
    }
    
    // Compress content while preserving meaning
    public static String compressContent(String text) {
        // Remove extra whitespace
        text = text.replaceAll("\\s+", " ");
        
        // Remove common words (optional)
        // This is a simplified approach
        
        return text.trim();
    }
}
```

### Streaming Responses

For long responses, implement streaming:

```java
public class StreamingAIService {
    public void streamResponse(String prompt, OnStreamCallback callback) {
        executorService.execute(() -> {
            try {
                // Build streaming request
                Request request = buildStreamingRequest(prompt);
                
                // Execute with streaming
                httpClient.newCall(request).enqueue(new Callback() {
                    @Override
                    public void onResponse(Call call, Response response) throws IOException {
                        BufferedReader reader = new BufferedReader(
                            new InputStreamReader(response.body().byteStream())
                        );
                        
                        String line;
                        while ((line = reader.readLine()) != null) {
                            if (line.startsWith("data: ")) {
                                String data = line.substring(6);
                                mainHandler.post(() -> callback.onChunk(data));
                            }
                        }
                        
                        mainHandler.post(callback::onComplete);
                    }
                    
                    @Override
                    public void onFailure(Call call, IOException e) {
                        mainHandler.post(() -> callback.onError(e.getMessage()));
                    }
                });
                
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError(e.getMessage()));
            }
        });
    }
    
    public interface OnStreamCallback {
        void onChunk(String chunk);
        void onComplete();
        void onError(String error);
    }
}
```

## Cost Optimization

### Request Batching

```java
public class BatchedAIService {
    private Queue<AIRequest> requestQueue = new LinkedList<>();
    private static final int BATCH_SIZE = 10;
    private static final long BATCH_TIMEOUT_MS = 5000;
    
    public void queueRequest(String prompt, OnAIResponseCallback callback) {
        requestQueue.add(new AIRequest(prompt, callback));
        
        if (requestQueue.size() >= BATCH_SIZE) {
            processBatch();
        }
    }
    
    private void processBatch() {
        List<AIRequest> batch = new ArrayList<>();
        while (!requestQueue.isEmpty() && batch.size() < BATCH_SIZE) {
            batch.add(requestQueue.poll());
        }
        
        // Process batch more efficiently
        // (Some APIs support batch processing)
    }
    
    private static class AIRequest {
        String prompt;
        OnAIResponseCallback callback;
        
        AIRequest(String prompt, OnAIResponseCallback callback) {
            this.prompt = prompt;
            this.callback = callback;
        }
    }
}
```

## Security Considerations

### API Key Management

1. **Never hardcode API keys**
2. **Use environment variables** for development
3. **Use Android Keystore** for production
4. **Rotate keys regularly**
5. **Monitor API usage** for unauthorized access

### Data Privacy

1. **Encrypt sensitive data** in transit and at rest
2. **Minimize data sent** to external APIs
3. **Implement data retention policies**
4. **Comply with GDPR/CCPA** requirements
5. **Use HTTPS only** for API calls

### Rate Limiting

```java
public class RateLimiter {
    private static final int MAX_REQUESTS_PER_MINUTE = 60;
    private Queue<Long> requestTimestamps = new LinkedList<>();
    
    public boolean allowRequest() {
        long now = System.currentTimeMillis();
        long oneMinuteAgo = now - 60000;
        
        // Remove old timestamps
        while (!requestTimestamps.isEmpty() && requestTimestamps.peek() < oneMinuteAgo) {
            requestTimestamps.poll();
        }
        
        if (requestTimestamps.size() < MAX_REQUESTS_PER_MINUTE) {
            requestTimestamps.add(now);
            return true;
        }
        
        return false;
    }
}
```

## Testing & Validation

### Unit Tests

```java
public class AIServiceTest {
    private AIServiceProvider mockProvider;
    private AIService aiService;
    
    @Before
    public void setUp() {
        mockProvider = Mockito.mock(AIServiceProvider.class);
        aiService = new AIService(mockProvider);
    }
    
    @Test
    public void testSummarization() throws AIException {
        String content = "This is a long document...";
        Mockito.when(mockProvider.summarizeDocument(content, 200))
            .thenReturn("Summary of the document");
        
        aiService.setDocumentContext(content, "en");
        aiService.processMessage("Summarize this", response -> {
            assertEquals("Summary of the document", response);
        });
    }
    
    @Test
    public void testErrorHandling() throws AIException {
        Mockito.when(mockProvider.summarizeDocument(Mockito.anyString(), Mockito.anyInt()))
            .thenThrow(new AIException("API Error"));
        
        // Test error handling
    }
}
```

### Integration Tests

```java
public class AIServiceIntegrationTest {
    private AIService aiService;
    
    @Before
    public void setUp() {
        // Initialize with real API key
        String apiKey = BuildConfig.GOOGLE_AI_API_KEY;
        AIServiceProvider provider = new GoogleAIService();
        provider.initialize(apiKey);
        aiService = new AIService(provider);
    }
    
    @Test
    public void testRealAPICall() {
        String content = "The quick brown fox jumps over the lazy dog.";
        aiService.setDocumentContext(content, "en");
        
        aiService.processMessage("Summarize this", new AIService.OnAIResponseCallback() {
            @Override
            public void onResponse(String response) {
                assertNotNull(response);
                assertFalse(response.isEmpty());
            }
            
            @Override
            public void onError(String error) {
                fail("API call failed: " + error);
            }
        });
    }
}
```

## Implementation Roadmap

### Phase 1: Foundation (Week 1-2)
- [ ] Create AIServiceProvider interface
- [ ] Implement Google AI service
- [ ] Add API key management
- [ ] Create error handling

### Phase 2: Integration (Week 3-4)
- [ ] Update AIService to use providers
- [ ] Update ViewModel for real AI
- [ ] Implement caching
- [ ] Add rate limiting

### Phase 3: Optimization (Week 5-6)
- [ ] Implement streaming responses
- [ ] Add token optimization
- [ ] Implement batch processing
- [ ] Performance testing

### Phase 4: Additional Providers (Week 7-8)
- [ ] Implement OpenAI service
- [ ] Implement Anthropic service
- [ ] Add provider switching
- [ ] Multi-provider fallback

### Phase 5: Production (Week 9-10)
- [ ] Security hardening
- [ ] Comprehensive testing
- [ ] Documentation
- [ ] Release preparation

## Conclusion

Integrating real AI services into PDF Manager AI requires careful planning, proper abstraction, and thorough testing. By following this guide, you can:

1. Support multiple AI providers
2. Maintain code quality and testability
3. Optimize costs and performance
4. Ensure security and privacy
5. Provide excellent user experience

Start with Google AI (Gemini) for cost-effectiveness, then expand to other providers as needed.

---

**Happy AI Integration!** 🚀
