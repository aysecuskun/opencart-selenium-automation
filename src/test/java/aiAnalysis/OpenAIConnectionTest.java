
package aiAnalysis;

import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.models.ChatModel;
import com.openai.models.responses.Response;
import com.openai.models.responses.ResponseCreateParams;

public class OpenAIConnectionTest {

    public static void main(String[] args) {

        try {
            OpenAIClient client = OpenAIOkHttpClient.fromEnv();

            ResponseCreateParams params = ResponseCreateParams.builder()
                    .model(ChatModel.GPT_6_2_SOL)
                    .input("Merhaba! Java uygulamam üzerinden OpenAI API bağlantısını test ediyorum. Kısaca kendini tanıt.")
                    .build();

            Response response = client.responses().create(params);

            response.outputOrThrow().stream()
                    .flatMap(item -> item.message().stream())
                    .flatMap(message -> message.contentOrThrow().stream())
                    .flatMap(content -> content.outputText().stream())
                    .forEach(outputText ->
                            System.out.println(outputText.textOrThrow()));

            System.out.println("\nOpenAI API bağlantısı başarılı!");

        } catch (Exception e) {
            System.out.println("OpenAI API bağlantısında hata oluştu:");
            System.out.println(e.getMessage());
            e.printStackTrace();
        }
    }
}
