import java.io.FileReader;
import com.google.gson.Gson;

public class QuizParser {

    public static Quiz parse(String path) throws Exception {
        Gson gson = new Gson();
        FileReader reader = new FileReader(path);
        Quiz quiz = gson.fromJson(reader, Quiz.class);
        reader.close();
        return quiz;
    }
}