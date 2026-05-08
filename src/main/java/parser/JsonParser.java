package parser;

import com.google.gson.Gson;
import model.Quiz;

import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;

public final class JsonParser {

    private JsonParser() {
    }

    public static Quiz parse(String path) throws IOException {
        Gson gson = new Gson();

        try (Reader reader = new FileReader(path)) {
            return gson.fromJson(reader, Quiz.class);
        }
    }
}