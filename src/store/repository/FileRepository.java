package store.repository;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import store.exception.DataStorageException;
import store.model.Storable;

/**
 * Generic repository: keeps objects in a Map and stores them in a text file, one per line.
 *
 * @param <T> any class that implements Storable (Product, Order...)
 */
public class FileRepository<T extends Storable> implements Repository<T> {

    private final Map<String, T> items = new LinkedHashMap<>();
    private final Path file;
    private final String header;
    private final Function<String, T> parser;

    public FileRepository(Path file, String header, Function<String, T> parser) {
        this.file = file;
        this.header = header;
        this.parser = parser;
    }

    @Override
    public void add(T item) {
        items.put(item.getId(), item);
    }

    @Override
    public Optional<T> findById(String id) {
        return Optional.ofNullable(items.get(id));
    }

    @Override
    public List<T> findAll() {
        return new ArrayList<>(items.values());
    }

    /** A missing file is fine (first run). A broken line is skipped with a warning. */
    @Override
    public void load() throws DataStorageException {
        items.clear();
        if (!Files.exists(file)) {
            return;
        }
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            reader.readLine(); // skip the header line
            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }
                try {
                    add(parser.apply(line));
                } catch (RuntimeException e) {
                    System.out.println("WARNING: " + file.getFileName() + " line " + lineNumber
                            + " skipped (" + e.getMessage() + ")");
                }
            }
        } catch (IOException e) {
            throw new DataStorageException("Cannot read " + file + ": " + e.getMessage(), e);
        }
    }

    /** Writes to a temporary file first, then replaces the real one (safe against crashes). */
    @Override
    public void save() throws DataStorageException {
        try {
            Path folder = file.toAbsolutePath().getParent();
            Files.createDirectories(folder);
            Path temp = file.resolveSibling(file.getFileName() + ".tmp");
            try (BufferedWriter writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
                writer.write(header);
                writer.newLine();
                for (T item : items.values()) {
                    writer.write(item.toCsv());
                    writer.newLine();
                }
            }
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new DataStorageException("Cannot write " + file + ": " + e.getMessage(), e);
        }
    }
}
