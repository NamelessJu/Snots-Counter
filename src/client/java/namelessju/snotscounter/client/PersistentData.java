package namelessju.snotscounter.client;

import com.google.gson.FormattingStyle;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.google.gson.Strictness;
import com.google.gson.stream.JsonWriter;
import org.apache.commons.io.IOUtils;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

public class PersistentData
{
    private static final Gson GSON_INSTANCE;

    static
    {
        GsonBuilder gsonBuilder = new GsonBuilder();
        gsonBuilder.serializeNulls();
        gsonBuilder.disableHtmlEscaping();
        GSON_INSTANCE = gsonBuilder.create();
    }

    private final File file;

    public int snifflesTries = 0;
    public int snifflesTriesAtLastFish = 0;
    public int highestSniffles = 0;
    public int highestSingleSnifflesStreak = 0;

    public PersistentData(Path configDirectory)
    {
        this.file = configDirectory.resolve("snotsCounter.json").toFile();
    }

    public void load()
    {
        snifflesTries = 0;
        snifflesTriesAtLastFish = 0;

        if (!file.exists() || !file.isFile() || !file.canRead()) return;

        String fileContents;
        BufferedReader bufferedReader = null;
        try
        {
            bufferedReader = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8));
            StringBuilder stringBuilder = new StringBuilder();
            String line;
            while ((line = bufferedReader.readLine()) != null)
            {
                if (!stringBuilder.isEmpty()) stringBuilder.append("\n");
                stringBuilder.append(line);
            }
            bufferedReader.close();
            fileContents = stringBuilder.toString();
        }
        catch (Exception e)
        {
            SnotsCounterClient.LOGGER.error("[{}] Exception while reading file", PersistentData.class.getSimpleName(), e);
            return;
        }
        finally
        {
            IOUtils.closeQuietly(bufferedReader);
        }

        JsonElement json = JsonParser.parseString(fileContents);
        if (!(json instanceof JsonObject jsonObject)) return;

        int value;
        if ((value = getAndParseInt(jsonObject, "snifflesTries")) > 0) snifflesTries = value;
        if ((value = getAndParseInt(jsonObject, "snifflesTriesAtLastFish")) > 0) snifflesTriesAtLastFish = value;
        if ((value = getAndParseInt(jsonObject, "highestSniffles")) > 0) highestSniffles = value;
        if ((value = getAndParseInt(jsonObject, "highestSingleSnifflesStreak")) > 0) highestSingleSnifflesStreak = value;

        SnotsCounterClient.LOGGER.info("[{}] Loaded", PersistentData.class.getSimpleName());
    }

    private int getAndParseInt(JsonObject jsonObject, String key)
    {
        if (!(jsonObject.get(key) instanceof JsonPrimitive jsonPrimitive)) return -1;
        if (!jsonPrimitive.isNumber()) return -1;
        return jsonPrimitive.getAsInt();
    }

    public void save()
    {
        JsonObject jsonObject = new JsonObject();
        jsonObject.add("snifflesTries", new JsonPrimitive(snifflesTries));
        jsonObject.add("snifflesTriesAtLastFish", new JsonPrimitive(snifflesTriesAtLastFish));
        jsonObject.add("highestSniffles", new JsonPrimitive(highestSniffles));
        jsonObject.add("highestSingleSnifflesStreak", new JsonPrimitive(highestSingleSnifflesStreak));

        String fileContent;
        try
        {
            StringWriter stringWriter = new StringWriter();
            JsonWriter jsonWriter = GSON_INSTANCE.newJsonWriter(stringWriter);
            jsonWriter.setStrictness(Strictness.LENIENT);
            jsonWriter.setFormattingStyle(FormattingStyle.COMPACT);
            GSON_INSTANCE.toJson(jsonObject, jsonWriter);
            fileContent = stringWriter.toString();
        }
        catch (Exception e)
        {
            SnotsCounterClient.LOGGER.debug("[{}] Exception while serializing JSON, used basic toString() instead", PersistentData.class.getSimpleName(), e);
            fileContent = jsonObject.toString();
        }

        File directory = file.getParentFile();
        if (directory != null)
        {
            //noinspection ResultOfMethodCallIgnored
            directory.mkdirs();
        }

        BufferedWriter bufferedWriter = null;
        try
        {
            FileOutputStream outputStream = new FileOutputStream(file);
            bufferedWriter = new BufferedWriter(new OutputStreamWriter(outputStream, StandardCharsets.UTF_8));
            bufferedWriter.write(fileContent);
        }
        catch (Exception e)
        {
            SnotsCounterClient.LOGGER.error("[{}] Exception while writing file", PersistentData.class.getSimpleName(), e);
            return;
        }
        finally
        {
            IOUtils.closeQuietly(bufferedWriter);
        }

        SnotsCounterClient.LOGGER.info("[{}] Saved", PersistentData.class.getSimpleName());
    }
}