package ro.mycodeschool.files.storage;

public class StorageNotWritableException extends RuntimeException {

    public StorageNotWritableException(String path) {
        super("storage.path '" + path + "' is not writable.");
    }
}
