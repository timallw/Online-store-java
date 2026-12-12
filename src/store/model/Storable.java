package store.model;

/** Anything that has an id and can be written as one line of a text file. */
public interface Storable {

    String getId();

    String toCsv();
}
