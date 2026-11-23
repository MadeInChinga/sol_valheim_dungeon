package vice.sol_valheim;

import com.google.gson.Gson;
import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.serializer.ConfigSerializer;
import me.shedaniel.autoconfig.util.Utils;
import me.shedaniel.cloth.clothconfig.shadowed.blue.endless.jankson.Jankson;
import me.shedaniel.cloth.clothconfig.shadowed.blue.endless.jankson.JsonGrammar;
import me.shedaniel.cloth.clothconfig.shadowed.blue.endless.jankson.JsonPrimitive;

import java.nio.file.Files;
import java.nio.file.Path;

/** JSON5 input with compact float values and constructor defaults for missing settings. */
public final class ReadableConfigSerializer<T extends ConfigData> implements ConfigSerializer<T> {
    private static final Gson GSON = new Gson();
    // Keep floats at their original precision (0.2 instead of 0.20000000298023224).
    private static final Jankson WRITER = Jankson.builder()
            .registerSerializer(Float.class, (value, marshaller) -> new JsonPrimitive(value))
            .build();
    private final Path path;
    private final Class<T> configClass;

    public ReadableConfigSerializer(Config definition, Class<T> configClass) {
        this(Utils.getConfigFolder().resolve(definition.name() + ".json5"), configClass);
    }

    public ReadableConfigSerializer(Path path, Class<T> configClass) {
        this.path = path;
        this.configClass = configClass;
    }

    @Override public T deserialize() throws SerializationException {
        if (!Files.exists(path)) return createDefault();
        try {
            var json = Jankson.builder().build().load(path.toFile());
            var config = GSON.fromJson(json.toJson(false, false), configClass);
            if (config == null) throw new IllegalArgumentException("Expected a configuration object: " + path);
            return config;
        } catch (Exception exception) {
            throw new SerializationException(exception);
        }
    }

    @Override public void serialize(T config) throws SerializationException {
        try {
            Files.createDirectories(path.toAbsolutePath().getParent());
            Files.writeString(path, WRITER.toJson(config).toJson(JsonGrammar.JSON5) + System.lineSeparator());
        } catch (Exception exception) {
            throw new SerializationException(exception);
        }
    }

    @Override public T createDefault() {
        return Utils.constructUnsafely(configClass);
    }
}
