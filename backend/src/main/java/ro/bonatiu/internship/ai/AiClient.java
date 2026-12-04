package ro.bonatiu.internship.ai;

// "Contractul" pentru orice model de AI. Restul aplicației depinde doar de această interfață,
// deci putem schimba Ollama cu Claude/Gemini scriind doar o clasă nouă (principiul "program to an interface").
public interface AiClient {

    // Trimite instrucțiunile (system) + întrebarea (user) și primește răspunsul ca text JSON
    String askForJson(String systemPrompt, String userPrompt);
}
