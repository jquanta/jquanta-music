package jquanta.music.pieces;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

/// The pieces that come with this library. Each of them is one file, in a folder for its genre and its composer.
///
/// The file `list.txt` has the name of every piece, because a program can't look into the folders of a library.
public final class Pieces {

    private static final String LIST = "list.txt";

    private Pieces() {
    }

    /// The names of all pieces, such as "classical/bach/prelude_in_c". That is the folder and the name of the file.
    public static List<String> names() {
        return text(LIST).lines().map(String::strip).filter(line -> !line.isEmpty()).toList();
    }

    /// One piece.
    ///
    /// @param name one of [#names]
    /// @throws IllegalArgumentException if there is no such piece, or if its file has a mistake
    public static Piece get(String name) {
        if (!names().contains(name)) {
            throw new IllegalArgumentException("There is no piece " + name + ". Choose one of " + String.join(", ", names()) + ".");
        }
        try {
            return AbcReader.read(text(name + ".abc"));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(name + ".abc: " + e.getMessage(), e);
        }
    }

    /// All pieces, in the order of the list.
    public static List<Piece> all() {
        return names().stream().map(Pieces::get).toList();
    }

    /// The pieces of every composer.
    public static SortedMap<String, List<Piece>> byComposer() {
        return grouped(Piece::composer);
    }

    /// The pieces of every genre, such as "classical".
    public static SortedMap<String, List<Piece>> byGenre() {
        return grouped(Piece::genre);
    }

    private static SortedMap<String, List<Piece>> grouped(Function<Piece, String> group) {
        return all().stream().collect(Collectors.groupingBy(group, TreeMap::new, Collectors.toList()));
    }

    private static String text(String file) {
        try (InputStream in = Pieces.class.getResourceAsStream(file)) {
            if (in == null) {
                throw new IllegalArgumentException("The file " + file + " is missing.");
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
